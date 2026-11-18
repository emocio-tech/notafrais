// Composants d'interface de base : style neutre (zinc), un seul accent (indigo),
// bordures fines, coins arrondis, chiffres à chasse fixe pour les montants.
import type { ButtonHTMLAttributes, InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from 'react';
import type { Statut } from '../api';
import { LIBELLES_STATUT } from '../format';

export function cx(...classes: (string | false | null | undefined)[]): string {
  return classes.filter(Boolean).join(' ');
}

type Variante = 'primaire' | 'secondaire' | 'fantome' | 'danger';

const VARIANTES: Record<Variante, string> = {
  primaire:
    'bg-zinc-900 text-white shadow-sm hover:bg-zinc-700 dark:bg-white dark:text-zinc-900 dark:hover:bg-zinc-200',
  secondaire:
    'border border-zinc-200 bg-white text-zinc-900 shadow-sm hover:bg-zinc-50 dark:border-zinc-800 dark:bg-zinc-900 dark:text-zinc-100 dark:hover:bg-zinc-800',
  fantome: 'text-zinc-600 hover:bg-zinc-100 hover:text-zinc-900 dark:text-zinc-400 dark:hover:bg-zinc-800/60 dark:hover:text-zinc-100',
  danger:
    'border border-rose-200 bg-white text-rose-700 shadow-sm hover:bg-rose-50 dark:border-rose-900/60 dark:bg-zinc-900 dark:text-rose-400 dark:hover:bg-rose-950/40',
};

export const classesBouton = (variante: Variante = 'primaire') =>
  cx(
    'inline-flex h-9 items-center justify-center gap-2 whitespace-nowrap rounded-lg px-3.5 text-sm font-medium transition-colors disabled:pointer-events-none disabled:opacity-50',
    VARIANTES[variante],
  );

export function Bouton({
  variante = 'primaire',
  className,
  ...props
}: ButtonHTMLAttributes<HTMLButtonElement> & { variante?: Variante }) {
  return <button className={cx(classesBouton(variante), className)} {...props} />;
}

export function Carte({ className, children }: { className?: string; children: ReactNode }) {
  return (
    <div
      className={cx(
        'rounded-xl border border-zinc-200 bg-white shadow-sm dark:border-zinc-800 dark:bg-zinc-900/60',
        className,
      )}
    >
      {children}
    </div>
  );
}

const STYLES_STATUT: Record<Statut, string> = {
  SOUMISE: 'bg-amber-50 text-amber-700 ring-amber-600/20 dark:bg-amber-400/10 dark:text-amber-300 dark:ring-amber-400/20',
  VALIDEE:
    'bg-emerald-50 text-emerald-700 ring-emerald-600/20 dark:bg-emerald-400/10 dark:text-emerald-300 dark:ring-emerald-400/20',
  REFUSEE: 'bg-rose-50 text-rose-700 ring-rose-600/20 dark:bg-rose-400/10 dark:text-rose-300 dark:ring-rose-400/20',
};

const POINTS_STATUT: Record<Statut, string> = {
  SOUMISE: 'bg-amber-500',
  VALIDEE: 'bg-emerald-500',
  REFUSEE: 'bg-rose-500',
};

export function BadgeStatut({ statut }: { statut: Statut }) {
  return (
    <span
      className={cx(
        'inline-flex items-center gap-1.5 rounded-full px-2 py-0.5 text-xs font-medium ring-1 ring-inset',
        STYLES_STATUT[statut],
      )}
    >
      <span className={cx('h-1.5 w-1.5 rounded-full', POINTS_STATUT[statut])} />
      {LIBELLES_STATUT[statut]}
    </span>
  );
}

export function Etiquette({ children }: { children: ReactNode }) {
  return (
    <span className="inline-flex items-center rounded-md bg-zinc-100 px-1.5 py-0.5 text-xs font-medium text-zinc-600 dark:bg-zinc-800 dark:text-zinc-400">
      {children}
    </span>
  );
}

const classesChamp =
  'h-9 w-full rounded-lg border border-zinc-200 bg-white px-3 text-sm text-zinc-900 shadow-sm transition-colors placeholder:text-zinc-400 hover:border-zinc-300 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 dark:border-zinc-800 dark:bg-zinc-900 dark:text-zinc-100 dark:hover:border-zinc-700';

export function Saisie({ className, ...props }: InputHTMLAttributes<HTMLInputElement>) {
  return <input className={cx(classesChamp, className)} {...props} />;
}

export function Liste({ className, ...props }: SelectHTMLAttributes<HTMLSelectElement>) {
  return <select className={cx(classesChamp, 'pr-8', className)} {...props} />;
}

export function Champ({ libelle, aide, children }: { libelle: string; aide?: string; children: ReactNode }) {
  return (
    <label className="block space-y-1.5">
      <span className="text-sm font-medium text-zinc-700 dark:text-zinc-300">{libelle}</span>
      {children}
      {aide && <span className="block text-xs text-zinc-500">{aide}</span>}
    </label>
  );
}

/** Groupe de boutons exclusifs (filtre de statut, catégorie). */
export function Segments<T extends string>({
  options,
  valeur,
  onChange,
}: {
  options: { valeur: T; libelle: string }[];
  valeur: T;
  onChange: (valeur: T) => void;
}) {
  return (
    <div className="inline-flex flex-wrap rounded-lg border border-zinc-200 bg-zinc-100/60 p-0.5 dark:border-zinc-800 dark:bg-zinc-900">
      {options.map((option) => (
        <button
          key={option.valeur}
          type="button"
          onClick={() => onChange(option.valeur)}
          className={cx(
            'h-8 rounded-md px-3 text-sm font-medium transition-colors',
            option.valeur === valeur
              ? 'bg-white text-zinc-900 shadow-sm dark:bg-zinc-800 dark:text-zinc-100'
              : 'text-zinc-500 hover:text-zinc-900 dark:hover:text-zinc-100',
          )}
        >
          {option.libelle}
        </button>
      ))}
    </div>
  );
}

export function Indicateur({ libelle, valeur, detail }: { libelle: string; valeur: ReactNode; detail?: string }) {
  return (
    <Carte className="p-4">
      <p className="text-xs font-medium uppercase tracking-wider text-zinc-500">{libelle}</p>
      <p className="mt-2 font-mono text-2xl font-medium tabular-nums tracking-tight">{valeur}</p>
      {detail && <p className="mt-1 text-xs text-zinc-500">{detail}</p>}
    </Carte>
  );
}

export function EnTetePage({ titre, sousTitre, actions }: { titre: string; sousTitre?: string; actions?: ReactNode }) {
  return (
    <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">{titre}</h1>
        {sousTitre && <p className="mt-1 text-sm text-zinc-500">{sousTitre}</p>}
      </div>
      {actions && <div className="flex gap-2">{actions}</div>}
    </div>
  );
}

export function Alerte({ children }: { children: ReactNode }) {
  return (
    <div
      role="alert"
      className="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800 dark:border-rose-900/60 dark:bg-rose-950/40 dark:text-rose-300"
    >
      {children}
    </div>
  );
}

export function Vide({ titre, texte }: { titre: string; texte?: string }) {
  return (
    <div className="flex flex-col items-center justify-center px-6 py-16 text-center">
      <div className="mb-3 grid h-10 w-10 place-items-center rounded-full border border-dashed border-zinc-300 text-zinc-400 dark:border-zinc-700">
        ∅
      </div>
      <p className="text-sm font-medium">{titre}</p>
      {texte && <p className="mt-1 text-sm text-zinc-500">{texte}</p>}
    </div>
  );
}

export function Squelette({ className }: { className?: string }) {
  return <div className={cx('animate-pulse rounded-md bg-zinc-200/70 dark:bg-zinc-800/70', className)} />;
}
