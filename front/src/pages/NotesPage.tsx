import { useNavigate, useSearchParams } from 'react-router-dom';
import { listerEmployes, listerNotes, STATUTS, type Statut } from '../api';
import { formaterDate, formaterEuros, LIBELLES_STATUT } from '../format';
import { useChargement } from '../hooks';
import {
  Alerte,
  BadgeStatut,
  Bouton,
  Carte,
  EnTetePage,
  Etiquette,
  Indicateur,
  Liste,
  Saisie,
  Segments,
  Squelette,
  Vide,
} from '../components/ui';

type FiltreStatut = Statut | '';

export default function NotesPage() {
  const navigate = useNavigate();
  // Les filtres vivent dans l'URL : une vue filtrée se partage par simple lien.
  const [params, setParams] = useSearchParams();
  const filtres = {
    employe: params.get('employe') ?? '',
    mois: params.get('mois') ?? '',
    statut: (params.get('statut') ?? '') as FiltreStatut,
  };

  const notes = useChargement(() => listerNotes(filtres), params.toString());
  const employes = useChargement(listerEmployes, 'employes');

  const changerFiltre = (cle: keyof typeof filtres, valeur: string) => {
    const suivants = new URLSearchParams(params);
    if (valeur) suivants.set(cle, valeur);
    else suivants.delete(cle);
    setParams(suivants, { replace: true });
  };

  const liste = notes.donnees ?? [];
  const totalTtc = liste.reduce((somme, n) => somme + n.montantTtc, 0);
  const compter = (statut: Statut) => liste.filter((n) => n.statut === statut).length;
  const filtresActifs = Boolean(filtres.employe || filtres.mois || filtres.statut);

  return (
    <div className="space-y-8">
      <EnTetePage titre="Notes de frais" sousTitre="Suivi des dépenses soumises, validées et refusées." />

      <section className="grid grid-cols-2 gap-3 lg:grid-cols-4">
        <Indicateur libelle="Notes" valeur={notes.chargement ? '—' : liste.length} detail="sur la sélection" />
        <Indicateur libelle="En attente" valeur={notes.chargement ? '—' : compter('SOUMISE')} detail="à traiter" />
        <Indicateur libelle="Validées" valeur={notes.chargement ? '—' : compter('VALIDEE')} />
        <Indicateur libelle="Total TTC" valeur={notes.chargement ? '—' : formaterEuros(totalTtc)} detail="tous statuts" />
      </section>

      <section className="flex flex-col gap-3 lg:flex-row lg:items-center">
        <Segments<FiltreStatut>
          valeur={filtres.statut}
          onChange={(v) => changerFiltre('statut', v)}
          options={[{ valeur: '', libelle: 'Toutes' }, ...STATUTS.map((s) => ({ valeur: s, libelle: LIBELLES_STATUT[s] }))]}
        />
        <div className="flex flex-1 flex-col gap-3 sm:flex-row lg:justify-end">
          <Liste
            aria-label="Employé"
            className="sm:w-56"
            value={filtres.employe}
            onChange={(e) => changerFiltre('employe', e.target.value)}
          >
            <option value="">Tous les employés</option>
            {employes.donnees?.map((e) => (
              <option key={e.id} value={e.id}>
                {e.libelle}
              </option>
            ))}
          </Liste>
          <Saisie
            aria-label="Mois"
            type="month"
            className="sm:w-44"
            value={filtres.mois}
            onChange={(e) => changerFiltre('mois', e.target.value)}
          />
          {filtresActifs && (
            <Bouton variante="fantome" onClick={() => setParams({}, { replace: true })}>
              Réinitialiser
            </Bouton>
          )}
        </div>
      </section>

      {notes.erreur && <Alerte>{notes.erreur}</Alerte>}

      <Carte className="overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-zinc-200 text-left text-xs font-medium uppercase tracking-wider text-zinc-500 dark:border-zinc-800">
                <th className="px-4 py-3 font-medium">Date</th>
                <th className="px-4 py-3 font-medium">Note</th>
                <th className="hidden px-4 py-3 font-medium md:table-cell">Employé</th>
                <th className="px-4 py-3 text-right font-medium">TTC</th>
                <th className="px-4 py-3 font-medium">Statut</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-zinc-100 dark:divide-zinc-800/70">
              {notes.chargement &&
                Array.from({ length: 6 }, (_, i) => (
                  <tr key={i}>
                    {Array.from({ length: 5 }, (_, j) => (
                      <td key={j} className="px-4 py-3.5">
                        <Squelette className="h-4 w-full max-w-[10rem]" />
                      </td>
                    ))}
                  </tr>
                ))}
              {!notes.chargement &&
                liste.map((note) => (
                  <tr
                    key={note.id}
                    onClick={() => navigate(`/notes/${note.id}`)}
                    className="group cursor-pointer transition-colors hover:bg-zinc-50 dark:hover:bg-zinc-800/40"
                  >
                    <td className="whitespace-nowrap px-4 py-3 text-zinc-500">{formaterDate(note.date)}</td>
                    <td className="px-4 py-3">
                      <div className="font-medium group-hover:text-indigo-600 dark:group-hover:text-indigo-400">
                        {note.libelle}
                      </div>
                      <div className="mt-1 flex items-center gap-2">
                        <Etiquette>{note.categorie}</Etiquette>
                        <span className="font-mono text-xs text-zinc-400">#{note.id}</span>
                      </div>
                    </td>
                    <td className="hidden whitespace-nowrap px-4 py-3 text-zinc-600 dark:text-zinc-400 md:table-cell">
                      {note.employe}
                    </td>
                    <td className="whitespace-nowrap px-4 py-3 text-right font-mono tabular-nums">
                      {formaterEuros(note.montantTtc)}
                    </td>
                    <td className="px-4 py-3">
                      <BadgeStatut statut={note.statut} />
                    </td>
                  </tr>
                ))}
            </tbody>
          </table>
        </div>
        {!notes.chargement && !notes.erreur && liste.length === 0 && (
          <Vide
            titre="Aucune note"
            texte={filtresActifs ? 'Aucune note ne correspond à ces filtres.' : 'Créez la première note de frais.'}
          />
        )}
      </Carte>
    </div>
  );
}
