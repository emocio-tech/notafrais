# NotaFrais

Application web interne de gestion des notes de frais d'Alderan Conseil.

## Prérequis

- Java 8 ou supérieur
- Git

## Installation

```
git clone git@gitlab.alderan.local:outils-internes/notafrais.git
cd notafrais
```

Aucune étape de préparation de la base : le fichier `notafrais.db` est créé et
peuplé automatiquement au premier lancement à partir de `scripts/seed.sql`.

## Lancement

```
./mvnw spring-boot:run
```

L'application est disponible sur http://localhost:8080.

> Ancienne commande (avant migration) : `mvn jetty:run`.

## Structure

- `src/main/java` : code applicatif
- `src/main/resources` : configuration et templates
- `scripts/` : scripts SQL et utilitaires
- `data/` : exports

## Déploiement

Le déploiement sur `srv-notafrais-01` est décrit sur le wiki interne :
http://wiki.alderan.local/outils-internes/notafrais/deploiement

## Contact

Julien Moreau (pôle outils internes)
