-- Comptes de connexion et rattachement de chaque employé à son RH.

-- RH rattaché : il valide ou refuse les notes de l'employé. Un RH est lui-même
-- rattaché à un autre RH, qui valide ses propres notes.
ALTER TABLE employes ADD COLUMN rh_id INTEGER REFERENCES employes(id);

-- Compte de connexion. Rôles hiérarchiques : ROLE_ADMIN > ROLE_RH > ROLE_EMPLOYEE > ROLE_USER
-- (ROLE_USER : compte de base, sans accès). Un compte USER ou ADMIN peut ne pas être un employé.
CREATE TABLE comptes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    email TEXT NOT NULL UNIQUE,
    mot_de_passe TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('ROLE_USER', 'ROLE_EMPLOYEE', 'ROLE_RH', 'ROLE_ADMIN')),
    employe_id INTEGER UNIQUE REFERENCES employes(id)
);

-- Démonstration : Hugo Marchand (2) et Léa Fontaine (4) sont RH et valident
-- mutuellement leurs notes ; les autres employés sont répartis entre eux.
UPDATE employes SET rh_id = 2 WHERE id IN (1, 3, 4, 5, 7);
UPDATE employes SET rh_id = 4 WHERE id IN (2, 6, 8);

-- Mot de passe de démonstration commun : NotaFrais2026! (BCrypt)
INSERT INTO comptes (email, mot_de_passe, role, employe_id) VALUES
('camille.lemoine@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_EMPLOYEE', 1),
('hugo.marchand@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_RH', 2),
('nathan.girard@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_EMPLOYEE', 3),
('lea.fontaine@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_RH', 4),
('lucas.berger@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_EMPLOYEE', 5),
('manon.roy@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_EMPLOYEE', 6),
('adam.faure@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_EMPLOYEE', 7),
('chloe.perrin@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_EMPLOYEE', 8),
('admin@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_ADMIN', NULL),
('invite@alderan-conseil.fr', '{bcrypt}$2a$10$eq2KN65hELreGogNGLDgtuUjsSE/idyc1geCyMAmjGJA9O3vdDkpC', 'ROLE_USER', NULL);
