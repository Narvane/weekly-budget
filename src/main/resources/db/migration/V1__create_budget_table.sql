CREATE TABLE budget (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    start_date DATE NOT NULL,
    end_date_exclusive DATE NOT NULL,
    salary_reference DECIMAL(14, 2) NOT NULL,
    stage VARCHAR(24) NOT NULL DEFAULT 'CREATED',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_budget_date_range CHECK (start_date < end_date_exclusive),
    CONSTRAINT ck_budget_salary_non_negative CHECK (salary_reference >= 0),
    CONSTRAINT ck_budget_stage CHECK (stage IN ('CREATED', 'PLANNING', 'TRACKING'))
);

CREATE INDEX idx_budget_start_date ON budget (start_date);
