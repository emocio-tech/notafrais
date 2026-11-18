---
name: verifier-avant-commit
description: Contrôle qualité obligatoire avant tout commit dans NotaFrais - suite de tests complète au vert, tests au format Préparation/Action/Vérification (arrange-act-assert), couverture JaCoCo à 100 % des lignes et branches (les deux issues de chaque booléen) du code nouveau ou modifié, noms de tests concis avec un @DisplayName pertinent. À utiliser dès que Claude s'apprête à commiter, que l'utilisateur demande « commit », « commite », « valide mes modifs », « prépare le commit », ouvre une PR, ou termine une fonctionnalité / un correctif et veut la livrer, même s'il ne parle pas explicitement de tests ou de couverture.
---

# Vérifier avant de commiter

Un commit dans NotaFrais n'est fait que lorsque les quatre contrôles ci-dessous passent. L'idée : chaque commit doit être livrable tel quel, et ses tests doivent à la fois prouver que le nouveau code marche dans tous ses cas et se lire comme une spécification.

Si un contrôle échoue, corriger (le code ou les tests) puis tout relancer. Ne jamais commiter « en attendant », ne pas désactiver ni affaiblir un test existant pour le faire passer, ne pas utiliser `--no-verify`. Si un échec ne peut pas être résolu (test déjà rouge sur `main`, dépendance externe), s'arrêter et l'expliquer à l'utilisateur au lieu de commiter.

## 1. Écrire ou compléter les tests

Pour chaque méthode nouvelle ou modifiée dans `src/main/java` :

**Couvrir chaque chemin.** Lister les branches de la méthode avant d'écrire les tests : chaque `if`/`else`, opérateur ternaire, `&&`/`||` (chaque opérande peut court-circuiter), `switch`, boucle exécutée zéro ou plusieurs fois, exception levée. Chaque condition booléenne doit être vue à `true` **et** à `false` par au moins un test : c'est ce que mesure la couverture de branches, et c'est là que se cachent les bugs (le cas « non » oublié). Couvrir aussi les erreurs métier et leur traduction HTTP par `GestionnaireErreurs` (404, 422, 400) quand la méthode est exposée par un contrôleur.

**Format Préparation / Action / Vérification.** C'est l'arrange-act-assert du projet, en français :

```java
@Test
@DisplayName("Un repas au-delà du plafond est refusé avec une erreur 422")
void creer_repasAuDelaDuPlafond() throws Exception {
    // Préparation
    Map<String, Object> note = noteRestaurant();
    note.put("montantHt", 80.00);

    // Action
    ResultActions reponse = mvc.perform(post("/notes")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(note)));

    // Vérification
    reponse.andExpect(status().isUnprocessableEntity())
           .andExpect(jsonPath("$.erreur").exists());
}
```

- Une seule action par test : si on a besoin de deux actions, ce sont deux tests.
- Sans préparation, `// Action et vérification` est accepté (cas déjà présent dans le dépôt) quand l'action et l'assertion tiennent en une chaîne MockMvc ou un `assertThrows`. Préférer les trois blocs dès qu'il y a une préparation.
- Les tests étendent `BaseTest` et s'appuient sur les données de `scripts/seed.sql` (employés 1 à 8, notes de mars à mai 2026).

**Nom concis, description pertinente.**
- Nom de méthode `methode_cas` en français et camelCase, court : il identifie le cas, il ne le raconte pas. `verifier_renvoieStatutOk`, `calculer_baremeInconnu` ; pas `calculerIndemnite_quandLaPuissanceEstInconnueAlorsLeveUneErreur`.
- `@DisplayName` obligatoire sur chaque test : une phrase qui dit **le comportement attendu et pourquoi il compte**, compréhensible sans lire le code. « GET /sante répond 200 avec le statut ok » plutôt que « test sante ». Éviter de répéter le nom de la méthode.
- Appliquer ces règles aux tests que l'on écrit ou modifie ; ne pas réécrire les anciens tests hors du périmètre du commit.

## 2. Lancer toute la suite avec la couverture

Depuis la racine du dépôt :

```
./mvnw clean test
```

(`.\mvnw.cmd clean test` sous PowerShell.) `clean` est nécessaire : `target/surefire-reports` peut contenir des rapports de classes de test supprimées qui fausseraient la lecture, et un `jacoco.xml` périmé fausserait la couverture.

Exiger `BUILD SUCCESS`, 0 échec et 0 erreur. Les tests `@Disabled` existants (`RetraitTest`) restent ignorés, mais ne pas ajouter de nouveau `@Disabled` pour faire passer la suite.

## 3. Vérifier la couverture des modifications

```
python .claude/skills/verifier-avant-commit/scripts/couverture_modifs.py
```

Le script compare l'arbre de travail à `HEAD` (fichiers non suivis inclus) et, pour chaque ligne de production ajoutée ou modifiée, lit `target/site/jacoco/jacoco.xml`. Il liste par méthode les lignes jamais exécutées et les branches jamais prises, et sort en 1 tant qu'il en reste. Avec `--base main`, il couvre toute la branche.

L'objectif est 100 % des lignes et branches **du code touché**, pas du projet entier. Pour chaque manque, ajouter le test du cas oublié (souvent l'issue `false` d'une condition), revenir à l'étape 2. Si une branche est réellement inatteignable, c'est du code mort : le supprimer plutôt que de l'exclure.

Sans Python, ouvrir `target/site/jacoco/index.html` et vérifier les classes modifiées : aucune ligne rouge, aucun losange jaune ou rouge.

## 4. Relire puis commiter

Avant `git commit`, relire le diff des tests :
- chaque test a les blocs Préparation / Action / Vérification et un `@DisplayName` qui décrit un comportement ;
- chaque branche signalée à l'étape 3 a son test ;
- aucun test existant n'a été supprimé ou affaibli sans raison expliquée.

Puis commiter en suivant le style des messages du dépôt (`feat:`, `fix:`, `refacto:`, `chore:`, `docs:` puis une description en français), sans y inclure les fichiers de `target/` ni `notafrais.db`.

Dans le compte rendu à l'utilisateur, donner : le nombre de tests passés, le résultat du script de couverture et les tests ajoutés pour couvrir des branches.
