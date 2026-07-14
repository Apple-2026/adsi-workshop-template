CREATE TABLE paid_leave_balances (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL REFERENCES employees(id),
    fiscal_year INT NOT NULL,
    granted_days INT NOT NULL DEFAULT 20,
    used_days NUMERIC(4, 1) NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (employee_id, fiscal_year)
);
