-- ============================================================
-- Script de configuration de la base de données
-- Système de Gestion des Demandes d'Accessibilité Universitaire
-- ============================================================

CREATE DATABASE IF NOT EXISTS accessibility_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE accessibility_db;

-- Table des utilisateurs (admins et étudiants)
CREATE TABLE IF NOT EXISTS users (
    user_id   INT PRIMARY KEY AUTO_INCREMENT,
    username  VARCHAR(50)  UNIQUE NOT NULL,
    password  VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email     VARCHAR(100) NOT NULL,
    role      ENUM('ADMIN', 'STUDENT') NOT NULL,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des demandes d'accessibilité
CREATE TABLE IF NOT EXISTS requests (
    request_id   INT PRIMARY KEY AUTO_INCREMENT,
    user_id      INT  NOT NULL,
    request_type ENUM('EXAM_ACCOMMODATION', 'DEVICE_SUPPORT', 'TUTORING', 'OTHER') NOT NULL,
    description  TEXT NOT NULL,
    status       ENUM('PENDING', 'UNDER_REVIEW', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    admin_comment TEXT,
    created_date  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Table des plaintes
CREATE TABLE IF NOT EXISTS complaints (
    complaint_id  INT PRIMARY KEY AUTO_INCREMENT,
    request_id    INT  NOT NULL,
    user_id       INT  NOT NULL,
    description   TEXT NOT NULL,
    status        ENUM('SUBMITTED', 'IN_INVESTIGATION', 'RESOLVED') DEFAULT 'SUBMITTED',
    admin_response TEXT,
    created_date   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_date  TIMESTAMP NULL,
    FOREIGN KEY (request_id) REFERENCES requests(request_id),
    FOREIGN KEY (user_id)    REFERENCES users(user_id)
);

-- ============================================================
-- Données de test (mots de passe hachés avec BCrypt)
-- admin123  -> hash BCrypt
-- student123 -> hash BCrypt
-- ============================================================

-- IMPORTANT : Ces hashes sont générés par BCrypt.
-- Remplacez-les si vous générez vos propres hashes.
INSERT INTO users (username, password, full_name, email, role) VALUES
('admin',
 '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',
 'Administrateur Système',
 'admin@universite.ma',
 'ADMIN'),
('student',
 '$2a$12$sFCekHoH.jMhWjbMjEN5AuLkdExcPGPSRCnIFpJfDopEGDW5eXWsK',
 'Ahmed Benali',
 'ahmed.benali@etudiant.ma',
 'STUDENT'),
('student2',
 '$2a$12$sFCekHoH.jMhWjbMjEN5AuLkdExcPGPSRCnIFpJfDopEGDW5eXWsK',
 'Fatima Zahra Alaoui',
 'fatima.alaoui@etudiant.ma',
 'STUDENT');

-- Quelques demandes de test
INSERT INTO requests (user_id, request_type, description, status, admin_comment) VALUES
(2, 'EXAM_ACCOMMODATION', 'Je souffre de dyslexie et j''ai besoin de temps supplémentaire lors des examens (30 minutes de plus).', 'APPROVED', 'Demande approuvée. Vous bénéficierez de 30 minutes supplémentaires.'),
(2, 'DEVICE_SUPPORT', 'J''ai besoin d''un ordinateur adapté avec logiciel de lecture d''écran pour suivre les cours.', 'PENDING', NULL),
(3, 'TUTORING', 'Je suis en situation de handicap moteur et j''ai besoin d''un tuteur à domicile pour les mathématiques.', 'UNDER_REVIEW', 'Dossier en cours d''examen par le service social.'),
(3, 'EXAM_ACCOMMODATION', 'Besoin d''une salle d''examen au rez-de-chaussée en raison de mon handicap moteur.', 'REJECTED', 'Veuillez contacter directement le service de scolarité pour cette demande.');

-- Quelques plaintes de test
INSERT INTO complaints (request_id, user_id, description, status, admin_response) VALUES
(4, 3, 'Mon dossier a été rejeté sans raison valable. Je demande une révision de ma demande.', 'IN_INVESTIGATION', 'Votre plainte est en cours d''examen par notre équipe.');
