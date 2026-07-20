-- ─────────────────────────────────────────────────────────────────────────────
-- V2__seed_data.sql — Données initiales de démonstration.
--
-- POURQUOI des données de seed dans Flyway ?
-- Les données de démonstration sont versionnées avec le code pour que
-- l'environnement de développement soit immédiatement utilisable après
-- `docker compose up`. En production, ce script peut être conditionnel
-- ou remplacé par un profil Spring séparé.
-- ─────────────────────────────────────────────────────────────────────────────

-- ── Administrateur ───────────────────────────────────────────────────
INSERT INTO users
  (id, nom, prenom, email, password, role, is_active, connecte,
   dtype, created_at, updated_at, created_by)
VALUES (
  'aaaaaaaa-0000-0000-0000-000000000001',
  'Admin', 'Super',
  'admin@ecorh.cm',
  '$2b$12$1D5.9//5ZZnAYuEtR03rO.Oi0Rs7xyqS4xYkac5kny755uGGwP4Ge',
  'ADMINISTRATEUR', 1, 0, 'ADMINISTRATEUR',
  NOW(), NOW(), 'system'
);

INSERT INTO administrateurs (user_id, created_at, updated_at)
VALUES ('aaaaaaaa-0000-0000-0000-000000000001', NOW(), NOW());

-- ── Responsable RH ───────────────────────────────────────────────────
INSERT INTO users
  (id, nom, prenom, email, password, role, is_active, connecte,
   dtype, created_at, updated_at, created_by)
VALUES (
  'rrrrrrrr-0000-0000-0000-000000000001',
  'Nguessi', 'Marie',
  'rh@ecorh.cm',
  '$2b$12$ROFfPDpFgdD4HKZGNzRjDujKbvmbtCXqME2kNInnjkWwLKPaI4jtO',
  'RESPONSABLE_RH', 1, 0, 'RESPONSABLE_RH',
  NOW(), NOW(), 'system'
);


INSERT INTO responsables_rh (user_id, created_at, updated_at)
VALUES ('rrrrrrrr-0000-0000-0000-000000000001', NOW(), NOW());

-- ── Employés de démonstration ────────────────────────────────────────
INSERT INTO users
  (id, nom, prenom, email, password, role, is_active, connecte,
   dtype, created_at, updated_at, created_by)
VALUES
  ('eeeeeeee-0000-0000-0000-000000000001',
   'Dupont', 'Jean',
   'jean.dupont@ecorh.cm',
   '$2b$12$v560DOP48pSm32oqm55rXO40kqPHbqJHMIcuFZfgJ08uLV2yeOoMq',
   'EMPLOYE', 1, 0, 'EMPLOYE', NOW(), NOW(), 'system'),

  ('eeeeeeee-0000-0000-0000-000000000002',
   'Kamdem', 'Alice',
   'alice.kamdem@ecorh.cm',
   '$2b$12$v560DOP48pSm32oqm55rXO40kqPHbqJHMIcuFZfgJ08uLV2yeOoMq',
   'EMPLOYE', 1, 0, 'EMPLOYE', NOW(), NOW(), 'system'),

  ('eeeeeeee-0000-0000-0000-000000000003',
   'Bello', 'Ibrahim',
   'ibrahim.bello@ecorh.cm',
   '$2b$12$v560DOP48pSm32oqm55rXO40kqPHbqJHMIcuFZfgJ08uLV2yeOoMq',
   'EMPLOYE', 1, 0, 'EMPLOYE', NOW(), NOW(), 'system'),

  ('eeeeeeee-0000-0000-0000-000000000004',
   'Mbarga', 'Sophie',
   'sophie.mbarga@ecorh.cm',
   '$2b$12$v560DOP48pSm32oqm55rXO40kqPHbqJHMIcuFZfgJ08uLV2yeOoMq',
   'EMPLOYE', 1, 0, 'EMPLOYE', NOW(), NOW(), 'system'),

  ('eeeeeeee-0000-0000-0000-000000000005',
   'Toure', 'Moussa',
   'moussa.toure@ecorh.cm',
   '$2b$12$v560DOP48pSm32oqm55rXO40kqPHbqJHMIcuFZfgJ08uLV2yeOoMq',
   'EMPLOYE', 0, 0, 'EMPLOYE', NOW(), NOW(), 'system');  -- inactif

INSERT INTO employes
  (user_id, matricule, cin, date_naissance, adresse, telephone, post, created_at, updated_at)
VALUES
  ('eeeeeeee-0000-0000-0000-000000000001',
   'EMP001', 'CM1001', '1990-05-15', 'Douala, Akwa',
   '+237690000001', 'Développeur Senior', NOW(), NOW()),

  ('eeeeeeee-0000-0000-0000-000000000002',
   'EMP002', 'CM1002', '1993-08-22', 'Yaoundé, Bastos',
   '+237690000002', 'Responsable Comptabilité', NOW(), NOW()),

  ('eeeeeeee-0000-0000-0000-000000000003',
   'EMP003', 'CM1003', '1988-03-10', 'Douala, Bonanjo',
   '+237690000003', 'Ingénieur Réseau', NOW(), NOW()),

  ('eeeeeeee-0000-0000-0000-000000000004',
   'EMP004', 'CM1004', '1995-11-30', 'Bafoussam',
   '+237690000004', 'Chef de Projet', NOW(), NOW()),

  ('eeeeeeee-0000-0000-0000-000000000005',
   'EMP005', 'CM1005', '1985-07-18', 'Garoua',
   '+237690000005', 'Technicien Support', NOW(), NOW());

