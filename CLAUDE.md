# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

NotaFrais : application web interne (Spring Boot 4.1, Java 17, Thymeleaf, SQLite via JdbcTemplate) de gestion des notes de frais d'Alderan Conseil. Code, commentaires, messages d'erreur, noms de tests et messages de commit sont **en français**.

## Commandes

```bash
./mvnw spring-boot:run                                   # http://localhost:8080
./mvnw test                                              # toute la suite
./mvnw test -Dtest=IndemnitesKmTest                      # une classe
./mvnw test -Dtest=NotesTest#enregistrerNote_viaApi      # un test
```

- Java 17 requis (minimum de Spring Boot 4). Pas de linter configuré.
- Spring Boot 4 : Jackson 3 (packages `tools.jackson.*`, `JsonMapper`), starters `spring-boot-starter-webmvc` / `spring-boot-starter-webmvc-test`, `HttpStatus.UNPROCESSABLE_CONTENT` (422).
- Hook (`.claude/hooks/tests-avant-commit.sh`) : avant toute commande Bash contenant un `git commit`, toute la suite est lancée ; le commit est bloqué si un test échoue (détail dans `target/hook-tests.log`).
- `spring.thymeleaf.cache=false` : les templates sont rechargés à chaud, **pas le code Java**. Après une modification Java, redémarrer l'application, sinon les templates à jour appellent l'ancien code.
- `RetraitTest` est volontairement `@Disabled` : spécification exécutable d'une feature à implémenter (TP), à ne pas « corriger » en la supprimant.

## Base de données

- `notafrais.db` (ignorée par git) est créée au premier lancement par `DatabaseInitializer` en exécutant `scripts/seed.sql` (découpé sur `;` en fin de ligne, lignes `--` ignorées).
- Si la base existe déjà, `ExpenseRepository.migrerSchema()` ajoute les colonnes apparues depuis (`ALTER TABLE` si absentes). **Toute nouvelle colonne doit être ajoutée à la fois dans `seed.sql` et dans `migrerSchema()`**. Pour repartir des données du seed, supprimer `notafrais.db`.
- Tout le SQL est centralisé dans `repository/ExpenseRepository.java` ; les services ne touchent pas JdbcTemplate.
- Les montants sont des `double` arrondis au centime avec `Math.round(x * 100) / 100.0`.

## Architecture

`controller/` → `service/` → `repository/ExpenseRepository`, avec les records de `model/` (`Expense` porte déjà le nom complet de l'employé). Les exceptions métier sont dans `exception/`, l'initialisation de la base dans `config/DatabaseInitializer`, les utilitaires de dates dans `util/DateUtils`. Conventions : noms de classes en anglais, suffixes `Controller` / `Service` / `Repository`, pas d'interface pour les services ni les controllers.

- **HTML ou JSON sur la même route** : `ExpenseController` et `ReportController` renvoient la vue Thymeleaf si l'en-tête `Accept` contient `text/html`, sinon du JSON. La création de note existe en deux variantes sur `POST /notes`, distinguées par `consumes` (formulaire / JSON).
- **Erreurs** : exceptions métier dans `exception/`, toutes sous-classes de `BusinessException`, traduites en HTTP par `GlobalExceptionHandler` (`@RestControllerAdvice`, corps `{"erreur": "..."}`) : `ExpenseNotFoundException` → 404, `InvalidCategoryException`/`MealCeilingExceededException`/`UnknownMileageRateException` → 422, autres `BusinessException` → 400. Le formulaire HTML intercepte `BusinessException` pour réafficher la page avec le message.
- **TVA** : `VatService` (méthodes statiques) porte les taux par catégorie (normalisée sans accents ni casse). Toujours calculer le TTC d'une note via `VatService.calculerTtc(Expense)` — utilisée par le détail, la liste, les rapports et l'export — car une indemnité kilométrique n'a pas de TVA (TTC = HT).
- **Indemnités kilométriques** : une note de catégorie Transport avec `distance_km` non nulle est un déplacement en voiture personnelle. Son `montant_ht` est calculé à l'enregistrement par `MileageAllowanceService` (barème 2026, tranche jusqu'à 5 000 km, puissance ramenée dans [2, 7] CV avec message `ajustement`) à partir de `employes.puissance_fiscale`. `GET /indemnites-km` accepte `puissanceFiscale` ou `employeId` (+ `distanceKm`) ; le formulaire `nouvelle.html` l'appelle pour afficher le montant à la volée (aucun calcul côté front). `GeoService` (OpenRouteService, clé `GEO_API_KEY`) ne sert qu'aux distances.
- **Rapports / export** : seules les notes au statut `VALIDEE` sont agrégées (`ReportService`) ou exportées en CSV `;` (`ExportService`).

## Tests

- Tous les tests étendent `BaseTest` : `@SpringBootTest` + MockMvc, base SQLite jetable dans un `@TempDir` peuplée depuis `seed.sql`, contexte recréé après chaque classe. Les tests s'appuient donc sur les données du seed (ids de notes et d'employés) : modifier le seed peut casser des tests.
- `BaseTest` fournit des fabriques de charges utiles (`noteRestaurant()`, `noteTransport()`, `noteDeplacementVoiture(km)`).
- Convention : méthodes nommées `methodeTestee_cas`, corps structuré par les commentaires `// Préparation`, `// Action`, `// Vérification`.
