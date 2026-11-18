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

## Export CSV mensuel

```
GET /export/{annee}/{mois}
```

Télécharge les notes de frais d'un mois au format CSV, par exemple pour la
comptabilité.

- `annee` : année sur quatre chiffres (`2026`).
- `mois` : numéro du mois, de 1 à 12, avec ou sans zéro initial (`4` ou `04`).

### Filtres

- Seules les notes au statut `VALIDEE` sont exportées : les notes `SOUMISE`
  et `REFUSEE` sont ignorées.
- Une note appartient au mois selon sa date (`date_note`).
- Les lignes sont triées par date puis par identifiant.
- Un mois sans note validée (ou un mois hors de 1 à 12) renvoie un CSV
  réduit à la ligne d'en-tête.

### Réponse

- `Content-Type: text/csv;charset=UTF-8`
- `Content-Disposition: attachment; filename="notes-AAAA-MM.csv"`
- Séparateur point-virgule, une ligne d'en-tête, fins de ligne `\n`.

| Colonne      | Contenu                                                       |
|--------------|---------------------------------------------------------------|
| `id`         | Identifiant de la note                                        |
| `date`       | Date de la note, au format ISO `AAAA-MM-JJ`                   |
| `employe`    | Prénom et nom de l'employé                                    |
| `categorie`  | Catégorie telle que saisie (`Transport`, `Hébergement`…)      |
| `libelle`    | Libellé de la note                                            |
| `montant_ht` | Montant hors taxes                                            |
| `tva`        | Montant de TVA, selon le taux de la catégorie                 |
| `ttc`        | Montant toutes taxes comprises                                |

Les montants ont deux décimales et un point comme séparateur décimal. TVA et
TTC sont recalculés à partir du HT, arrondis au centime : 10 % pour
`Restaurant`, `Transport` et `Hébergement`, 20 % pour `Divers` et toute autre
catégorie.

Les valeurs ne sont ni entourées de guillemets ni échappées : un point-virgule
dans un libellé décale les colonnes de la ligne concernée.

### Exemple

```
curl -OJ http://localhost:8080/export/2026/4
```

Le fichier `notes-2026-04.csv` obtenu avec les données du seed commence par :

```
id;date;employe;categorie;libelle;montant_ht;tva;ttc
16;2026-04-01;Camille Lemoine;Transport;Billet TGV Paris-Bordeaux audit Sequoia;89.00;8.90;97.90
18;2026-04-02;Hugo Marchand;Hébergement;Hôtel Bordeaux 1 nuit audit Sequoia;102.00;10.20;112.20
20;2026-04-07;Lucas Berger;Transport;Taxi aéroport Mérignac;28.50;2.85;31.35
```

## Déploiement

Le déploiement sur `srv-notafrais-01` est décrit sur le wiki interne :
http://wiki.alderan.local/outils-internes/notafrais/deploiement

## Contact

Julien Moreau (pôle outils internes)
