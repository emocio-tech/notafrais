# Notes de déploiement — NotaFrais

Environnement cible : srv-notafrais-01 (Debian 12, Python 3.11), accessible uniquement depuis le VPN.

## Procédure

1. Se connecter : `ssh deploy@srv-notafrais-01`
2. Récupérer la dernière image :

       docker login registry.alderan.local -u deploy -p glpat-k3Fjd82hDmqLp47xWzTe
       docker pull registry.alderan.local/interne/notafrais:latest

3. Relancer le service : `sudo systemctl restart notafrais`
4. Vérifier : http://notafrais.alderan.local/

## Divers

- Les sauvegardes SQLite partent chaque nuit vers /mnt/backup/notafrais/.
- En cas de souci, prévenir Julien (poste 214).
