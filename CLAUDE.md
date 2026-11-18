# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

NotaFrais : application web interne (Spring Boot 4.1, Java 17, Thymeleaf, SQLite via Spring Data JPA / Hibernate, schéma Flyway) de gestion des notes de frais d'Alderan Conseil. Code, commentaires, messages d'erreur, noms de tests et messages de commit sont **en français**.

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

- **Schéma géré par Flyway** (`src/main/resources/db/migration/`) : `V1__schema.sql` (tables `employes` et `notes`), `V2__donnees_demo.sql` (données de démonstration). `notafrais.db` (ignorée par git) est créée et migrée au démarrage. Pour repartir des données de démonstration, supprimer `notafrais.db`.
- **Toute évolution de schéma est une nouvelle migration `V3__…sql`** : ne jamais modifier une migration déjà appliquée (somme de contrôle Flyway). Hibernate ne crée rien (`ddl-auto=validate`) : il vérifie au démarrage que les entités correspondent au schéma, donc entité et migration évoluent ensemble.
- Une base créée avant Flyway (ancien `scripts/seed.sql` + colonnes `puissance_fiscale` / `distance_km`) est reprise en version 2 (`baseline-on-migrate`, `baseline-version=2`).
- Accès aux données uniquement par des `JpaRepository` (`repository/`) : `ExpenseRepository` et `EmployeeRepository`, sur les entités `model/entity/ExpenseEntity` et `EmployeeEntity` (noms de colonnes de la base, date en `String` `yyyy-MM-dd`, statut en `String`). Pas de JdbcTemplate.
- Les méthodes par défaut de `ExpenseRepository` convertissent les entités en record `Expense` (`ExpenseEntity.toExpense()`), le modèle de lecture des services et des templates. Les requêtes chargent l'employé avec la note (`@EntityGraph(attributePaths = "employe")`) : une requête sans ce graphe ferait échouer `toExpense()` (association paresseuse, `open-in-view=false`).
- SQLite : dialecte communautaire `org.hibernate.community.dialect.SQLiteDialect` ; les colonnes `INTEGER` / `REAL` sont déclarées avec `columnDefinition` pour passer la validation Hibernate.
- Les montants sont des `double` arrondis au centime avec `Math.round(x * 100) / 100.0`.

## Architecture

