# NotaFrais

Application web interne de gestion des notes de frais d'Alderan Conseil.

## Prérequis

- Java 17 ou supérieur (Spring Boot 4.1)
- Git

## Installation

```
git clone git@gitlab.alderan.local:outils-internes/notafrais.git
cd notafrais
```

Aucune étape de préparation de la base : le fichier `notafrais.db` est créé et
mis à jour automatiquement au lancement par les migrations Flyway
(`src/main/resources/db/migration`), données de démonstration comprises.

## Lancement

```
./mvnw spring-boot:run
```

L'application est disponible sur http://localhost:8080 ; il faut se connecter.

### Comptes de démonstration

Mot de passe commun : `NotaFrais2026!` (à changer depuis « Mon compte »).

| Compte | Rôle |
|---|---|
| `admin@alderan-conseil.fr` | Administrateur : toutes les notes, gestion des comptes |
| `hugo.marchand@alderan-conseil.fr` | RH de Camille, Nathan, Léa, Lucas et Adam |
| `lea.fontaine@alderan-conseil.fr` | RH de Hugo, Manon et Chloé |
| `camille.lemoine@alderan-conseil.fr` (et les autres `prenom.nom@`) | Employé |
| `invite@alderan-conseil.fr` | Compte sans accès |

### Sécurité en production

- Définir `NOTAFRAIS_JWT_SECRET` (au moins 32 caractères) : sans elle, une clé aléatoire
  est générée et les utilisateurs sont déconnectés à chaque redémarrage.
- Le cookie de session est `Secure` : servir l'application en HTTPS, ou passer
  `notafrais.securite.cookie-secure=false` pour un accès HTTP hors `localhost`.
- Changer les mots de passe des comptes de démonstration, ou les supprimer.


## Structure

- `src/main/java` : code applicatif
- `src/main/resources` : configuration et templates
- `src/main/resources/db/migration` : migrations Flyway (schéma et données de démonstration)
- `scripts/` : scripts utilitaires
- `data/` : exports

## Déploiement

Le déploiement sur `srv-notafrais-01` est décrit sur le wiki interne :
http://wiki.alderan.local/outils-internes/notafrais/deploiement

## Contact

Julien Moreau (pôle outils internes)
