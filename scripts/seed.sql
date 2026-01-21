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
(1, 1, '2026-03-02', 'Transport', 'Billet TGV Paris-Lyon client Sogitec', 78.50, 'validée'),
(2, 2, '2026-03-03', 'Restaurant', 'Déjeuner équipe projet Hermes', 62.40, 'soumise'),
(3, 3, '2026-03-04', 'Hébergement', 'Hôtel Lyon 1 nuit mission Sogitec', 95.00, 'validée'),
(4, 4, '2026-03-05', 'Divers', 'Fournitures atelier UX', 23.90, 'validée'),
(5, 5, '2026-03-06', 'Transport', 'Taxi gare - site client', 19.80, 'refusée'),
(6, 1, '2026-03-10', 'Restaurant', 'Dîner mission Lyon', 38.20, 'validée'),
(7, 6, '2026-03-11', 'Transport', 'Parking aéroport 2 jours', 34.00, 'soumise'),
(8, 7, '2026-03-12', 'Restaurant', 'Déjeuner candidat recrutement', 41.60, 'validée'),
(9, 8, '2026-03-13', 'Divers', 'Adaptateur HDMI salle démo', 15.75, 'validée'),
(10, 2, '2026-03-17', 'Hébergement', 'Hôtel Nantes 2 nuits mission Atlanpole', 178.00, 'validée'),
(11, 3, '2026-03-18', 'Transport', 'Billet TGV Paris-Nantes', 64.00, 'validée'),
(12, 4, '2026-03-19', 'Restaurant', 'Déjeuner client Atlanpole', 53.30, 'refusée'),
(13, 5, '2026-03-24', 'Divers', 'Licence outil maquettage 1 mois', 29.99, 'soumise'),
(14, 6, '2026-03-25', 'Restaurant', 'Déjeuner point avancement Hermes', 47.10, 'validée'),
(15, 7, '2026-03-26', 'Transport', 'Indemnités kilométriques réunion Vélizy', 52.40, 'validée'),
(16, 1, '2026-04-01', 'Transport', 'Billet TGV Paris-Bordeaux audit Sequoia', 89.00, 'validée'),
(17, 3, '2026-04-08', 'Restaurant', 'Déjeuner client Nexalis', 45.00, 'soumise'),
(18, 2, '2026-04-02', 'Hébergement', 'Hôtel Bordeaux 1 nuit audit Sequoia', 102.00, 'validée'),
(19, 4, '2026-04-06', 'Restaurant', 'Déjeuner équipe fin de sprint', 58.90, 'soumise'),
(20, 5, '2026-04-07', 'Transport', 'Taxi aéroport Mérignac', 28.50, 'validée'),
(21, 6, '2026-04-09', 'Divers', 'Câbles réseau plateau projet', 18.40, 'refusée'),
(22, 7, '2026-04-10', 'Restaurant', 'Déjeuner comité de pilotage Hermes', 66.20, 'validée'),
(23, 8, '2026-04-14', 'Transport', 'Billet TER Rennes aller-retour', 31.60, 'validée'),
(24, 1, '2026-04-15', 'Divers', 'Impression supports formation', 12.30, 'soumise'),
(25, 2, '2026-04-16', 'Restaurant', 'Dîner mission Bordeaux', 44.70, 'validée'),
(26, 3, '2026-04-17', 'Transport', 'Métro et RER semaine mission', 22.80, 'soumise'),
(27, 4, '2026-04-21', 'Hébergement', 'Hôtel Rennes 1 nuit atelier client', 88.00, 'validée'),
(28, 5, '2026-04-22', 'Restaurant', 'Déjeuner partenaire Ovalys', 49.60, 'refusée'),
(29, 6, '2026-04-23', 'Divers', 'Clé USB chiffrée livraison client', 35.90, 'soumise'),
(30, 7, '2026-04-24', 'Transport', 'Location voiture 1 jour visite site', 76.40, 'validée'),
(31, 8, '2026-04-28', 'Restaurant', 'Déjeuner revue de contrat', 39.80, 'validée'),
(32, 1, '2026-05-05', 'Restaurant', 'Déjeuner kick-off projet Calliope', 57.20, 'soumise'),
(33, 2, '2026-05-06', 'Transport', 'Billet TGV Paris-Marseille', 112.00, 'validée'),
(34, 3, '2026-05-07', 'Hébergement', 'Hôtel Marseille 2 nuits kick-off', 196.00, 'soumise'),
(35, 4, '2026-05-11', 'Divers', 'Documentation technique imprimée', 26.50, 'validée'),
(36, 5, '2026-05-12', 'Restaurant', 'Déjeuner client Calliope', 48.90, 'soumise'),
(37, 6, '2026-05-13', 'Transport', 'Taxi Vieux-Port - technopôle', 24.30, 'refusée'),
(38, 7, '2026-05-14', 'Restaurant', 'Dîner équipe déplacement Marseille', 72.60, 'validée'),
(39, 8, '2026-05-18', 'Transport', 'Indemnités kilométriques client Evry', 43.70, 'soumise'),
(40, 1, '2026-05-19', 'Divers', 'Batterie externe matériel démo', 31.20, 'soumise'),
(41, 2, '2026-05-20', 'Restaurant', 'Déjeuner bilan mission Sequoia', 54.80, 'validée'),
(42, 3, '2026-05-21', 'Transport', 'Billet TGV retour Marseille', 108.00, 'soumise'),
(43, 4, '2026-05-26', 'Hébergement', 'Hôtel Lille 1 nuit salon Big Data', 115.00, 'soumise'),
(44, 5, '2026-05-27', 'Restaurant', 'Déjeuner salon Big Data Lille', 36.40, 'refusée'),
(45, 6, '2026-05-28', 'Divers', 'Goodies stand salon', 64.00, 'soumise');
