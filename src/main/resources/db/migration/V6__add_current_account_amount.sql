ALTER TABLE budget ADD COLUMN current_account_amount DECIMAL(14, 2) NOT NULL DEFAULT 0;

UPDATE budget SET current_account_amount = COALESCE((
    SELECT SUM(c.planned_total)
    FROM budget_category c
    WHERE c.budget_id = budget.id AND c.account_type = 'CURRENT_ACCOUNT'
), 0);

ALTER TABLE budget ADD CONSTRAINT ck_budget_current_account_non_negative
    CHECK (current_account_amount >= 0);
