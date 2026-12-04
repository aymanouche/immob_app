-- Schéma de référence MySQL 8 — Agence Horizon
-- En développement, Hibernate (ddl-auto: update) crée les tables.
-- Ce script sert à recréer la base à la main. Les comptes de démo
-- sont insérés au premier démarrage par DemoDataLoader (mots de passe hachés).

CREATE DATABASE IF NOT EXISTS agence_horizon CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE agence_horizon;

CREATE TABLE utilisateur (
  id BIGINT NOT NULL AUTO_INCREMENT,
  email VARCHAR(180) NOT NULL,
  mot_de_passe VARCHAR(100) NOT NULL,
  prenom VARCHAR(80) NOT NULL,
  nom VARCHAR(80) NOT NULL,
  telephone VARCHAR(30),
  role VARCHAR(20) NOT NULL,
  actif BOOLEAN NOT NULL,
  token_version INT NOT NULL,
  cree_le DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_utilisateur_email (email)
);

CREATE TABLE client_dossier (
  id BIGINT NOT NULL AUTO_INCREMENT,
  prenom VARCHAR(80) NOT NULL,
  nom VARCHAR(80) NOT NULL,
  email VARCHAR(180) NOT NULL,
  telephone VARCHAR(30),
  type VARCHAR(20) NOT NULL,
  notes VARCHAR(2000),
  compte_id BIGINT,
  agent_id BIGINT,
  cree_le DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_client_email (email),
  UNIQUE KEY uk_client_compte (compte_id),
  CONSTRAINT fk_client_compte FOREIGN KEY (compte_id) REFERENCES utilisateur (id),
  CONSTRAINT fk_client_agent FOREIGN KEY (agent_id) REFERENCES utilisateur (id)
);

CREATE TABLE bien (
  id BIGINT NOT NULL AUTO_INCREMENT,
  reference VARCHAR(30) NOT NULL,
  titre VARCHAR(140) NOT NULL,
  description VARCHAR(4000) NOT NULL,
  type VARCHAR(30) NOT NULL,
  statut VARCHAR(20) NOT NULL,
  adresse VARCHAR(180) NOT NULL,
  code_postal VARCHAR(5) NOT NULL,
  ville VARCHAR(80) NOT NULL,
  surface DECIMAL(8,2) NOT NULL,
  pieces INT NOT NULL,
  chambres INT NOT NULL,
  prix DECIMAL(12,2) NOT NULL,
  dpe VARCHAR(1),
  annee_construction INT,
  agent_id BIGINT NOT NULL,
  cree_le DATETIME(6) NOT NULL,
  modifie_le DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_bien_reference (reference),
  CONSTRAINT fk_bien_agent FOREIGN KEY (agent_id) REFERENCES utilisateur (id)
);

CREATE TABLE visite (
  id BIGINT NOT NULL AUTO_INCREMENT,
  bien_id BIGINT NOT NULL,
  client_id BIGINT NOT NULL,
  agent_id BIGINT NOT NULL,
  date_heure DATETIME(6) NOT NULL,
  statut VARCHAR(20) NOT NULL,
  commentaire VARCHAR(1000),
  compte_rendu VARCHAR(4000),
  motif VARCHAR(500),
  cree_le DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_visite_bien FOREIGN KEY (bien_id) REFERENCES bien (id),
  CONSTRAINT fk_visite_client FOREIGN KEY (client_id) REFERENCES client_dossier (id),
  CONSTRAINT fk_visite_agent FOREIGN KEY (agent_id) REFERENCES utilisateur (id)
);

CREATE TABLE offre (
  id BIGINT NOT NULL AUTO_INCREMENT,
  bien_id BIGINT NOT NULL,
  client_id BIGINT NOT NULL,
  montant DECIMAL(12,2) NOT NULL,
  montant_contre DECIMAL(12,2),
  statut VARCHAR(30) NOT NULL,
  message VARCHAR(2000),
  motif VARCHAR(500),
  date_expiration DATE NOT NULL,
  cree_le DATETIME(6) NOT NULL,
  modifie_le DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_offre_bien FOREIGN KEY (bien_id) REFERENCES bien (id),
  CONSTRAINT fk_offre_client FOREIGN KEY (client_id) REFERENCES client_dossier (id)
);

CREATE TABLE contrat (
  id BIGINT NOT NULL AUTO_INCREMENT,
  reference VARCHAR(30) NOT NULL,
  offre_id BIGINT NOT NULL,
  bien_id BIGINT NOT NULL,
  client_id BIGINT NOT NULL,
  agent_id BIGINT NOT NULL,
  statut VARCHAR(20) NOT NULL,
  prix_final DECIMAL(12,2) NOT NULL,
  conditions VARCHAR(2000),
  date_signature DATE,
  motif VARCHAR(500),
  cree_le DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_contrat_reference (reference),
  UNIQUE KEY uk_contrat_offre (offre_id),
  CONSTRAINT fk_contrat_offre FOREIGN KEY (offre_id) REFERENCES offre (id),
  CONSTRAINT fk_contrat_bien FOREIGN KEY (bien_id) REFERENCES bien (id),
  CONSTRAINT fk_contrat_client FOREIGN KEY (client_id) REFERENCES client_dossier (id),
  CONSTRAINT fk_contrat_agent FOREIGN KEY (agent_id) REFERENCES utilisateur (id)
);

CREATE TABLE notification (
  id BIGINT NOT NULL AUTO_INCREMENT,
  destinataire_id BIGINT NOT NULL,
  type VARCHAR(20) NOT NULL,
  titre VARCHAR(140) NOT NULL,
  message VARCHAR(500) NOT NULL,
  lue BOOLEAN NOT NULL,
  cree_le DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_notif_user FOREIGN KEY (destinataire_id) REFERENCES utilisateur (id)
);

CREATE TABLE journal (
  id BIGINT NOT NULL AUTO_INCREMENT,
  auteur_id BIGINT,
  action VARCHAR(40) NOT NULL,
  cible_type VARCHAR(40) NOT NULL,
  cible_id BIGINT,
  detail VARCHAR(1000) NOT NULL,
  cree_le DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_journal_auteur FOREIGN KEY (auteur_id) REFERENCES utilisateur (id)
);
