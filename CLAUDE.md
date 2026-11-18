# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Projet

NotaFrais : application web interne (Spring Boot 3.3, Java 17, Thymeleaf, SQLite via `JdbcTemplate`) de gestion des notes de frais. Tout le domaine est nommé en français (classes, méthodes, routes, colonnes, messages d'erreur) : conserver cette convention.

Le README indique « Java 8 ou supérieur », mais le `pom.xml` exige Java 17.

## Commandes

```
./mvnw spring-boot:run                                   # lance l'appli sur http://localhost:8080
./mvnw test                                              # toute la suite
./mvnw test -Dtest=TvaTest                               # une classe
./mvnw test -Dtest=IndemnitesKmTest#calculerIndemnite_baremeInconnu   # un cas
```

Pas de linter configuré. Les résultats par classe sont dans `target/surefire-reports/*.txt` ; ce dossier peut contenir des rapports périmés de classes de test qui n'existent plus.

## Architecture

- **Base de données** : `bdd/BaseDonnees` centralise *tout* le SQL. Les services ne touchent pas `JdbcTemplate` directement. Au démarrage, `InitialisationBase` crée et peuple la base depuis `scripts/seed.sql` si la table `employes` est absente. Le chemin est relatif au répertoire courant : lancer depuis la racine du dépôt. Pour réinitialiser les données locales, supprimer `notafrais.db` (ignoré par git).
- **Montants** : seul le HT est stocké (`notes.montant_ht`). TVA et TTC sont recalculés à la volée par `ServiceTva`, avec un taux par catégorie et un arrondi au centime. Les catégories sont comparées sans accents ni casse (`"Hébergement"` = `"hebergement"`). Les rapports et l'export CSV ne prennent que les notes au statut `VALIDEE` (enum `Statut` : `SOUMISE`, `VALIDEE`, `REFUSEE`, stocké en texte).
- **Indemnités kilométriques** : le barème par puissance fiscale vit uniquement dans `ServiceIndemnitesKm`. `ServiceGeo` (distance via OpenRouteService, clé dans la variable d'environnement `GEO_API_KEY`) délègue son calcul d'indemnité à ce service.
- **Contrôleurs** : `ControleurNotes` et `ControleurReports` servent la même route en HTML ou en JSON selon l'en-tête `Accept` (`text/html` → template Thymeleaf, sinon JSON). La création de note existe en deux variantes selon le `Content-Type` (formulaire ou JSON).
- **Front séparé** : `front/` (React, Vite, TypeScript, Tailwind) consomme l'API JSON via le proxy Vite `/api/*` → `http://localhost:8080/*`. Lancement : `cd front && npm install && npm run dev` (port 5173), avec le back lancé. Les templates Thymeleaf restent en place. Voir `front/README.md`.
- **Erreurs** : les règles métier lèvent des sous-classes de `erreurs/ErreurMetier`. `controleurs/GestionnaireErreurs` les traduit en réponses HTTP avec le corps `{"erreur": message}` : 404 pour une ressource introuvable, 422 pour une règle métier (catégorie, plafond, barème), 400 par défaut. Toute nouvelle exception métier doit y recevoir son handler.
- **Configuration** : `application.properties` (`notafrais.plafond-repas-eur`, datasource SQLite). `application-prod.properties` est hors dépôt (secrets).

## Tests

- Chaque classe de test étend `BaseTest` : `@SpringBootTest` + `MockMvc`, avec une base SQLite jetable dans un `@TempDir` peuplée par `seed.sql`, et le contexte recréé après chaque classe. Les assertions s'appuient sur les données du seed (employés 1 à 8, notes de mars à mai 2026).
- Nommage `methode_cas` et corps structuré en commentaires `// Préparation`, `// Action`, `// Vérification`.
- `RetraitTest` est une spécification `@Disabled` d'une fonctionnalité non encore implémentée (statut `RETIREE`). La retirer de `@Disabled` une fois la fonctionnalité écrite.

## Scripts

- `scripts/creer_issues.sh` : crée les issues GitHub du projet via `gh` (une seule fois par dépôt).
- `scripts/demo_bug1.sh` : reproduit le ticket #347 contre une instance lancée.
