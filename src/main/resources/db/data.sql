-- ============================================
-- CBS Invoice Service - Initial Data
-- Lookup Tables Data (Idempotent - safe to run multiple times)
-- Version: 1.0
-- Date: January 31, 2026
-- ============================================

-- ============================================
-- PAYMENT STATUSES
-- Insert only if code doesn't exist (idempotent)
-- ============================================
INSERT INTO payment_statuses (id, code, name_en, name_fr, description_en, description_fr, display_order, active, created_at, created_by)
SELECT RANDOM_UUID(), 'UNPAID', 'Unpaid', 'Impayé', 'Invoice has not been paid yet', 'La facture n''a pas encore été payée', 1, TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM payment_statuses WHERE code = 'UNPAID');

INSERT INTO payment_statuses (id, code, name_en, name_fr, description_en, description_fr, display_order, active, created_at, created_by)
SELECT RANDOM_UUID(), 'PAID', 'Paid', 'Payé', 'Invoice has been fully paid', 'La facture a été entièrement payée', 2, TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM payment_statuses WHERE code = 'PAID');

INSERT INTO payment_statuses (id, code, name_en, name_fr, description_en, description_fr, display_order, active, created_at, created_by)
SELECT RANDOM_UUID(), 'PAID_PARTIALLY', 'Paid Partially', 'Payé partiellement', 'Invoice has been partially paid (deposit received but balance remaining)', 'La facture a été partiellement payée (acompte reçu mais solde restant)', 3, TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM payment_statuses WHERE code = 'PAID_PARTIALLY');

-- ============================================
-- PAYMENT METHODS
-- Insert only if code doesn't exist (idempotent)
-- ============================================
INSERT INTO payment_methods (id, code, name_en, name_fr, description_en, description_fr, display_order, active, created_at, created_by)
SELECT RANDOM_UUID(), 'CASH', 'Cash', 'Espèces', 'Payment made in cash', 'Paiement effectué en espèces', 1, TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM payment_methods WHERE code = 'CASH');

INSERT INTO payment_methods (id, code, name_en, name_fr, description_en, description_fr, display_order, active, created_at, created_by)
SELECT RANDOM_UUID(), 'CHECK', 'Check', 'Chèque', 'Payment made by check', 'Paiement effectué par chèque', 2, TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM payment_methods WHERE code = 'CHECK');

INSERT INTO payment_methods (id, code, name_en, name_fr, description_en, description_fr, display_order, active, created_at, created_by)
SELECT RANDOM_UUID(), 'BILLS', 'Bills', 'Effet', 'Payment made by bills of exchange', 'Paiement effectué par effet de commerce', 3, TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM payment_methods WHERE code = 'BILLS');

-- ============================================
-- ROLES
-- Insert only if code doesn't exist (idempotent)
-- ============================================
INSERT INTO roles (id, code, name_en, name_fr, description_en, description_fr, active, created_at, created_by)
SELECT RANDOM_UUID(), 'ROLE_ADMIN', 'Administrator', 'Administrateur', 'Full access to all features including user management', 'Accès complet à toutes les fonctionnalités, y compris la gestion des utilisateurs', TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE code = 'ROLE_ADMIN');

INSERT INTO roles (id, code, name_en, name_fr, description_en, description_fr, active, created_at, created_by)
SELECT RANDOM_UUID(), 'ROLE_USER', 'User', 'Utilisateur', 'Standard access to invoices and clients', 'Accès standard aux factures et aux clients', TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE code = 'ROLE_USER');

INSERT INTO roles (id, code, name_en, name_fr, description_en, description_fr, active, created_at, created_by)
SELECT RANDOM_UUID(), 'ROLE_VIEWER', 'Viewer', 'Lecteur', 'Read-only access to invoices and clients', 'Accès en lecture seule aux factures et aux clients', TRUE, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE code = 'ROLE_VIEWER');

-- ============================================
-- DEFAULT ADMIN USER
-- Password: admin123 (BCrypt encoded)
-- IMPORTANT: Change this password after first login!
-- ============================================
INSERT INTO users (id, username, password, email, first_name, last_name, enabled, account_non_expired, account_non_locked, credentials_non_expired, failed_login_attempts, created_at, created_by)
SELECT RANDOM_UUID(), 'admin', '$2a$10$INJOFDAqwqkG4YMzZn6moODH0o96aDatgGaD8QvZKrWb5HoSlf4bG', 'admin@cbs.local', 'System', 'Administrator', TRUE, TRUE, TRUE, TRUE, 0, CURRENT_TIMESTAMP, 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- Assign ADMIN role to admin user (using subqueries to get IDs by code/username)
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r 
WHERE u.username = 'admin' AND r.code = 'ROLE_ADMIN'
AND NOT EXISTS (
    SELECT 1 FROM user_roles ur 
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);
