-- ============================================
-- CBS Invoice Service - Database Schema
-- H2 Database DDL (Idempotent - safe to run multiple times)
-- Version: 1.0
-- Date: January 31, 2026
-- ============================================

-- ============================================
-- LOOKUP TABLES (Static/Reference Data)
-- ============================================

-- Payment Statuses Lookup Table
CREATE TABLE IF NOT EXISTS payment_statuses (
    id              VARCHAR(36)     NOT NULL,
    code            VARCHAR(20)     NOT NULL,
    name_en         VARCHAR(100)    NOT NULL,
    name_fr         VARCHAR(100)    NOT NULL,
    description_en  VARCHAR(255),
    description_fr  VARCHAR(255),
    display_order   INT             DEFAULT 0,
    active          BOOLEAN         DEFAULT TRUE,
    created_at      TIMESTAMP(6)    NOT NULL,
    updated_at      TIMESTAMP(6),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    
    CONSTRAINT pk_payment_statuses PRIMARY KEY (id),
    CONSTRAINT uk_payment_statuses_code UNIQUE (code)
);

-- Payment Methods Lookup Table
CREATE TABLE IF NOT EXISTS payment_methods (
    id              VARCHAR(36)     NOT NULL,
    code            VARCHAR(20)     NOT NULL,
    name_en         VARCHAR(100)    NOT NULL,
    name_fr         VARCHAR(100)    NOT NULL,
    description_en  VARCHAR(255),
    description_fr  VARCHAR(255),
    display_order   INT             DEFAULT 0,
    active          BOOLEAN         DEFAULT TRUE,
    created_at      TIMESTAMP(6)    NOT NULL,
    updated_at      TIMESTAMP(6),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    
    CONSTRAINT pk_payment_methods PRIMARY KEY (id),
    CONSTRAINT uk_payment_methods_code UNIQUE (code)
);

-- ============================================
-- CLIENTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS clients (
    id              VARCHAR(36)     NOT NULL,
    code            VARCHAR(20)     NOT NULL,
    label           VARCHAR(200)    NOT NULL,
    tax_number      VARCHAR(50),
    created_at      TIMESTAMP(6)    NOT NULL,
    updated_at      TIMESTAMP(6),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    
    CONSTRAINT pk_clients PRIMARY KEY (id),
    CONSTRAINT uk_clients_code UNIQUE (code)
);

-- Indexes for clients
CREATE INDEX IF NOT EXISTS idx_clients_label ON clients(label);

-- ============================================
-- INVOICES TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS invoices (
    id                  VARCHAR(36)     NOT NULL,
    number              VARCHAR(8)      NOT NULL,
    invoice_date        DATE            NOT NULL,
    amount_ttc          DECIMAL(10,3)   NOT NULL,
    deposit             DECIMAL(10,3)   DEFAULT 0,
    withholding_tax     DECIMAL(10,3)   DEFAULT 0,
    payment_status_id   VARCHAR(36)     NOT NULL,
    payment_method_id   VARCHAR(36),
    due_date            DATE,
    payment_reference   VARCHAR(50),
    client_id           VARCHAR(36)     NOT NULL,
    created_at          TIMESTAMP(6)    NOT NULL,
    updated_at          TIMESTAMP(6),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    
    CONSTRAINT pk_invoices PRIMARY KEY (id),
    CONSTRAINT uk_invoices_number UNIQUE (number),
    CONSTRAINT fk_invoices_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_invoices_payment_status FOREIGN KEY (payment_status_id) REFERENCES payment_statuses(id),
    CONSTRAINT fk_invoices_payment_method FOREIGN KEY (payment_method_id) REFERENCES payment_methods(id),
    CONSTRAINT chk_invoices_amount_positive CHECK (amount_ttc >= 0),
    CONSTRAINT chk_invoices_deposit_positive CHECK (deposit >= 0),
    CONSTRAINT chk_invoices_withholding_positive CHECK (withholding_tax >= 0)
);

-- Indexes for invoices
CREATE INDEX IF NOT EXISTS idx_invoices_client_id ON invoices(client_id);
CREATE INDEX IF NOT EXISTS idx_invoices_payment_status_id ON invoices(payment_status_id);
CREATE INDEX IF NOT EXISTS idx_invoices_date ON invoices(invoice_date);
CREATE INDEX IF NOT EXISTS idx_invoices_number ON invoices(number);

-- ============================================
-- SECURITY TABLES (Users, Roles, User-Roles)
-- ============================================

-- Roles Table
CREATE TABLE IF NOT EXISTS roles (
    id              VARCHAR(36)     NOT NULL,
    code            VARCHAR(50)     NOT NULL,
    name_en         VARCHAR(100)    NOT NULL,
    name_fr         VARCHAR(100)    NOT NULL,
    description_en  VARCHAR(255),
    description_fr  VARCHAR(255),
    active          BOOLEAN         DEFAULT TRUE,
    created_at      TIMESTAMP(6)    NOT NULL,
    updated_at      TIMESTAMP(6),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    
    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uk_roles_code UNIQUE (code)
);

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id                      VARCHAR(36)     NOT NULL,
    username                VARCHAR(50)     NOT NULL,
    password                VARCHAR(100)    NOT NULL,
    email                   VARCHAR(255)    NOT NULL,
    first_name              VARCHAR(100)    NOT NULL,
    last_name               VARCHAR(100)    NOT NULL,
    enabled                 BOOLEAN         DEFAULT TRUE,
    account_non_expired     BOOLEAN         DEFAULT TRUE,
    account_non_locked      BOOLEAN         DEFAULT TRUE,
    credentials_non_expired BOOLEAN         DEFAULT TRUE,
    last_login_at           TIMESTAMP(6),
    failed_login_attempts   INT             DEFAULT 0,
    locked_at               TIMESTAMP(6),
    created_at              TIMESTAMP(6)    NOT NULL,
    updated_at              TIMESTAMP(6),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
);

-- User-Roles Join Table (Many-to-Many)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id     VARCHAR(36)     NOT NULL,
    role_id     VARCHAR(36)     NOT NULL,
    
    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Indexes for users
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_enabled ON users(enabled);
