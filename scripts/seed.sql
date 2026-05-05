-- Jeu de données NotaFrais (environnement de démonstration interne)

CREATE TABLE employes (
    id INTEGER PRIMARY KEY,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    email TEXT NOT NULL,
    telephone TEXT NOT NULL,
    iban TEXT NOT NULL
);

CREATE TABLE notes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    employe_id INTEGER NOT NULL REFERENCES employes(id),
    date_note TEXT NOT NULL,
    categorie TEXT NOT NULL,
    libelle TEXT NOT NULL,
    montant_ht REAL NOT NULL,
    statut TEXT NOT NULL
);

INSERT INTO employes (id, nom, prenom, email, telephone, iban) VALUES
(1, 'Garnier', 'Sophie', 'sophie.garnier@alderan-conseil.fr', '06 12 45 78 32', 'FR7630006000011247863250095'),
(2, 'Benali', 'Karim', 'karim.benali@alderan-conseil.fr', '07 68 21 43 90', 'FR1430004000031598427600144'),
(3, 'Moreau', 'Julien', 'julien.moreau@alderan-conseil.fr', '06 74 25 89 16', 'FR3310096000502211870365287'),
(4, 'Dubois', 'Claire', 'claire.dubois@alderan-conseil.fr', '07 81 36 52 47', 'FR8912739000308854126930472'),
(5, 'Lefèvre', 'Thomas', 'thomas.lefevre@alderan-conseil.fr', '06 45 92 17 38', 'FR0530003000709642158730521'),
(6, 'Rousseau', 'Amélie', 'amelie.rousseau@alderan-conseil.fr', '06 98 47 12 65', 'FR4710278060413306954120744'),
(7, 'Petit', 'Nicolas', 'nicolas.petit@alderan-conseil.fr', '07 12 84 96 30', 'FR6217806004521140090857319'),
(8, 'Martin', 'Élodie', 'elodie.martin@alderan-conseil.fr', '06 57 30 24 81', 'FR2810107001011952374680296');