-- ── Jours fériés Cameroun 2025 ────────────────────────────────────────
INSERT INTO jours_feries
  (id, libelle, date_ferie, jour, nombre_de_jours, annee, est_recurrent, created_at, created_by)
VALUES
  (UUID(),'Jour de l''An',        '2025-01-01','Mercredi',1,'2025',1,NOW(),'system'),
  (UUID(),'Fête de la Jeunesse',  '2025-02-11','Mardi',   1,'2025',1,NOW(),'system'),
  (UUID(),'Vendredi Saint',       '2025-04-18','Vendredi',1,'2025',0,NOW(),'system'),
  (UUID(),'Lundi de Pâques',      '2025-04-21','Lundi',   1,'2025',0,NOW(),'system'),
  (UUID(),'Fête du Travail',      '2025-05-01','Jeudi',   1,'2025',1,NOW(),'system'),
  (UUID(),'Ascension',            '2025-05-29','Jeudi',   1,'2025',0,NOW(),'system'),
  (UUID(),'Fête Nationale',       '2025-05-20','Mardi',   1,'2025',1,NOW(),'system'),
  (UUID(),'Lundi de Pentecôte',   '2025-06-09','Lundi',   1,'2025',0,NOW(),'system'),
  (UUID(),'Assomption',           '2025-08-15','Vendredi',1,'2025',1,NOW(),'system'),
  (UUID(),'Toussaint',            '2025-11-01','Samedi',  1,'2025',1,NOW(),'system'),
  (UUID(),'Noël',                 '2025-12-25','Jeudi',   1,'2025',1,NOW(),'system');

-- ── Jours fériés Cameroun 2026 ────────────────────────────────────────
INSERT INTO jours_feries
  (id, libelle, date_ferie, jour, nombre_de_jours, annee, est_recurrent, created_at, created_by)
VALUES
  (UUID(),'Jour de l''An',        '2026-01-01','Jeudi',   1,'2026',1,NOW(),'system'),
  (UUID(),'Fête de la Jeunesse',  '2026-02-11','Mercredi',1,'2026',1,NOW(),'system'),
  (UUID(),'Vendredi Saint',       '2026-04-03','Vendredi',1,'2026',0,NOW(),'system'),
  (UUID(),'Lundi de Pâques',      '2026-04-06','Lundi',   1,'2026',0,NOW(),'system'),
  (UUID(),'Fête du Travail',      '2026-05-01','Vendredi',1,'2026',1,NOW(),'system'),
  (UUID(),'Ascension',            '2026-05-14','Jeudi',   1,'2026',0,NOW(),'system'),
  (UUID(),'Fête Nationale',       '2026-05-20','Mercredi',1,'2026',1,NOW(),'system'),
  (UUID(),'Lundi de Pentecôte',   '2026-05-25','Lundi',   1,'2026',0,NOW(),'system'),
  (UUID(),'Assomption',           '2026-08-15','Samedi',  1,'2026',1,NOW(),'system'),
  (UUID(),'Toussaint',            '2026-11-01','Dimanche',1,'2026',1,NOW(),'system'),
  (UUID(),'Noël',                 '2026-12-25','Vendredi',1,'2026',1,NOW(),'system');

-- ── Demandes de congé exemples ─────────────────────────────────────────
INSERT INTO demandes_conge
  (id, employe_id, date_debut, date_fin, nombre_jrs,
   type_conge, etat_conge, motif, created_at, created_by)
VALUES
  (UUID(), 'eeeeeeee-0000-0000-0000-000000000001',
   '2026-07-01','2026-07-15', 10,
   'ANNUEL','EN_ATTENTE','Vacances d''été', NOW(), 'jean.dupont@ecorh.cm'),

  (UUID(), 'eeeeeeee-0000-0000-0000-000000000002',
   '2026-06-10','2026-06-12', 2,
   'EXCEPTIONNEL','APPROUVE','Mariage', NOW(), 'alice.kamdem@ecorh.cm'),

  (UUID(), 'eeeeeeee-0000-0000-0000-000000000003',
   '2026-05-05','2026-05-09', 5,
   'MALADIE','REFUSE','Arrêt médical', NOW(), 'ibrahim.bello@ecorh.cm');

-- ── Candidats exemples ────────────────────────────────────────────────
INSERT INTO candidats
  (id, matricule, nom, prenom, email, cin, post,
   niveau_etude, statut, created_at, created_by)
VALUES
  (UUID(),'CAN001','Martin','Paul','paul.martin@mail.com','FR001',
   'Développeur Full Stack','Master 2','SOUMISE', NOW(),'rh@ecorh.cm'),

  (UUID(),'CAN002','Nkomo','Carine','carine.nkomo@mail.com','CM002',
   'Data Analyst','Licence','EN_COURS', NOW(),'rh@ecorh.cm'),

  (UUID(),'CAN003','Diallo','Amadou','amadou.diallo@mail.com','SN003',
   'Chef de Projet IT','Master 1','ENTRETIEN', NOW(),'rh@ecorh.cm');

