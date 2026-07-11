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
    statut TEXT NOT NULL DEFAULT 'SOUMISE'
);


INSERT INTO employes (id, nom, prenom, email, telephone, iban) VALUES
(1, 'Charvet', 'Élise', 'elise.charvet@alderan-conseil.fr', '06 51 20 47 88', 'FR7611315000011002003004052'),
(2, 'Berthier', 'Paul', 'paul.berthier@alderan-conseil.fr', '07 32 84 16 59', 'FR7630056009991000200030044'),
(3, 'Okafor', 'Daniel', 'daniel.okafor@alderan-conseil.fr', '06 17 92 63 40', 'FR7612548029981111222233307'),
(4, 'Vasseur', 'Hélène', 'helene.vasseur@alderan-conseil.fr', '06 74 08 35 96', 'FR7610278036212000300040015'),
(5, 'Tissot', 'Romain', 'romain.tissot@alderan-conseil.fr', '07 45 26 81 03', 'FR7616598000019876012345603'),
(6, 'Naceri', 'Yasmine', 'yasmine.naceri@alderan-conseil.fr', '06 29 53 70 14', 'FR7614410000031234509876120'),
(7, 'Kowalski', 'Adam', 'adam.kowalski@alderan-conseil.fr', '06 83 46 05 27', 'FR7617515900001112223334455'),
(8, 'Delorme', 'Agnès', 'agnes.delorme@alderan-conseil.fr', '07 96 31 58 42', 'FR7610107001019998887776663');

INSERT INTO notes_frais (id, employe_id, date_note, categorie, libelle, montant_ht, statut) VALUES
(1, 1, '2026-03-02', 'Transport', 'Taxi aéroport CDG', 42.00, 'VALIDEE'),
(2, 3, '2026-03-03', 'Restaurant', 'Déjeuner équipe projet Vega', 68.50, 'VALIDEE'),
(3, 2, '2026-03-04', 'Hébergement', 'Hôtel Lyon 1 nuit', 112.00, 'VALIDEE'),
(4, 5, '2026-03-05', 'Transport', 'Billet TGV Paris-Nantes', 79.00, 'VALIDEE'),
(5, 4, '2026-03-09', 'Divers', 'Fournitures atelier client', 23.90, 'VALIDEE'),
(6, 6, '2026-03-10', 'Restaurant', 'Dîner mission Bordeaux', 31.20, 'REFUSEE'),
(7, 2, '2026-03-11', 'Transport', 'Métro / RER semaine 11', 22.95, 'VALIDEE'),
(8, 7, '2026-03-12', 'Restaurant', 'Déjeuner client Sogelis', 54.00, 'VALIDEE'),
(9, 8, '2026-03-13', 'Hébergement', 'Hôtel Lille 2 nuits', 176.00, 'VALIDEE'),
(10, 1, '2026-03-16', 'Divers', 'Adaptateur HDMI salle démo', 18.75, 'VALIDEE'),
(11, 5, '2026-03-18', 'Restaurant', 'Déjeuner soutenance Vega', 47.30, 'REFUSEE'),
(12, 3, '2026-03-19', 'Transport', 'Location voiture 1 jour', 65.40, 'VALIDEE'),
(13, 6, '2026-03-23', 'Transport', 'Billet TER Marseille-Aix', 8.90, 'VALIDEE'),
(14, 4, '2026-03-25', 'Restaurant', 'Repas déplacement Rennes', 26.80, 'VALIDEE'),
(15, 8, '2026-03-30', 'Divers', 'Impression dossiers appel offre', 34.50, 'VALIDEE'),
(16, 2, '2026-04-01', 'Transport', 'Taxi gare de Lyon', 18.60, 'VALIDEE'),
(17, 3, '2026-04-08', 'Restaurant', 'Déjeuner client', 45.00, 'VALIDEE'),
(18, 1, '2026-04-02', 'Hébergement', 'Hôtel Nantes 1 nuit', 98.00, 'VALIDEE'),
(19, 5, '2026-04-06', 'Restaurant', 'Déjeuner partenaire Nexio', 52.40, 'VALIDEE'),
(20, 7, '2026-04-07', 'Transport', 'Billet TGV Paris-Lyon', 86.00, 'VALIDEE'),
(21, 4, '2026-04-09', 'Divers', 'Câbles réseau maquette', 41.25, 'REFUSEE'),
(22, 6, '2026-04-10', 'Restaurant', 'Repas équipe recette', 63.10, 'VALIDEE'),
(23, 8, '2026-04-14', 'Hébergement', 'Hôtel Toulouse 2 nuits', 189.00, 'VALIDEE'),
(24, 2, '2026-04-15', 'Restaurant', 'Déjeuner comité pilotage', 38.90, 'VALIDEE'),
(25, 1, '2026-04-16', 'Transport', 'Parking aéroport Orly', 27.50, 'VALIDEE'),
(26, 3, '2026-04-17', 'Divers', 'Licence outil maquettage 1 mois', 29.00, 'VALIDEE'),
(27, 5, '2026-04-21', 'Transport', 'Métro / RER semaine 17', 22.95, 'VALIDEE'),
(28, 7, '2026-04-22', 'Restaurant', 'Dîner déplacement Lille', 33.70, 'SOUMISE'),
(29, 4, '2026-04-23', 'Hébergement', 'Hôtel Strasbourg 1 nuit', 104.00, 'VALIDEE'),
(30, 6, '2026-04-27', 'Restaurant', 'Déjeuner client Ternova', 58.20, 'REFUSEE'),
(31, 8, '2026-04-29', 'Transport', 'Taxi retour mission', 46.80, 'VALIDEE'),
(32, 1, '2026-05-04', 'Restaurant', 'Déjeuner point projet Antares', 44.60, 'VALIDEE'),
(33, 2, '2026-05-05', 'Transport', 'Billet TGV Paris-Bordeaux', 94.00, 'VALIDEE'),
(34, 3, '2026-05-06', 'Hébergement', 'Hôtel Bordeaux 1 nuit', 121.00, 'SOUMISE'),
(35, 5, '2026-05-07', 'Divers', 'Casque audio réunions client', 79.90, 'REFUSEE'),
(36, 7, '2026-05-11', 'Restaurant', 'Déjeuner recrutement', 36.40, 'VALIDEE'),
(37, 4, '2026-05-12', 'Transport', 'Taxi client La Défense', 24.30, 'VALIDEE'),
(38, 6, '2026-05-13', 'Restaurant', 'Repas mission Marseille', 28.90, 'SOUMISE'),
(39, 8, '2026-05-18', 'Divers', 'Goodies salon RH', 66.00, 'SOUMISE'),
(40, 2, '2026-05-19', 'Hébergement', 'Hôtel Rennes 1 nuit', 92.00, 'SOUMISE'),
(41, 1, '2026-05-20', 'Transport', 'Billet TER Paris-Chartres', 16.20, 'VALIDEE'),
(42, 3, '2026-05-21', 'Restaurant', 'Déjeuner client Sogelis', 49.80, 'SOUMISE'),
(43, 5, '2026-05-25', 'Transport', 'Métro / RER semaine 22', 22.95, 'SOUMISE'),
(44, 7, '2026-05-26', 'Hébergement', 'Hôtel Nancy 1 nuit', 88.00, 'SOUMISE'),
(45, 6, '2026-05-28', 'Restaurant', 'Dîner fin de sprint', 71.50, 'SOUMISE');