`controller/` → `service/` → `repository/` (`ExpenseRepository`, `EmployeeRepository`), avec les records métier de `model/` (`Expense` porte déjà le nom complet de l'employé) et les entités JPA de `model/entity/`. Les exceptions métier sont dans `exception/`, les utilitaires de dates dans `util/DateUtils`. Conventions : noms de classes en anglais, suffixes `Controller` / `Service` / `Repository`, pas d'interface pour les services ni les controllers.

- **DTO** (`dto/`, records) : tout ce qu'un controller renvoie (JSON ou modèle Thymeleaf) est un DTO (`ExpenseDto`, `SavedExpenseDto`, `MileageAllowanceDto`, `EmployeeDto`, `EmployeeFormDto`, `ReportLineDto`, `ErrorDto`) ; la saisie d'une note (JSON ou formulaire, via `@ModelAttribute`) est un `ExpenseRequestDto`. Pas de `Map<String, Object>` pour représenter un JSON.
- **Mapping** : les services convertissent en DTO au moment du `return`, avec les mappers MapStruct de `mapper/` (`@Mapper(componentModel = SPRING)`, injectés ; `unmappedTargetPolicy=ERROR` dans le `pom.xml` : un champ de DTO non alimenté fait échouer la compilation). Les controllers ne font aucun mapping : ils renvoient le DTO du service. Seul `GlobalExceptionHandler` construit directement son `ErrorDto`.
- Une méthode de service appelée par un controller renvoie un DTO ; les calculs réutilisés entre services restent sur les records métier (`MileageAllowanceService.calculerIndemnite` → `MileageAllowance`, et `simulerIndemnite` → DTO pour l'API).
- **Repositories** : pas de `Map` en retour ; une lecture partielle passe par une projection Spring Data (`repository/projection/`, par exemple `EmployeeSummary` avec alias JPQL `as id`, `as libelle`…).

- **HTML ou JSON sur la même route** : `ExpenseController` et `ReportController` renvoient la vue Thymeleaf si l'en-tête `Accept` contient `text/html`, sinon du JSON. La création de note existe en deux variantes sur `POST /notes`, distinguées par `consumes` (formulaire / JSON).
- **Erreurs** : exceptions métier dans `exception/`, toutes sous-classes de `BusinessException`, traduites en HTTP par `GlobalExceptionHandler` (`@ControllerAdvice` : corps `ErrorDto` `{"erreur": "..."}` pour l'API, page `erreur.html` si `Accept: text/html`) : `ExpenseNotFoundException` → 404, `ForbiddenOperationException` → 403, `InvalidCredentialsException` → 401, `InvalidCategoryException`/`MealCeilingExceededException`/`UnknownMileageRateException` → 422, autres `BusinessException` → 400. Le formulaire HTML intercepte `BusinessException` pour réafficher la page avec le message.
- **TVA** : `VatService` (méthodes statiques) porte les taux par catégorie (normalisée sans accents ni casse). Toujours calculer le TTC d'une note via `VatService.calculerTtc(Expense)` — utilisée par le détail, la liste, les rapports et l'export — car une indemnité kilométrique n'a pas de TVA (TTC = HT).
- **Indemnités kilométriques** : une note de catégorie Transport avec `distance_km` non nulle est un déplacement en voiture personnelle. Son `montant_ht` est calculé à l'enregistrement par `MileageAllowanceService` (barème 2026, tranche jusqu'à 5 000 km, puissance ramenée dans [2, 7] CV avec message `ajustement`) à partir de `employes.puissance_fiscale`. `GET /indemnites-km` accepte `puissanceFiscale` ou `employeId` (+ `distanceKm`) ; le formulaire `nouvelle.html` l'appelle pour afficher le montant à la volée (aucun calcul côté front). `GeoService` (OpenRouteService, clé `GEO_API_KEY`) ne sert qu'aux distances.
- **Rapports / export** : seules les notes au statut `VALIDEE` sont agrégées (`ReportService`) ou exportées en CSV `;` (`ExportService`), limitées à l'équipe pour un RH.

## Sécurité

- **Rôles hiérarchiques** (`model/Role`, `RoleHierarchy` dans `security/SecurityConfig`) : `ROLE_ADMIN > ROLE_RH > ROLE_EMPLOYEE > ROLE_USER`. `ROLE_USER` se connecte mais n'accède à rien (page `/compte-en-attente`) ; il faut au moins `ROLE_EMPLOYEE`. Un compte (`comptes`, migration `V3`) a un rôle et, sauf USER/ADMIN, une fiche `employes`.
- **Rattachement RH** : `employes.rh_id`. Seul le RH rattaché valide, refuse ou remet en attente les notes d'un employé ; un RH est rattaché à un autre RH et ne décide jamais sur ses propres notes. L'admin peut tout. Ces règles sont dans `service/ExpenseAuthorizationService` (et non dans les controllers) : toute méthode de service exposée reçoit le `CurrentUser` et lève `ForbiddenOperationException` (403, message explicite). `SecurityConfig` ne fixe que le rôle minimal par route (`/admin/**` ADMIN, `/rapports/**` et `/export/**` RH, le reste EMPLOYEE).
- **Jetons JWT HS256, sans session** (`JwtService`, clé `NOTAFRAIS_JWT_SECRET` ≥ 32 octets, sinon clé aléatoire au démarrage) :
  - **pages** : cookie HttpOnly `NOTAFRAIS_JWT` posé par `POST /connexion`, lu par `JwtCookieAuthenticationFilter` ; ces requêtes sont soumises au **CSRF** (`CookieCsrfTokenRepository`), donc tout formulaire POST utilise `th:action` (qui ajoute `_csrf`) ;
  - **API** : `POST /api/auth/token` → `{token}`, puis `Authorization: Bearer`, lu par le serveur de ressources OAuth2 (exempté de CSRF). Ne pas faire lire le cookie par le `BearerTokenResolver` du serveur de ressources : il exempterait les formulaires du CSRF.
- Le compte est **relu en base à chaque requête** (`CurrentUserAuthenticationConverter`) : un changement de rôle ou de RH s'applique sans reconnexion. Les controllers récupèrent l'utilisateur par `@AuthenticationPrincipal CurrentUser` ; `CurrentUserAdvice` met `moi` (`CurrentUserDto`) dans le modèle des pages pour la navigation selon le rôle.
- Erreurs de sécurité (`SecurityErrorHandlers`) : page → redirection `/connexion` ou page `erreur.html` 403 ; API → 401/403 `{"erreur"}`.
- **Comptes de démo** (mot de passe `NotaFrais2026!`) : `admin@`, `invite@` (USER), RH `hugo.marchand@` (équipe 1, 3, 4, 5, 7) et `lea.fontaine@` (équipe 2, 6, 8), employés `prenom.nom@alderan-conseil.fr`.

## Tests

- Les tests étendent `BaseTest` : `@SpringBootTest` + MockMvc, base SQLite jetable dans un `@TempDir` créée par les migrations Flyway, contexte recréé après chaque classe. Les tests s'appuient donc sur les données de démonstration de `V2__donnees_demo.sql` (ids de notes et d'employés) : les modifier peut casser des tests.
- Exception : les tests de repositories (`ExpenseRepositoryTest`, `EmployeeRepositoryTest`) étendent `BaseRepositoryTest` : `@DataJpaTest` (tranche JPA seule, Flyway appliqué) sur une base SQLite jetable, chaque test dans une transaction annulée. Appeler `ecrireEtOublier()` (flush + clear) avant de relire une note enregistrée dans le test.
- `BaseTest` fournit des fabriques de charges utiles (`noteRestaurant()`, `noteTransport()`, `noteDeplacementVoiture(km)`).
- Authentification : `mvc` agit en **administrateur** (cookie JWT réel + CSRF) ; `mvcEn(CAMILLE | HUGO_RH | LEA_RH | NATHAN | INVITE)` agit avec un compte de démo, `mvcAnonyme()` sans compte, `mvcSansCsrf(email)` sans jeton CSRF. Les règles d'accès se testent dans `AuthentificationTest`, `AutorisationsTest` et `AdminComptesTest`.
- Convention : méthodes nommées `methodeTestee_cas`, corps structuré par les commentaires `// Préparation`, `// Action`, `// Vérification`.
