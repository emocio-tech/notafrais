import type { Statut } from './api';

const euros = new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' });

export function formaterEuros(montant: number): string {
  return euros.format(montant);
}

/** "2026-04-12" -> "12 avr. 2026" */
export function formaterDate(iso: string): string {
  const date = new Date(`${iso}T00:00:00`);
  if (Number.isNaN(date.getTime())) return iso;
  return date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'short', year: 'numeric' });
}

/** "2026-04" -> "avril 2026" */
export function formaterMois(mois: string): string {
  const [annee, numero] = mois.split('-').map(Number);
  if (!annee || !numero) return mois;
  return new Date(annee, numero - 1, 1).toLocaleDateString('fr-FR', { month: 'long', year: 'numeric' });
}

export const LIBELLES_STATUT: Record<Statut, string> = {
  SOUMISE: 'En attente',
  VALIDEE: 'Validée',
  REFUSEE: 'Refusée',
};
