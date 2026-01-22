-- Jeu de données NotaFrais : schéma + données de démonstration.
-- Exécuté automatiquement au premier lancement de l'application.

CREATE TABLE employes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    telephone TEXT,
    iban TEXT
);

CREATE TABLE notes_frais (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    employe_id INTEGER NOT NULL REFERENCES employes(id),
    date_note TEXT NOT NULL,
    categorie TEXT NOT NULL,
    libelle TEXT NOT NULL,
    montant_ht REAL NOT NULL,
    statut TEXT NOT NULL DEFAULT 'soumise'
);

INSERT INTO employes (id, nom, prenom, email, telephone, iban) VALUES
(1, 'Garnier', 'Sophie', 'sophie.garnier@alderan-conseil.fr', '06 12 45 78 32', 'FR7630006000011234567890189'),
(2, 'Moreau', 'Julien', 'julien.moreau@alderan-conseil.fr', '06 71 23 90 45', 'FR1420041010050500013M02606'),
(3, 'Benali', 'Karim', 'karim.benali@alderan-conseil.fr', '07 58 34 12 76', 'FR3330002005500000157841Z25'),
(4, 'Lefebvre', 'Claire', 'claire.lefebvre@alderan-conseil.fr', '06 44 87 21 09', 'FR8912739000309876543210907'),
(5, 'Nguyen', 'Thomas', 'thomas.nguyen@alderan-conseil.fr', '07 63 55 48 20', 'FR5510096000701234567890123'),
(6, 'Dubois', 'Amandine', 'amandine.dubois@alderan-conseil.fr', '06 98 12 37 54', 'FR4230003000405000012345678'),
(7, 'Rossi', 'Marc', 'marc.rossi@alderan-conseil.fr', '06 25 68 41 93', 'FR6117569000509876501234567'),
(8, 'Kaddour', 'Leïla', 'leila.kaddour@alderan-conseil.fr', '07 81 09 62 35', 'FR2010278060451111000222233');

INSERT INTO notes_frais (id, employe_id, date_note, categorie, libelle, montant_ht, statut) VALUES
(1, 1, '2026-01-05', 'Transport', 'Taxi aéroport CDG', 42.00, 'validée'),
(2, 3, '2026-01-06', 'Restaurant', 'Déjeuner équipe projet Vega', 68.50, 'validée'),
(3, 2, '2026-01-08', 'Hébergement', 'Hôtel Lyon 1 nuit', 112.00, 'validée'),
(4, 5, '2026-01-09', 'Transport', 'Billet TGV Paris-Nantes', 79.00, 'validée'),
(5, 4, '2026-01-12', 'Divers', 'Fournitures atelier client', 23.90, 'refusée'),
(6, 6, '2026-01-13', 'Restaurant', 'Dîner mission Bordeaux', 31.20, 'validée'),
(7, 2, '2026-01-14', 'Transport', 'Métro / RER semaine 3', 22.95, 'soumise'),
(8, 7, '2026-01-15', 'Restaurant', 'Déjeuner client Sogelis', 54.00, 'soumise'),
(9, 8, '2026-01-19', 'Hébergement', 'Hôtel Lille 2 nuits', 176.00, 'validée'),
(10, 1, '2026-01-20', 'Divers', 'Adaptateur HDMI salle démo', 18.75, 'soumise');
