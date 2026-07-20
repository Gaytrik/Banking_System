-- ============================================================
-- Loan Origination System (LOS) - Database Schema
-- Target: MySQL 8.x  (adapt data types slightly for Oracle if needed)
-- ============================================================

CREATE DATABASE IF NOT EXISTS los_db;
USE los_db;

-- ------------------------------------------------------------
-- Customers
-- ------------------------------------------------------------
CREATE TABLE customers (
    customer_id      INT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(150) NOT NULL,
    dob              DATE,
    address          VARCHAR(255),
    phone            VARCHAR(15),
    email            VARCHAR(150) UNIQUE,
    kyc_doc_path     VARCHAR(500),
    annual_income    DECIMAL(15,2) DEFAULT 0,
    credit_score     INT DEFAULT 700,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Users (login credentials, role-based)
-- ------------------------------------------------------------
CREATE TABLE users (
    user_id          INT AUTO_INCREMENT PRIMARY KEY,
    username         VARCHAR(50) NOT NULL UNIQUE,
    password_hash    VARCHAR(255) NOT NULL,
    role             VARCHAR(20) NOT NULL,           -- 'CUSTOMER' or 'ADMIN'
    customer_id      INT NULL,                       -- NULL for admin accounts
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Loan Products
-- ------------------------------------------------------------
CREATE TABLE loan_products (
    product_id         INT AUTO_INCREMENT PRIMARY KEY,
    name               VARCHAR(100) NOT NULL,
    interest_rate      DECIMAL(5,2) NOT NULL,         -- annual %, e.g. 10.50
    max_amount         DECIMAL(15,2) NOT NULL,
    max_tenure_months  INT NOT NULL,
    description        VARCHAR(500)
);

-- ------------------------------------------------------------
-- Loan Applications
-- ------------------------------------------------------------
CREATE TABLE loan_applications (
    application_id   INT AUTO_INCREMENT PRIMARY KEY,
    customer_id       INT NOT NULL,
    product_id        INT NOT NULL,
    amount            DECIMAL(15,2) NOT NULL,
    tenure_months     INT NOT NULL,
    interest_rate     DECIMAL(5,2) NOT NULL,
    emi               DECIMAL(15,2) NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                        -- PENDING -> UNDER_REVIEW -> APPROVED/REJECTED
    applied_date      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remarks           VARCHAR(500),
    CONSTRAINT fk_loanapp_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_loanapp_product FOREIGN KEY (product_id)
        REFERENCES loan_products(product_id)
);

-- ------------------------------------------------------------
-- Repayment Schedule (generated once a loan is approved)
-- ------------------------------------------------------------
CREATE TABLE repayment_schedule (
    schedule_id      INT AUTO_INCREMENT PRIMARY KEY,
    application_id    INT NOT NULL,
    installment_no    INT NOT NULL,
    emi_amount        DECIMAL(15,2) NOT NULL,
    due_date          DATE NOT NULL,
    paid_status       VARCHAR(20) DEFAULT 'DUE',      -- DUE / PAID / OVERDUE
    CONSTRAINT fk_repay_application FOREIGN KEY (application_id)
        REFERENCES loan_applications(application_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Audit Log (tracks key actions for enterprise traceability)
-- ------------------------------------------------------------
CREATE TABLE audit_log (
    log_id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT,
    action        VARCHAR(255) NOT NULL,
    entity_type   VARCHAR(50),
    entity_id     INT,
    timestamp     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Indexes for search/pagination performance
-- ------------------------------------------------------------
CREATE INDEX idx_customers_name  ON customers(name);
CREATE INDEX idx_customers_email ON customers(email);
CREATE INDEX idx_loanapp_status  ON loan_applications(status);
CREATE INDEX idx_loanapp_customer ON loan_applications(customer_id);

-- ------------------------------------------------------------
-- Seed data
-- ------------------------------------------------------------

-- Admin user (password: Admin@123 -- replace hash with your own BCrypt output before real use)
INSERT INTO users (username, password_hash, role, customer_id)
VALUES ('admin', '$2a$12$examplehashreplacewithrealbcrypthash', 'ADMIN', NULL);

-- Sample loan products
INSERT INTO loan_products (name, interest_rate, max_amount, max_tenure_months, description) VALUES
('Personal Loan',   14.00,  500000,  60, 'Unsecured personal loan for individuals'),
('Home Loan',        8.50, 5000000, 240, 'Secured loan for home purchase or construction'),
('Auto Loan',        9.75, 1500000,  84, 'Loan for new or used vehicle purchase'),
('Education Loan',   7.50,  2000000, 120, 'Loan for higher education expenses');
