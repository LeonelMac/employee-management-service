CREATE TABLE employees (
    id BIGINT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100),
    last_name VARCHAR(100) NOT NULL,
    maternal_last_name VARCHAR(100),
    gender VARCHAR(20) NOT NULL,
    birth_date DATE NOT NULL,
    position VARCHAR(150) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    active BOOLEAN NOT NULL,
    version BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_employee_gender CHECK (gender IN ('FEMALE','MALE','OTHER','UNSPECIFIED'))
);
