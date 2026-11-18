import { useState, type ReactNode } from 'react';
import { Link, useParams } from 'react-router-dom';
import { changerStatut, recupererNote, type Statut } from '../api';
import { formaterDate, formaterEuros } from '../format';
import { useChargement } from '../hooks';
import { Alerte, BadgeStatut, Bouton, Carte, Etiquette, Squelette } from '../components/ui';

function Ligne({ libelle, children }: { libelle: string; children: ReactNode }) {
  return (
    <div className="grid grid-cols-3 gap-4 px-5 py-3.5">
      <dt className="text-sm text-zinc-500">{libelle}</dt>
      <dd className="col-span-2 text-sm">{children}</dd>
    </div>
  );
}

/** Actions proposées selon le statut courant. */
const ACTIONS: Record<Statut, { statut: Statut; libelle: string; variante: 'primaire' | 'danger' | 'secondaire' }[]> = {
  SOUMISE: [
    { statut: 'VALIDEE', libelle: 'Valider', variante: 'primaire' },
    { statut: 'REFUSEE', libelle: 'Refuser', variante: 'danger' },
  ],
  VALIDEE: [{ statut: 'SOUMISE', libelle: 'Remettre en attente', variante: 'secondaire' }],
  REFUSEE: [{ statut: 'SOUMISE', libelle: 'Remettre en attente', variante: 'secondaire' }],
};

export default function NoteDetailPage() {
  const id = Number(useParams().id);
  const note = useChargement(() => recupererNote(id), String(id));
  const [enCours, setEnCours] = useState<Statut>();
  const [erreurAction, setErreurAction] = useState<string>();

  const appliquer = async (statut: Statut) => {
    setEnCours(statut);
    setErreurAction(undefined);
    try {
      note.remplacer(await changerStatut(id, statut));
    } catch (e) {
      setErreurAction(e instanceof Error ? e.message : String(e));
    } finally {
      setEnCours(undefined);
    }
  };

  const n = note.donnees;

  return (
    <div className="space-y-6">
      <Link to="/" className="inline-flex items-center gap-1 text-sm text-zinc-500 hover:text-zinc-900 dark:hover:text-zinc-100">
        ← Notes de frais
      </Link>

      {note.erreur && <Alerte>{note.erreur}</Alerte>}

      {note.chargement && !n && (
        <div className="space-y-4">
          <Squelette className="h-8 w-72" />
          <Squelette className="h-64 w-full" />
        </div>
      )}

      {n && (
        <>
          <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
            <div>
              <div className="flex items-center gap-3">
                <span className="font-mono text-sm text-zinc-400">#{n.id}</span>
                <BadgeStatut statut={n.statut} />
              </div>
              <h1 className="mt-2 text-2xl font-semibold tracking-tight">{n.libelle}</h1>
              <p className="mt-1 text-sm text-zinc-500">
                {n.employe} · {formaterDate(n.date)}
              </p>
            </div>
            <div className="flex gap-2">
              {ACTIONS[n.statut].map((action) => (
                <Bouton
                  key={action.statut}
                  variante={action.variante}
                  disabled={enCours !== undefined}
                  onClick={() => appliquer(action.statut)}
                >
                  {enCours === action.statut ? 'Enregistrement…' : action.libelle}
                </Bouton>
              ))}
            </div>
          </div>

          {erreurAction && <Alerte>{erreurAction}</Alerte>}

          <div className="grid gap-6 lg:grid-cols-3">
            <Carte className="lg:col-span-2">
              <div className="border-b border-zinc-200 px-5 py-4 dark:border-zinc-800">
                <h2 className="text-sm font-semibold">Détails</h2>
              </div>
              <dl className="divide-y divide-zinc-100 dark:divide-zinc-800/70">
                <Ligne libelle="Employé">{n.employe}</Ligne>
                <Ligne libelle="Date">{formaterDate(n.date)}</Ligne>
                <Ligne libelle="Catégorie">
                  <Etiquette>{n.categorie}</Etiquette>
                </Ligne>
                <Ligne libelle="Libellé">{n.libelle}</Ligne>
                <Ligne libelle="Statut">
                  <BadgeStatut statut={n.statut} />
                </Ligne>
              </dl>
            </Carte>

            <Carte className="p-5">
              <h2 className="text-sm font-semibold">Montants</h2>
              <dl className="mt-4 space-y-3 font-mono text-sm tabular-nums">
                <div className="flex justify-between">
                  <dt className="font-sans text-zinc-500">Hors taxes</dt>
                  <dd>{formaterEuros(n.montantHt)}</dd>
                </div>
                <div className="flex justify-between">
                  <dt className="font-sans text-zinc-500">TVA</dt>
                  <dd>{formaterEuros(n.tva)}</dd>
                </div>
              </dl>
              <div className="mt-4 border-t border-dashed border-zinc-200 pt-4 dark:border-zinc-800">
                <p className="text-xs font-medium uppercase tracking-wider text-zinc-500">Total TTC</p>
                <p className="mt-1 font-mono text-3xl font-medium tabular-nums tracking-tight">
                  {formaterEuros(n.montantTtc)}
                </p>
              </div>
            </Carte>
          </div>
        </>
      )}
    </div>
  );
}
