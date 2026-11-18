import { useCallback, useEffect, useState } from 'react';

interface Chargement<T> {
  donnees: T | undefined;
  erreur: string | undefined;
  chargement: boolean;
  recharger: () => void;
  remplacer: (donnees: T) => void;
}

/**
 * Charge une ressource asynchrone et la recharge quand `cle` change.
 * Ignore les réponses arrivées après un changement de clé (filtres modifiés en cours de requête).
 */
export function useChargement<T>(charger: () => Promise<T>, cle: string): Chargement<T> {
  const [donnees, setDonnees] = useState<T>();
  const [erreur, setErreur] = useState<string>();
  const [chargement, setChargement] = useState(true);
  const [version, setVersion] = useState(0);

  useEffect(() => {
    let actif = true;
    setChargement(true);
    setErreur(undefined);
    charger()
      .then((resultat) => {
        if (actif) setDonnees(resultat);
      })
      .catch((e: unknown) => {
        if (actif) setErreur(e instanceof Error ? e.message : String(e));
      })
      .finally(() => {
        if (actif) setChargement(false);
      });
    return () => {
      actif = false;
    };
    // `charger` est recréée à chaque rendu : la clé décrit ce qui doit déclencher un rechargement.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [cle, version]);

  const recharger = useCallback(() => setVersion((v) => v + 1), []);

  return { donnees, erreur, chargement, recharger, remplacer: setDonnees };
}
