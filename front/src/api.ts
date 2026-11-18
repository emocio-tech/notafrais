// Client de l'API NotaFrais. Toutes les requêtes passent par /api, relayé vers le back
// par le proxy Vite (voir vite.config.ts). Les montants TVA/TTC sont calculés par le back.

export type Statut = 'SOUMISE' | 'VALIDEE' | 'REFUSEE';

export const STATUTS: Statut[] = ['SOUMISE', 'VALIDEE', 'REFUSEE'];

export const CATEGORIES = ['Restaurant', 'Transport', 'Hébergement', 'Divers'] as const;

export interface Note {
  id: number;
  employeId: number;
  employe: string;
  date: string;
  categorie: string;
  libelle: string;
  montantHt: number;
  tva: number;
  montantTtc: number;
  statut: Statut;
}

export interface Employe {
  id: number;
  libelle: string;
}

export interface LigneRapport {
  employe: string;
  totalTtc: number;
}

export interface FiltresNotes {
  employe?: string;
  mois?: string;
  statut?: string;
}

export interface NouvelleNote {
  employeId: number;
  date: string;
  categorie: string;
  libelle: string;
  montantHt: number;
}

const BASE = '/api';

export class ErreurApi extends Error {
  readonly statut: number;

  constructor(message: string, statut: number) {
    super(message);
    this.statut = statut;
  }
}

async function lireErreur(reponse: Response): Promise<ErreurApi> {
  let message = `Erreur ${reponse.status}`;
  try {
    const corps = await reponse.json();
    // Le back renvoie {"erreur": ...} pour les erreurs métier, {"message": ...} sinon.
    message = corps?.erreur ?? corps?.message ?? message;
  } catch {
    // corps vide ou non JSON : on garde le message générique
  }
  return new ErreurApi(message, reponse.status);
}

async function requete<T>(chemin: string, init: RequestInit = {}): Promise<T> {
  let reponse: Response;
  try {
    reponse = await fetch(BASE + chemin, {
      ...init,
      // Accept explicite : sans lui, certaines routes renverraient la page Thymeleaf.
      headers: { Accept: 'application/json', ...init.headers },
    });
  } catch {
    throw new ErreurApi('API injoignable. Le back est-il lancé sur le port 8080 ?', 0);
  }
  if (!reponse.ok) {
    throw await lireErreur(reponse);
  }
  return (await reponse.json()) as T;
}

export function listerNotes(filtres: FiltresNotes = {}): Promise<Note[]> {
  const params = new URLSearchParams();
  if (filtres.employe) params.set('employe', filtres.employe);
  if (filtres.mois) params.set('mois', filtres.mois);
  if (filtres.statut) params.set('status', filtres.statut);
  const suffixe = params.toString() ? `?${params}` : '';
  return requete<Note[]>(`/notes${suffixe}`);
}

export function recupererNote(id: number): Promise<Note> {
  return requete<Note>(`/notes/${id}`);
}

export function creerNote(note: NouvelleNote): Promise<{ id: number }> {
  return requete<{ id: number }>('/notes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(note),
  });
}

/**
 * Le back répond par une redirection vers /notes/{id} (route pensée pour le formulaire
 * Thymeleaf). On ne la suit pas, car elle viserait une route du front : on relit la note.
 */
export async function changerStatut(id: number, statut: Statut): Promise<Note> {
  let reponse: Response;
  try {
    reponse = await fetch(`${BASE}/notes/${id}/statut`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: new URLSearchParams({ statut }),
      redirect: 'manual',
    });
  } catch {
    throw new ErreurApi('API injoignable. Le back est-il lancé sur le port 8080 ?', 0);
  }
  if (reponse.type !== 'opaqueredirect' && !reponse.ok) {
    throw await lireErreur(reponse);
  }
  return recupererNote(id);
}

export function listerEmployes(): Promise<Employe[]> {
  return requete<Employe[]>('/employes');
}

export function calculerRapport(annee: number, mois: number): Promise<LigneRapport[]> {
  return requete<LigneRapport[]>(`/rapports/${annee}/${mois}`);
}

export function urlExportCsv(annee: number, mois: number): string {
  return `${BASE}/export/${annee}/${mois}`;
}

export async function verifierSante(): Promise<boolean> {
  try {
    const corps = await requete<{ statut: string }>('/sante');
    return corps.statut === 'ok';
  } catch {
    return false;
  }
}
