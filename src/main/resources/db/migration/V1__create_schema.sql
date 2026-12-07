CREATE TABLE users
(
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roles
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE user_roles
(
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id)
        REFERENCES roles (id) ON DELETE RESTRICT
);

CREATE TABLE designations
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE employees
(
    id                BIGSERIAL PRIMARY KEY,
    user_id           BIGINT       NOT NULL UNIQUE,
    employee_code     VARCHAR(50)  NOT NULL UNIQUE,
    first_name        VARCHAR(100) NOT NULL,
    last_name         VARCHAR(100) NOT NULL,
    designation_id    BIGINT       NOT NULL,
    manager_id        BIGINT,
    employment_status VARCHAR(20)  NOT NULL,
    join_date         DATE         NOT NULL,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_employee_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_employee_designation FOREIGN KEY (designation_id)
        REFERENCES designations (id) ON DELETE RESTRICT,
    CONSTRAINT fk_employee_manager FOREIGN KEY (manager_id)
        REFERENCES employees (id) ON DELETE SET NULL,
    CONSTRAINT chk_employment_status CHECK (employment_status IN ('ACTIVE', 'INACTIVE'))
);

CREATE TABLE skills
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE employee_skills
(
    employee_id BIGINT NOT NULL,
    skill_id    BIGINT NOT NULL,
    PRIMARY KEY (employee_id, skill_id),
    CONSTRAINT fk_emp_skill_employee FOREIGN KEY (employee_id)
        REFERENCES employees (id) ON DELETE RESTRICT,
    CONSTRAINT fk_emp_skill_skill FOREIGN KEY (skill_id)
        REFERENCES skills (id) ON DELETE RESTRICT
);

CREATE TABLE projects
(
    id               BIGSERIAL PRIMARY KEY,
    project_code     VARCHAR(50)  NOT NULL UNIQUE,
    name             VARCHAR(255) NOT NULL,
    description      TEXT,
    status           VARCHAR(20)  NOT NULL,
    start_date       DATE         NOT NULL,
    target_end_date  DATE,
    project_owner_id BIGINT       NOT NULL,
    created_by       BIGINT       NOT NULL,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_project_owner FOREIGN KEY (project_owner_id)
        REFERENCES employees (id) ON DELETE RESTRICT,
    CONSTRAINT fk_project_creator FOREIGN KEY (created_by)
        REFERENCES employees (id) ON DELETE RESTRICT,
    CONSTRAINT chk_project_status CHECK (status IN ('PLANNED', 'ACTIVE', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE project_requirements
(
    id                           BIGSERIAL PRIMARY KEY,
    project_id                   BIGINT  NOT NULL,
    skill_id                     BIGINT  NOT NULL,
    required_capacity_percentage INTEGER NOT NULL,
    CONSTRAINT fk_req_project FOREIGN KEY (project_id)
        REFERENCES projects (id) ON DELETE RESTRICT,
    CONSTRAINT fk_req_skill FOREIGN KEY (skill_id)
        REFERENCES skills (id) ON DELETE RESTRICT,
    CONSTRAINT uq_project_skill UNIQUE (project_id, skill_id),
    CONSTRAINT chk_required_capacity CHECK (required_capacity_percentage > 0)
);

CREATE TABLE resource_allocations
(
    id                    BIGSERIAL PRIMARY KEY,
    employee_id           BIGINT    NOT NULL,
    project_id            BIGINT    NOT NULL,
    skill_id              BIGINT    NOT NULL,
    allocation_percentage INTEGER   NOT NULL,
    start_date            DATE      NOT NULL,
    end_date              DATE,
    allocated_by          BIGINT    NOT NULL,
    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alloc_employee FOREIGN KEY (employee_id)
        REFERENCES employees (id) ON DELETE RESTRICT,
    CONSTRAINT fk_alloc_project FOREIGN KEY (project_id)
        REFERENCES projects (id) ON DELETE RESTRICT,
    CONSTRAINT fk_alloc_skill FOREIGN KEY (skill_id)
        REFERENCES skills (id) ON DELETE RESTRICT,
    CONSTRAINT fk_alloc_created_by FOREIGN KEY (allocated_by)
        REFERENCES employees (id) ON DELETE RESTRICT,
    CONSTRAINT chk_allocation_percentage CHECK (allocation_percentage > 0 AND allocation_percentage <= 100),
    CONSTRAINT chk_allocation_dates CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE TABLE refresh_tokens
(
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    token_hash VARCHAR(500) NOT NULL UNIQUE,
    expires_at TIMESTAMP    NOT NULL,
    is_revoked BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
);