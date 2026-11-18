---
name: tests-maison
description: Conventions de tests du projet NotaFrais (JUnit 5, Spring Boot, MockMvc, base SQLite du seed). À utiliser avant d'écrire, de modifier ou de relire un test dans src/test/java, d'ajouter des tests à une feature, ou quand l'utilisateur demande « les tests » d'un changement.
---

# Tests NotaFrais : conventions maison

Tout test du projet suit les règles ci-dessous. En cas de doute, imiter `TvaTest` (test unitaire) et `NotesTest` (test HTTP).

## Emplacement et structure

- Toutes les classes de test sont dans le package racine `fr.alderanconseil.notafrais` (`src/test/java/fr/alderanconseil/notafrais/`), pas dans des sous-packages miroirs.
- Une classe par domaine ou feature, nommée `<Domaine>Test` (`NotesTest`, `TvaTest`, `IndemnitesKmTest`), **package-private** (`class`, pas `public class`), qui **étend toujours `BaseTest`**.
- Une feature qui traverse plusieurs couches peut avoir une classe dédiée à son intégration (`NotesIndemnitesKmTest` à côté de `IndemnitesKmTest`).
- La Javadoc de classe est facultative ; l'ajouter quand le périmètre n'est pas évident.

## Socle `BaseTest` : pas de mocks

