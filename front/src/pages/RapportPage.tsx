import { useEffect, useMemo } from 'react';
import { useSearchParams } from 'react-router-dom';
import { calculerRapport, listerNotes, urlExportCsv } from '../api';
import { formaterEuros, formaterMois } from '../format';
import { useChargement } from '../hooks';
import { Alerte, Carte, classesBouton, cx, EnTetePage, Indicateur, Saisie, Squelette, Vide } from '../components/ui';

export default function RapportPage() {
  const [params, setParams] = useSearchParams();
  const mois = params.get('mois') ?? '';

  // Mois disponibles : déduits des notes existantes, du plus récent au plus ancien.
  const notes = useChargement(() => listerNotes(), 'toutes');
  const moisDisponibles = useMemo(
    () => [...new Set((notes.donnees ?? []).map((n) => n.date.slice(0, 7)))].sort().reverse(),
    [notes.donnees],
  );

  // Sans mois dans l'URL, on ouvre le plus récent qui contient des notes.
  useEffect(() => {
    if (!mois && moisDisponibles.length > 0) {
      setParams({ mois: moisDisponibles[0] }, { replace: true });
    }
  }, [mois, moisDisponibles, setParams]);

  const [annee, numero] = mois.split('-').map(Number);
  const moisValide = Boolean(annee && numero);
  const rapport = useChargement(
    () => (moisValide ? calculerRapport(annee, numero) : Promise.resolve([])),
    mois,
  );

  const lignes = rapport.donnees ?? [];
  const total = lignes.reduce((s, l) => s + l.totalTtc, 0);
  const maximum = Math.max(...lignes.map((l) => l.totalTtc), 0);

  return (
    <div className="space-y-8">
      <EnTetePage
        titre="Rapport mensuel"
        sousTitre="Total TTC des notes validées, par employé."
        actions={
          moisValide && (
            <a href={urlExportCsv(annee, numero)} download className={classesBouton('secondaire')}>
              ↓ Export CSV
            </a>
          )
        }
      />

      <section className="flex flex-col gap-3 sm:flex-row sm:items-center">
        <Saisie
          aria-label="Mois"
          type="month"
          className="sm:w-44"
          value={mois}
          onChange={(e) => setParams(e.target.value ? { mois: e.target.value } : {}, { replace: true })}
        />
        <div className="flex flex-wrap gap-1.5">
          {moisDisponibles.map((m) => (
            <button
              key={m}
              type="button"
              onClick={() => setParams({ mois: m }, { replace: true })}
              className={cx(
                'rounded-full border px-3 py-1 text-xs font-medium capitalize transition-colors',
                m === mois
                  ? 'border-zinc-900 bg-zinc-900 text-white dark:border-white dark:bg-white dark:text-zinc-900'
                  : 'border-zinc-200 text-zinc-600 hover:border-zinc-300 hover:text-zinc-900 dark:border-zinc-800 dark:text-zinc-400 dark:hover:text-zinc-100',
              )}
            >
              {formaterMois(m)}
            </button>
          ))}
        </div>
      </section>

      {(rapport.erreur || notes.erreur) && <Alerte>{rapport.erreur ?? notes.erreur}</Alerte>}

      <section className="grid grid-cols-2 gap-3 lg:grid-cols-3">
        <Indicateur libelle="Total validé" valeur={rapport.chargement ? '—' : formaterEuros(total)} detail="TTC" />
        <Indicateur libelle="Employés" valeur={rapport.chargement ? '—' : lignes.length} detail="avec au moins une note validée" />
        <Indicateur
          libelle="Moyenne"
          valeur={rapport.chargement || lignes.length === 0 ? '—' : formaterEuros(total / lignes.length)}
          detail="par employé"
        />
      </section>

      <Carte>
        <div className="flex items-center justify-between border-b border-zinc-200 px-5 py-4 dark:border-zinc-800">
          <h2 className="text-sm font-semibold capitalize">{moisValide ? formaterMois(mois) : 'Choisir un mois'}</h2>
          <span className="text-xs text-zinc-500">Notes validées uniquement</span>
        </div>
        {rapport.chargement ? (
          <div className="space-y-4 p-5">
            {Array.from({ length: 4 }, (_, i) => (
              <Squelette key={i} className="h-6 w-full" />
            ))}
          </div>
        ) : lignes.length === 0 ? (
          <Vide titre="Aucune note validée" texte="Rien à rembourser sur ce mois." />
        ) : (
          <ul className="divide-y divide-zinc-100 dark:divide-zinc-800/70">
            {lignes.map((ligne) => (
              <li key={ligne.employe} className="grid grid-cols-[minmax(0,10rem)_1fr_auto] items-center gap-4 px-5 py-3.5">
                <span className="truncate text-sm font-medium">{ligne.employe}</span>
                <div className="h-1.5 overflow-hidden rounded-full bg-zinc-100 dark:bg-zinc-800">
                  <div
                    className="h-full rounded-full bg-gradient-to-r from-indigo-500 to-violet-500"
                    style={{ width: `${maximum > 0 ? (ligne.totalTtc / maximum) * 100 : 0}%` }}
                  />
                </div>
                <span className="text-right font-mono text-sm tabular-nums">{formaterEuros(ligne.totalTtc)}</span>
              </li>
            ))}
          </ul>
        )}
      </Carte>
    </div>
  );
}