INSERT INTO notes (id, employe_id, date_note, categorie, libelle, montant_ht, statut) VALUES
(1, 1, '2026-03-02', 'Transport', 'Billet TGV Paris-Lyon client Sogitec', 78.50, 'VALIDEE'),
(2, 2, '2026-03-03', 'Restaurant', 'Déjeuner équipe projet Hermes', 62.40, 'SOUMISE'),
(3, 3, '2026-03-04', 'Hébergement', 'Hôtel Lyon 1 nuit mission Sogitec', 95.00, 'VALIDEE'),
(4, 4, '2026-03-05', 'Divers', 'Fournitures atelier UX', 23.90, 'VALIDEE'),
(5, 5, '2026-03-06', 'Transport', 'Taxi gare - site client', 19.80, 'REFUSEE'),
(6, 1, '2026-03-10', 'Restaurant', 'Dîner mission Lyon', 38.20, 'VALIDEE'),
(7, 6, '2026-03-11', 'Transport', 'Parking aéroport 2 jours', 34.00, 'SOUMISE'),
(8, 7, '2026-03-12', 'Restaurant', 'Déjeuner candidat recrutement', 41.60, 'VALIDEE'),
(9, 8, '2026-03-13', 'Divers', 'Adaptateur HDMI salle démo', 15.75, 'VALIDEE'),
(10, 2, '2026-03-17', 'Hébergement', 'Hôtel Nantes 2 nuits mission Atlanpole', 178.00, 'VALIDEE'),
(11, 3, '2026-03-18', 'Transport', 'Billet TGV Paris-Nantes', 64.00, 'VALIDEE'),
(12, 4, '2026-03-19', 'Restaurant', 'Déjeuner client Atlanpole', 53.30, 'REFUSEE'),
(13, 5, '2026-03-24', 'Divers', 'Licence outil maquettage 1 mois', 29.99, 'SOUMISE'),
(14, 6, '2026-03-25', 'Restaurant', 'Déjeuner point avancement Hermes', 47.10, 'VALIDEE'),
(15, 7, '2026-03-26', 'Transport', 'Indemnités kilométriques réunion Vélizy', 52.40, 'VALIDEE'),
(16, 1, '2026-04-01', 'Transport', 'Billet TGV Paris-Bordeaux audit Sequoia', 89.00, 'VALIDEE'),
(17, 3, '2026-04-08', 'Restaurant', 'Déjeuner client Nexalis', 45.00, 'SOUMISE'),
(18, 2, '2026-04-02', 'Hébergement', 'Hôtel Bordeaux 1 nuit audit Sequoia', 102.00, 'VALIDEE'),
(19, 4, '2026-04-06', 'Restaurant', 'Déjeuner équipe fin de sprint', 58.90, 'SOUMISE'),
(20, 5, '2026-04-07', 'Transport', 'Taxi aéroport Mérignac', 28.50, 'VALIDEE'),
(21, 6, '2026-04-09', 'Divers', 'Câbles réseau plateau projet', 18.40, 'REFUSEE'),
(22, 7, '2026-04-10', 'Restaurant', 'Déjeuner comité de pilotage Hermes', 66.20, 'VALIDEE'),
(23, 8, '2026-04-14', 'Transport', 'Billet TER Rennes aller-retour', 31.60, 'VALIDEE'),
(24, 1, '2026-04-15', 'Divers', 'Impression supports formation', 12.30, 'SOUMISE'),
(25, 2, '2026-04-16', 'Restaurant', 'Dîner mission Bordeaux', 44.70, 'VALIDEE'),
(26, 3, '2026-04-17', 'Transport', 'Métro et RER semaine mission', 22.80, 'SOUMISE'),
(27, 4, '2026-04-21', 'Hébergement', 'Hôtel Rennes 1 nuit atelier client', 88.00, 'VALIDEE'),
(28, 5, '2026-04-22', 'Restaurant', 'Déjeuner partenaire Ovalys', 49.60, 'REFUSEE'),
(29, 6, '2026-04-23', 'Divers', 'Clé USB chiffrée livraison client', 35.90, 'SOUMISE'),
(30, 7, '2026-04-24', 'Transport', 'Location voiture 1 jour visite site', 76.40, 'VALIDEE'),
(31, 8, '2026-04-28', 'Restaurant', 'Déjeuner revue de contrat', 39.80, 'VALIDEE'),
(32, 1, '2026-05-05', 'Restaurant', 'Déjeuner kick-off projet Calliope', 57.20, 'SOUMISE'),
(33, 2, '2026-05-06', 'Transport', 'Billet TGV Paris-Marseille', 112.00, 'VALIDEE'),
(34, 3, '2026-05-07', 'Hébergement', 'Hôtel Marseille 2 nuits kick-off', 196.00, 'SOUMISE'),
(35, 4, '2026-05-11', 'Divers', 'Documentation technique imprimée', 26.50, 'VALIDEE'),
(36, 5, '2026-05-12', 'Restaurant', 'Déjeuner client Calliope', 48.90, 'SOUMISE'),
(37, 6, '2026-05-13', 'Transport', 'Taxi Vieux-Port - technopôle', 24.30, 'REFUSEE'),
(38, 7, '2026-05-14', 'Restaurant', 'Dîner équipe déplacement Marseille', 72.60, 'VALIDEE'),
(39, 8, '2026-05-18', 'Transport', 'Indemnités kilométriques client Evry', 43.70, 'SOUMISE'),
(40, 1, '2026-05-19', 'Divers', 'Batterie externe matériel démo', 31.20, 'SOUMISE'),
(41, 2, '2026-05-20', 'Restaurant', 'Déjeuner bilan mission Sequoia', 54.80, 'VALIDEE'),
(42, 3, '2026-05-21', 'Transport', 'Billet TGV retour Marseille', 108.00, 'SOUMISE'),
(43, 4, '2026-05-26', 'Hébergement', 'Hôtel Lille 1 nuit salon Big Data', 115.00, 'SOUMISE'),
(44, 5, '2026-05-27', 'Restaurant', 'Déjeuner salon Big Data Lille', 36.40, 'REFUSEE'),
(45, 6, '2026-05-28', 'Divers', 'Goodies stand salon', 64.00, 'SOUMISE');
