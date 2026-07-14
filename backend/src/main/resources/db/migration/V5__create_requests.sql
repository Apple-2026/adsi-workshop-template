CREATE TABLE requests (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL REFERENCES employees(id),
    approver_id BIGINT REFERENCES employees(id),
    type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    target_date DATE NOT NULL,
    corrected_clock_in VARCHAR(5),
    corrected_clock_out VARCHAR(5),
    leave_type VARCHAR(10),
    reason VARCHAR(1000),
    original_request_id BIGINT REFERENCES requests(id),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);
