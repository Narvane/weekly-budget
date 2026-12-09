CREATE TABLE budget_category (
    id UUID PRIMARY KEY,
    budget_id UUID NOT NULL REFERENCES budget(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    account_type VARCHAR(24) NOT NULL,
    planned_total DECIMAL(14, 2) NOT NULL,
    CONSTRAINT ck_budget_category_type CHECK (account_type IN ('CURRENT_ACCOUNT', 'SAVINGS')),
    CONSTRAINT ck_budget_category_total CHECK (planned_total >= 0)
);
CREATE INDEX idx_budget_category_budget ON budget_category(budget_id);

CREATE TABLE budget_week (
    id UUID PRIMARY KEY,
    budget_id UUID NOT NULL REFERENCES budget(id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    start_date DATE NOT NULL,
    end_date_exclusive DATE NOT NULL,
    CONSTRAINT uq_budget_week_position UNIQUE (budget_id, position),
    CONSTRAINT ck_budget_week_position CHECK (position >= 0),
    CONSTRAINT ck_budget_week_range CHECK (start_date < end_date_exclusive)
);

CREATE TABLE weekly_allocation (
    category_id UUID NOT NULL REFERENCES budget_category(id) ON DELETE CASCADE,
    week_id UUID NOT NULL REFERENCES budget_week(id) ON DELETE CASCADE,
    weight INTEGER NOT NULL DEFAULT 100,
    planned_amount DECIMAL(14, 2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_weekly_allocation PRIMARY KEY (category_id, week_id),
    CONSTRAINT ck_allocation_weight CHECK (weight >= 0),
    CONSTRAINT ck_allocation_amount CHECK (planned_amount >= 0)
);

CREATE TABLE expense (
    id UUID PRIMARY KEY,
    budget_id UUID NOT NULL REFERENCES budget(id) ON DELETE CASCADE,
    category_id UUID NOT NULL REFERENCES budget_category(id) ON DELETE CASCADE,
    spent_on DATE NOT NULL,
    amount DECIMAL(14, 2) NOT NULL,
    description VARCHAR(240) NOT NULL DEFAULT '',
    CONSTRAINT ck_expense_amount CHECK (amount > 0)
);
CREATE INDEX idx_expense_budget_date ON expense(budget_id, spent_on);