- `BaseTest` démarre le vrai contexte Spring (`@SpringBootTest` + `@AutoConfigureMockMvc`) sur une base SQLite jetable (`@TempDir`) peuplée depuis `scripts/seed.sql`. Il fournit `mvc` (MockMvc), `jdbc` (JdbcTemplate) et `json` (ObjectMapper).
- **Pas de Mockito, pas de `@MockBean`** : on teste contre les vrais services et les données du seed. Un service Spring s'injecte dans la classe de test par `@Autowired private ServiceXxx service;`. Les méthodes statiques (`ServiceTva`, `Dates`) s'appellent directement.
- Le contexte et la base sont recréés **par classe**, mais partagés entre les méthodes d'une même classe, dont l'ordre n'est pas garanti : un test ne dépend jamais d'un autre. Un test qui modifie des données en crée de nouvelles (via l'API) plutôt que d'altérer celles dont d'autres tests dépendent.
- Un test destructif (schéma, suppression massive) va dans sa propre classe (`MigrationSchemaTest`).
- Les charges utiles réutilisables sont des **fabriques `protected` documentées dans `BaseTest`** (`noteRestaurant()`, `noteTransport()`, `noteDeplacementVoiture(km)`), renvoyant une `LinkedHashMap` modifiable que le test ajuste (`note.put(...)`, `note.remove(...)`). Ajouter une fabrique là plutôt que de dupliquer une `Map` dans plusieurs tests.

## Nommage des méthodes

`methodeTestee_cas`, en camelCase et en français, sans préfixe `test` ni `@DisplayName` :

- la partie gauche est la méthode métier exercée (`calculerTtc`, `enregistrerNote`, `calculerRapportMensuel`), ou pour une page / un endpoint sans méthode métier évidente, son nom (`liste_pageHtml`, `formulaireNouvelle_baremeParEmploye`) ;
- la partie droite décrit le cas : `_categorieRestaurant`, `_noteInconnue`, `_arrondiAuCentime`, `_viaApi`, `_sansPuissanceFiscale`.
- A la fin de chaque nom de méthode de test, un numéro de série de 14 caractères numérique qui commencent obligatoirement par '0000' et terminent par 'T' (exemple : `_0000123456789T`) est ajouté pour garantir l'unicité des noms de méthodes de test. Ce numéro est un identifiant unique dans la suite de tests et doit suivre l'odre dans lequel les tests sont exécutés. Il faut remettre à jour les anciens numéros de tests si de nouveaux tests sont ajoutés pour maintenir l'ordre et l'unicité.

## Corps du test : Préparation / Action / Vérification

Chaque test est découpé par trois commentaires exacts, séparés par une ligne vide :

```java
@Test
void calculerIndemnite_baremeCinqCv() {
    // Préparation
    double distanceKm = 100;

    // Action
    IndemniteKm resultat = service.calculerIndemnite(5, distanceKm);

    // Vérification
    assertEquals(63.60, resultat.indemnite(), 0.001);
}
```

- Un commentaire peut porter une précision après deux-points : `// Préparation : l'employé 3 a un véhicule de 9 CV, ramené à 7 CV`.
- Quand l'action et la vérification sont indissociables (chaîne MockMvc `perform(...).andExpect(...)`, `assertThrows`), un seul bloc `// Action et vérification`.
- Rien à préparer : garder le commentaire et l'expliquer, par exemple `// Préparation` suivi de `// (jeu de données du seed)`, ou omettre le bloc si le test n'a qu'un bloc `// Action et vérification`.
- Une valeur saisie en préparation porte un nom parlant (`montantHt`, `distanceKm`, `idInconnu`) plutôt qu'un littéral noyé dans l'appel.

## Valeurs attendues

- La valeur attendue se **déduit de la règle métier, jamais de la sortie du code**. Écrire le calcul en commentaire quand il n'est pas immédiat : `// 5 CV x 100 km = 63,60 €`, `// 41,60 € HT, TVA 10 % = 45,76 € TTC`.
- Les montants sont des `double` : toujours `assertEquals(attendu, obtenu, delta)` avec **`0.001`** pour un montant unitaire et **`0.01`** pour une somme de plusieurs montants arrondis.
- Pour un agrégat sur les données du seed (rapports, export), recalculer l'attendu depuis la base avec `jdbc.queryForList(...)` et les services de calcul (`ServiceTva.calculerTtc`), plutôt que figer un total ; vérifier aussi que l'attendu n'est pas vide (`assertFalse(attendu.isEmpty())` / `assertTrue(attendu > 0.0)`).
- Un id ou un employé du seed utilisé en dur est expliqué en commentaire (`// La note 1 du seed est au statut VALIDEE.`). Modifier `scripts/seed.sql` impose de relancer et d'ajuster les tests qui s'appuient dessus.

## Tests HTTP (MockMvc)

- JSON par défaut ; page HTML avec `.accept(MediaType.TEXT_HTML)`.
- Requête JSON : `post(...).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(charge))`. Formulaire : `contentType(MediaType.APPLICATION_FORM_URLENCODED)` + `.param(...)`.
- Vérifier avec `status().isXxx()` et `jsonPath("$.champ").value(...)` ; pour une liste, désérialiser avec `json.readValue(corps, new TypeReference<>() {})`.
- Lire le corps avec `getContentAsString(StandardCharsets.UTF_8)` dès qu'il contient des accents.
- Après une création, relire la ressource (`get("/notes/" + id)`) pour vérifier ce qui a été enregistré, pas seulement la réponse de création.

## Cas d'erreur

- Côté service : `assertThrows(ExceptionMetierPrecise.class, () -> ...)` avec la sous-classe la plus précise de `ErreurMetier` (`BaremeInconnu`, `NoteIntrouvable`…).
- Côté HTTP : vérifier le code attendu par `GestionnaireErreurs` (`NoteIntrouvable` → 404, `CategorieInvalide`/`PlafondDepasse`/`BaremeInconnu` → 422, autre `ErreurMetier` → 400) et la présence de `$.erreur`, avec `containsString(...)` sur un fragment stable du message si son contenu compte.
- Tester au moins le cas nominal, les bornes (zéro, arrondi, limites d'intervalle) et chaque erreur métier que le code peut lever.

## Spécifications désactivées

Une classe `@Disabled("Spécification à implémenter — retirer cette annotation pour activer")` (comme `RetraitTest`) est une spécification exécutable d'une feature à venir : ne pas la supprimer ni la « corriger ». Pour implémenter la feature, retirer l'annotation, constater l'échec pour la bonne raison, puis implémenter jusqu'au vert.

## Imports et style

- Imports statiques : `org.junit.jupiter.api.Assertions.*` (un import par assertion), `MockMvcRequestBuilders.get/post`, `MockMvcResultMatchers.status/jsonPath/content/flash`, `org.hamcrest.Matchers.containsString/nullValue`.
- Commentaires, noms et messages en français, comme le reste du code.

## Lancer les tests

```bash
./mvnw test                                    # toute la suite
./mvnw test -Dtest=IndemnitesKmTest            # une classe
./mvnw test -Dtest=NotesTest#enregistrerNote_viaApi   # un test
```

Un hook du projet (`.claude/settings.json`) relance toute la suite avant chaque commande Bash et la bloque si un test échoue : un test rouge empêche donc aussi les commandes suivantes, dont les commits. Corriger un test en échec en priorité.
