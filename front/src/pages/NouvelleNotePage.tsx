import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { CATEGORIES, creerNote, listerEmployes } from '../api';
import { useChargement } from '../hooks';
import { Alerte, Bouton, Carte, Champ, classesBouton, EnTetePage, Liste, Saisie, Segments } from '../components/ui';

type Categorie = (typeof CATEGORIES)[number];

function aujourdhui(): string {
  const d = new Date();
  const deux = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${deux(d.getMonth() + 1)}-${deux(d.getDate())}`;
}

export default function NouvelleNotePage() {
  const navigate = useNavigate();
  const employes = useChargement(listerEmployes, 'employes');

  const [employeId, setEmployeId] = useState('');
  const [date, setDate] = useState(aujourdhui());
  const [categorie, setCategorie] = useState<Categorie>('Restaurant');
  const [libelle, setLibelle] = useState('');
  const [montantHt, setMontantHt] = useState('');
  const [envoi, setEnvoi] = useState(false);
  const [erreur, setErreur] = useState<string>();

  const soumettre = async (e: FormEvent) => {
    e.preventDefault();
    setEnvoi(true);
    setErreur(undefined);
    try {
      const { id } = await creerNote({
        employeId: Number(employeId),
        date,
        categorie,
        libelle: libelle.trim(),
        montantHt: Number(montantHt),
      });
      navigate(`/notes/${id}`);
    } catch (err) {
      // Règles métier (plafond repas, catégorie) : message renvoyé par le back.
      setErreur(err instanceof Error ? err.message : String(err));
      setEnvoi(false);
    }
  };

  return (
    <div className="mx-auto max-w-2xl space-y-8">
      <EnTetePage titre="Nouvelle note de frais" sousTitre="La note est créée au statut « En attente »." />

      <Carte>
        <form onSubmit={soumettre} className="space-y-6 p-6">
          {erreur && <Alerte>{erreur}</Alerte>}

          <div className="grid gap-6 sm:grid-cols-2">
            <Champ libelle="Employé">
              <Liste required value={employeId} onChange={(e) => setEmployeId(e.target.value)}>
                <option value="" disabled>
                  {employes.chargement ? 'Chargement…' : 'Choisir un employé'}
                </option>
                {employes.donnees?.map((emp) => (
                  <option key={emp.id} value={emp.id}>
                    {emp.libelle}
                  </option>
                ))}
              </Liste>
            </Champ>
            <Champ libelle="Date de la dépense">
              <Saisie type="date" required value={date} onChange={(e) => setDate(e.target.value)} />
            </Champ>
          </div>

          <div className="space-y-1.5">
            <span className="text-sm font-medium text-zinc-700 dark:text-zinc-300">Catégorie</span>
            <div>
              <Segments<Categorie>
                valeur={categorie}
                onChange={setCategorie}
                options={CATEGORIES.map((c) => ({ valeur: c, libelle: c }))}
              />
            </div>
          </div>

          <Champ libelle="Libellé">
            <Saisie
              required
              placeholder="Ex. Déjeuner client Sogitec"
              value={libelle}
              onChange={(e) => setLibelle(e.target.value)}
            />
          </Champ>

          <Champ libelle="Montant HT" aide="La TVA et le TTC sont calculés à l'enregistrement selon la catégorie.">
            <div className="relative">
              <Saisie
                type="number"
                required
                min="0.01"
                step="0.01"
                inputMode="decimal"
                placeholder="0,00"
                className="pr-8 font-mono tabular-nums"
                value={montantHt}
                onChange={(e) => setMontantHt(e.target.value)}
              />
              <span className="pointer-events-none absolute inset-y-0 right-3 flex items-center text-sm text-zinc-400">
                €
              </span>
            </div>
          </Champ>

          <div className="flex justify-end gap-2 border-t border-zinc-100 pt-6 dark:border-zinc-800">
            <Link to="/" className={classesBouton('fantome')}>
              Annuler
            </Link>
            <Bouton type="submit" disabled={envoi}>
              {envoi ? 'Envoi…' : 'Soumettre la note'}
            </Bouton>
          </div>
        </form>
      </Carte>
    </div>
  );
}
