CREATE DATABASE IF NOT EXISTS tp_graphe CHARACTER SET utf8mb4;
USE tp_graphe;
CREATE TABLE IF NOT EXISTS graphes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL,
    nb_noeuds INT NOT NULL,
    matrice TEXT NOT NULL,
    cree_le TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Mise à jour des installations XAMPP existantes, en conservant les anciens graphes.
ALTER TABLE graphes
    ADD COLUMN IF NOT EXISTS poids MEDIUMTEXT NULL,
    ADD COLUMN IF NOT EXISTS verrou_boucles BOOLEAN DEFAULT FALSE;
