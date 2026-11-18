-- Schéma NotaFrais : employés et notes de frais.

CREATE TABLE employes (
    id INTEGER PRIMARY KEY,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    email TEXT NOT NULL,
    telephone TEXT NOT NULL,
    iban TEXT NOT NULL,
    puissance_fiscale INTEGER
);

CREATE TABLE notes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    employe_id INTEGER NOT NULL REFERENCES employes(id),
    date_note TEXT NOT NULL,
    categorie TEXT NOT NULL,
    libelle TEXT NOT NULL,
    montant_ht REAL NOT NULL,
    statut TEXT NOT NULL,
    distance_km REAL
);
