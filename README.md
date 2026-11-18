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

L'application est disponible sur http://localhost:8080.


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
