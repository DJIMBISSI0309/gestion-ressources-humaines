-- ─────────────────────────────────────────────────────────────────────────────
-- V1__init_schema.sql — Création initiale du schéma de base de données.
--
-- POURQUOI Flyway pour les migrations ?
-- Les scripts Flyway sont versionnés dans Git avec le code source.
-- Au démarrage du backend, Flyway compare les scripts déjà exécutés
-- (table flyway_schema_history) aux scripts présents dans classpath:db/migration.
-- Il exécute automatiquement les nouveaux scripts dans l'ordre (V1, V2, …).
-- Cela garantit que le schéma PostgreSQL est toujours synchronisé avec
-- les entités JPA, sans intervention manuelle sur la base de données.
-- ─────────────────────────────────────────────────────────────────────────────


CREATE TABLE IF NOT EXISTS users (
  id          VARCHAR(36)   NOT NULL  DEFAULT (UUID()),
  nom         VARCHAR(100)  NOT NULL,
  prenom      VARCHAR(100)  NOT NULL,
  email       VARCHAR(150)  NOT NULL,
  password    VARCHAR(255)  NOT NULL,
  role        VARCHAR(20)   NOT NULL,
  is_active   TINYINT(1)    NOT NULL  DEFAULT 1,
  connecte    TINYINT(1)    NOT NULL  DEFAULT 0,
  dtype       VARCHAR(30)   NOT NULL,
  created_at  DATETIME(6)   DEFAULT  NULL,
  updated_at  DATETIME(6)   DEFAULT  NULL,
  created_by  VARCHAR(150)  DEFAULT  NULL,
  updated_by  VARCHAR(150)  DEFAULT  NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- ── Employés ─────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS employes (
  user_id       VARCHAR(36)   NOT NULL,
  matricule     VARCHAR(20)   NOT NULL,
  cin           VARCHAR(20)   DEFAULT NULL,
  date_naissance DATE         DEFAULT NULL,
  adresse       VARCHAR(255)  DEFAULT NULL,
  telephone     VARCHAR(20)   DEFAULT NULL,
  post          VARCHAR(100)  DEFAULT NULL,
  photo_url     VARCHAR(500)  DEFAULT NULL,
  created_at    DATETIME(6)   DEFAULT NULL,
  updated_at    DATETIME(6)   DEFAULT NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_employes_matricule (matricule),
  UNIQUE KEY uk_employes_cin (cin),
  CONSTRAINT fk_employes_users FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE IF NOT EXISTS responsables_rh (
  user_id    VARCHAR(36) NOT NULL,
  created_at DATETIME(6) DEFAULT NULL,
  updated_at DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_rh_users FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS administrateurs (
  user_id    VARCHAR(36) NOT NULL,
  created_at DATETIME(6) DEFAULT NULL,
  updated_at DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_admin_users FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS audit_logs (
  id           VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  performed_by VARCHAR(150) NOT NULL,
  action       VARCHAR(30)  NOT NULL,
  entity_type  VARCHAR(50)  DEFAULT NULL,
  entity_id    VARCHAR(100) DEFAULT NULL,
  details      VARCHAR(500) DEFAULT NULL,
  ip_address   VARCHAR(50)  DEFAULT NULL,
  timestamp    DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_audit_performed_by (performed_by),
  KEY idx_audit_entity_id (entity_id),
  KEY idx_audit_action (action),
  KEY idx_audit_timestamp (timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;



-- ── Jours fériés ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS jours_feries (
  id              VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  libelle         VARCHAR(200) NOT NULL,
  date_ferie      DATE         NOT NULL,
  jour            VARCHAR(20)  DEFAULT NULL,
  nombre_de_jours INT          NOT NULL DEFAULT 1,
  annee           VARCHAR(4)   NOT NULL,
  est_recurrent   TINYINT(1)   NOT NULL DEFAULT 0,
  created_at      DATETIME(6)  DEFAULT NULL,
  updated_at      DATETIME(6)  DEFAULT NULL,
  created_by      VARCHAR(150) DEFAULT NULL,
  updated_by      VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_jf_date (date_ferie),
  KEY idx_jf_annee (annee)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;



-- ── Postes actuels ────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS postes_actuels (
  id           VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  titre        VARCHAR(150) NOT NULL,
  departement  VARCHAR(100) DEFAULT NULL,
  date_debut   DATE         DEFAULT NULL,
  niveau       VARCHAR(50)  DEFAULT NULL,
  created_at   DATETIME(6)  DEFAULT NULL,
  updated_at   DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS chemins_progression (
  id             VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  poste_souhaite VARCHAR(150) NOT NULL,
  delai_estime   INT          DEFAULT NULL,
  created_at     DATETIME(6)  DEFAULT NULL,
  updated_at     DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── Plans de carrière ─────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS plans_carriere (
  id                    VARCHAR(36) NOT NULL DEFAULT (UUID()),
  chemin_progression_id VARCHAR(36) DEFAULT NULL,
  created_at            DATETIME(6) DEFAULT NULL,
  updated_at            DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_plan_chemin (chemin_progression_id),
  CONSTRAINT fk_plan_chemin FOREIGN KEY (chemin_progression_id)
    REFERENCES chemins_progression (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── Carrières ─────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS carrieres (
  id               VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  employe_id       VARCHAR(36)  NOT NULL,
  poste_actuel_id  VARCHAR(36)  DEFAULT NULL,
  plan_carriere_id VARCHAR(36)  DEFAULT NULL,
  created_at       DATETIME(6)  DEFAULT NULL,
  updated_at       DATETIME(6)  DEFAULT NULL,
  created_by       VARCHAR(150) DEFAULT NULL,
  updated_by       VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_carriere_employe (employe_id),
  CONSTRAINT fk_carriere_employe FOREIGN KEY (employe_id)
    REFERENCES employes (user_id) ON DELETE CASCADE,
  CONSTRAINT fk_carriere_poste FOREIGN KEY (poste_actuel_id)
    REFERENCES postes_actuels (id) ON DELETE SET NULL,
  CONSTRAINT fk_carriere_plan FOREIGN KEY (plan_carriere_id)
    REFERENCES plans_carriere (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS objectifs (
  id               VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  description      VARCHAR(500) NOT NULL,
  echeance         DATE         DEFAULT NULL,
  statut           VARCHAR(20)  NOT NULL DEFAULT 'EN_COURS',
  plan_carriere_id VARCHAR(36)  NOT NULL,
  created_at       DATETIME(6)  DEFAULT NULL,
  updated_at       DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_objectif_plan FOREIGN KEY (plan_carriere_id)
    REFERENCES plans_carriere (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── Compétences ───────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS competences (
  id               VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  nom              VARCHAR(150) NOT NULL,
  niveau           VARCHAR(50)  DEFAULT NULL,
  date_acquisition DATE         DEFAULT NULL,
  carriere_id      VARCHAR(36)  NOT NULL,
  created_at       DATETIME(6)  DEFAULT NULL,
  updated_at       DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_comp_carriere FOREIGN KEY (carriere_id)
    REFERENCES carrieres (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;



CREATE TABLE IF NOT EXISTS competences_requises (
  chemin_id  VARCHAR(36)  NOT NULL,
  competence VARCHAR(150) DEFAULT NULL,
  CONSTRAINT fk_cr_chemin FOREIGN KEY (chemin_id)
    REFERENCES chemins_progression (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ── Besoins de formation ──────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS besoins_formation (
  id          VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  type        VARCHAR(100) NOT NULL,
  description VARCHAR(500) DEFAULT NULL,
  priorite    VARCHAR(50)  DEFAULT NULL,
  echeance    DATE         DEFAULT NULL,
  statut      VARCHAR(20)  NOT NULL DEFAULT 'EN_ATTENTE',
  carriere_id VARCHAR(36)  NOT NULL,
  created_at  DATETIME(6)  DEFAULT NULL,
  updated_at  DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_bf_carriere FOREIGN KEY (carriere_id)
    REFERENCES carrieres (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── Mobilités ─────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS mobilites (
  id            VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  type          VARCHAR(80)  NOT NULL,
  ancien_poste  VARCHAR(150) DEFAULT NULL,
  nouveau_poste VARCHAR(150) NOT NULL,
  date_mobilite DATE         DEFAULT NULL,
  raison        VARCHAR(500) DEFAULT NULL,
  carriere_id   VARCHAR(36)  NOT NULL,
  created_at    DATETIME(6)  DEFAULT NULL,
  updated_at    DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_mob_carriere FOREIGN KEY (carriere_id)
    REFERENCES carrieres (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── Candidats ─────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS candidats (
  id                    VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  matricule             VARCHAR(20)  NOT NULL,
  nom                   VARCHAR(100) NOT NULL,
  prenom                VARCHAR(100) NOT NULL,
  email                 VARCHAR(150) NOT NULL,
  cin                   VARCHAR(20)  DEFAULT NULL,
  date_naissance        DATE         DEFAULT NULL,
  adresse               VARCHAR(255) DEFAULT NULL,
  telephone             VARCHAR(20)  DEFAULT NULL,
  post                  VARCHAR(150) NOT NULL,
  niveau_etude          VARCHAR(100) DEFAULT NULL,
  experience            VARCHAR(500) DEFAULT NULL,
  cv_url                VARCHAR(500) DEFAULT NULL,
  lettre_motivation_url VARCHAR(500) DEFAULT NULL,
  diplome_url           VARCHAR(500) DEFAULT NULL,
  annee_obtention       VARCHAR(10)  DEFAULT NULL,
  statut                VARCHAR(20)  NOT NULL DEFAULT 'SOUMISE',
  created_at            DATETIME(6)  DEFAULT NULL,
  updated_at            DATETIME(6)  DEFAULT NULL,
  created_by            VARCHAR(150) DEFAULT NULL,
  updated_by            VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_candidat_email (email),
  UNIQUE KEY uk_candidat_matricule (matricule),
  KEY idx_candidat_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE IF NOT EXISTS demandes_competence (
  id                     VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  employe_id             VARCHAR(36)  NOT NULL,
  nom                    VARCHAR(150) NOT NULL,
  niveau                 VARCHAR(50)  DEFAULT NULL,
  date_acquisition       DATE         DEFAULT NULL,
  justification          VARCHAR(500) DEFAULT NULL,
  statut                 VARCHAR(20)  NOT NULL DEFAULT 'EN_ATTENTE',
  commentaire_rh         VARCHAR(500) DEFAULT NULL,
  traite_par             VARCHAR(150) DEFAULT NULL,
  date_traitement        DATETIME(6)  DEFAULT NULL,
  competence_carriere_id VARCHAR(36)  DEFAULT NULL,
  created_at             DATETIME(6)  DEFAULT NULL,
  updated_at             DATETIME(6)  DEFAULT NULL,
  created_by             VARCHAR(150) DEFAULT NULL,
  updated_by             VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_dcomp_employe (employe_id),
  KEY idx_dcomp_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS demandes_conge (
  id                VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  employe_id        VARCHAR(36)  NOT NULL,
  responsable_rh_id VARCHAR(36)  DEFAULT NULL,
  date_debut        DATE         NOT NULL,
  date_fin          DATE         NOT NULL,
  nombre_jrs        INT          NOT NULL,
  type_conge        VARCHAR(30)  NOT NULL,
  etat_conge        VARCHAR(20)  NOT NULL DEFAULT 'EN_ATTENTE',
  motif             VARCHAR(500) DEFAULT NULL,
  commentaire_rh    VARCHAR(500) DEFAULT NULL,
  date_traitement   DATETIME(6)  DEFAULT NULL,
  created_at        DATETIME(6)  DEFAULT NULL,
  updated_at        DATETIME(6)  DEFAULT NULL,
  created_by        VARCHAR(150) DEFAULT NULL,
  updated_by        VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_dc_employe (employe_id),
  KEY idx_dc_etat (etat_conge),
  KEY idx_dc_dates (date_debut, date_fin),
  CONSTRAINT fk_dc_employe FOREIGN KEY (employe_id)
    REFERENCES employes (user_id) ON DELETE CASCADE,
  CONSTRAINT fk_dc_rh FOREIGN KEY (responsable_rh_id)
    REFERENCES responsables_rh (user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── Congés ────────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS conges (
  id               VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  employe_id       VARCHAR(36)  NOT NULL,
  demande_conge_id VARCHAR(36)  DEFAULT NULL,
  date_debut       DATE         NOT NULL,
  date_fin         DATE         NOT NULL,
  nombre_jrs       INT          NOT NULL,
  type_conge       VARCHAR(30)  NOT NULL,
  etat_conge       VARCHAR(20)  NOT NULL DEFAULT 'APPROUVE',
  is_active        TINYINT(1)   NOT NULL DEFAULT 1,
  motif            VARCHAR(500) DEFAULT NULL,
  created_at       DATETIME(6)  DEFAULT NULL,
  updated_at       DATETIME(6)  DEFAULT NULL,
  created_by       VARCHAR(150) DEFAULT NULL,
  updated_by       VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_conge_demande (demande_conge_id),
  KEY idx_cg_employe (employe_id),
  CONSTRAINT fk_cg_employe FOREIGN KEY (employe_id)
    REFERENCES employes (user_id) ON DELETE CASCADE,
  CONSTRAINT fk_cg_demande FOREIGN KEY (demande_conge_id)
    REFERENCES demandes_conge (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── Fiches d'entretien ────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS fiches_entretien (
  id                       VARCHAR(36)   NOT NULL DEFAULT (UUID()),
  recruteur                VARCHAR(150)  NOT NULL,
  technique_evaluation     INT           DEFAULT NULL,
  communication_evaluation INT           DEFAULT NULL,
  motivation_evaluation    INT           DEFAULT NULL,
  preparation_evaluation   INT           DEFAULT NULL,
  commentaire_recruteur    VARCHAR(1000) DEFAULT NULL,
  note                     DECIMAL(3,1)  DEFAULT NULL,
  decision                 VARCHAR(20)   NOT NULL,
  created_at               DATETIME(6)   DEFAULT NULL,
  updated_at               DATETIME(6)   DEFAULT NULL,
  created_by               VARCHAR(150)  DEFAULT NULL,
  updated_by               VARCHAR(150)  DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── Rendez-vous d'entretien ───────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS rendezvous (
  id                 VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  candidat_id        VARCHAR(36)  NOT NULL,
  date_entretien     DATE         NOT NULL,
  heure_entretien    TIME         NOT NULL,
  type_entretien     VARCHAR(30)  NOT NULL,
  statut             VARCHAR(20)  NOT NULL DEFAULT 'PLANIFIE',
  notes              VARCHAR(500) DEFAULT NULL,
  is_active          TINYINT(1)   NOT NULL DEFAULT 1,
  lieu               VARCHAR(300) DEFAULT NULL,
  duree_minutes      INT          DEFAULT NULL,
  fiche_entretien_id VARCHAR(36)  DEFAULT NULL,
  created_at         DATETIME(6)  DEFAULT NULL,
  updated_at         DATETIME(6)  DEFAULT NULL,
  created_by         VARCHAR(150) DEFAULT NULL,
  updated_by         VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_rdv_fiche (fiche_entretien_id),
  KEY idx_rdv_candidat (candidat_id),
  KEY idx_rdv_date (date_entretien),
  CONSTRAINT fk_rdv_candidat FOREIGN KEY (candidat_id)
    REFERENCES candidats (id) ON DELETE CASCADE,
  CONSTRAINT fk_rdv_fiche FOREIGN KEY (fiche_entretien_id)
    REFERENCES fiches_entretien (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS demandes_formation (
  id                           VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  employe_id                   VARCHAR(36)  NOT NULL,
  type                         VARCHAR(100) NOT NULL,
  description                  VARCHAR(500) DEFAULT NULL,
  priorite                     VARCHAR(50)  DEFAULT NULL,
  echeance                     DATE         DEFAULT NULL,
  justification                VARCHAR(500) DEFAULT NULL,
  statut                       VARCHAR(20)  NOT NULL DEFAULT 'EN_ATTENTE',
  commentaire_rh               VARCHAR(500) DEFAULT NULL,
  traite_par                   VARCHAR(150) DEFAULT NULL,
  date_traitement              DATETIME(6)  DEFAULT NULL,
  besoin_formation_carriere_id VARCHAR(36)  DEFAULT NULL,
  created_at                   DATETIME(6)  DEFAULT NULL,
  updated_at                   DATETIME(6)  DEFAULT NULL,
  created_by                   VARCHAR(150) DEFAULT NULL,
  updated_by                   VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_dform_employe (employe_id),
  KEY idx_dform_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE IF NOT EXISTS demandes_mobilite (
  id                   VARCHAR(36)  NOT NULL DEFAULT (UUID()),
  employe_id           VARCHAR(36)  NOT NULL,
  type                 VARCHAR(80)  NOT NULL,
  ancien_poste         VARCHAR(150) DEFAULT NULL,
  nouveau_poste        VARCHAR(150) NOT NULL,
  date_souhaitee       DATE         DEFAULT NULL,
  raison               VARCHAR(500) DEFAULT NULL,
  statut               VARCHAR(20)  NOT NULL DEFAULT 'EN_ATTENTE',
  commentaire_rh       VARCHAR(500) DEFAULT NULL,
  traite_par           VARCHAR(150) DEFAULT NULL,
  date_traitement      DATETIME(6)  DEFAULT NULL,
  mobilite_carriere_id VARCHAR(36)  DEFAULT NULL,
  created_at           DATETIME(6)  DEFAULT NULL,
  updated_at           DATETIME(6)  DEFAULT NULL,
  created_by           VARCHAR(150) DEFAULT NULL,
  updated_by           VARCHAR(150) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_dmob_employe (employe_id),
  KEY idx_dmob_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Revinfo Envers
CREATE TABLE IF NOT EXISTS revinfo (
  rev      INT  NOT NULL AUTO_INCREMENT,
  revtstmp BIGINT DEFAULT NULL,
  PRIMARY KEY (rev)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


