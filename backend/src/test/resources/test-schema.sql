-- ============================================================================
-- schema.sql  —  Database structure for "Branch Manager"
--
-- This is the base schema from "Creating Company Database.txt". The column
-- names, types and relationships are UNCHANGED. The only pragmatic additions
-- are:
--   1. AUTO_INCREMENT on the primary keys, so the application can create new
--      rows without manually choosing IDs.
--   2. The new `user_credentials` table for authentication (as required by the
--      prompt). It maps 1-to-1 to `employee` and does NOT alter base tables.
--
-- Written to work on BOTH MySQL and H2 (H2 runs in MODE=MySQL).
-- ============================================================================

-- Drop in dependency order so re-runs on H2 are clean.
-- 1. Drop junction/mapping tables first
DROP TABLE IF EXISTS user_credentials CASCADE;
DROP TABLE IF EXISTS works_with CASCADE;
DROP TABLE IF EXISTS branch_supplier CASCADE;

-- 2. Drop dependent entity tables
DROP TABLE IF EXISTS client CASCADE;

-- 3. Drop core tables
DROP TABLE IF EXISTS employee CASCADE;
DROP TABLE IF EXISTS branch CASCADE;

-- ---- Base tables --------------------------------------------------------

CREATE TABLE employee (
                          emp_id INT PRIMARY KEY AUTO_INCREMENT,
                          first_name VARCHAR(40),
                          last_name VARCHAR(40),
                          birth_day DATE,
                          sex VARCHAR(1),
                          salary INT,
                          super_id INT,
                          branch_id INT
);

CREATE TABLE branch (
                        branch_id INT PRIMARY KEY AUTO_INCREMENT,
                        branch_name VARCHAR(40),
                        mgr_id INT,
                        mgr_start_date DATE,
                        FOREIGN KEY (mgr_id) REFERENCES employee(emp_id) ON DELETE SET NULL
);

ALTER TABLE employee
    ADD FOREIGN KEY (branch_id) REFERENCES branch(branch_id) ON DELETE SET NULL;

ALTER TABLE employee
    ADD FOREIGN KEY (super_id) REFERENCES employee(emp_id) ON DELETE SET NULL;

CREATE TABLE client (
                        client_id INT PRIMARY KEY AUTO_INCREMENT,
                        client_name VARCHAR(40),
                        branch_id INT,
                        FOREIGN KEY (branch_id) REFERENCES branch(branch_id) ON DELETE SET NULL
);

CREATE TABLE works_with (
                            emp_id INT,
                            client_id INT,
                            total_sales INT,
                            PRIMARY KEY (emp_id, client_id),
                            FOREIGN KEY (emp_id) REFERENCES employee(emp_id) ON DELETE CASCADE,
                            FOREIGN KEY (client_id) REFERENCES client(client_id) ON DELETE CASCADE
);

CREATE TABLE branch_supplier (
                                 branch_id INT,
                                 supplier_name VARCHAR(40),
                                 supply_type VARCHAR(40),
                                 PRIMARY KEY (branch_id, supplier_name),
                                 FOREIGN KEY (branch_id) REFERENCES branch(branch_id) ON DELETE CASCADE
);

-- ---- New auth table (required by prompt) --------------------------------

CREATE TABLE user_credentials (
                                  emp_id INT PRIMARY KEY,
                                  password_hash VARCHAR(255) NOT NULL,
                                  role VARCHAR(20) NOT NULL,
                                  is_active BOOLEAN DEFAULT TRUE,
                                  FOREIGN KEY (emp_id) REFERENCES employee(emp_id) ON DELETE CASCADE
);
