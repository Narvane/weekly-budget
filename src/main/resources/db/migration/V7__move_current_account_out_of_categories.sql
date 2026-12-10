CREATE TABLE current_account_allocation (
    budget_id UUID NOT NULL REFERENCES budget(id) ON DELETE CASCADE,
    week_id UUID NOT NULL REFERENCES budget_week(id) ON DELETE CASCADE,
    weight INTEGER NOT NULL DEFAULT 100,
    planned_amount DECIMAL(14, 2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_current_account_allocation PRIMARY KEY (budget_id, week_id),
    CONSTRAINT ck_current_account_allocation_weight CHECK (weight >= 0),
    CONSTRAINT ck_current_account_allocation_amount CHECK (planned_amount >= 0)
);

INSERT INTO current_account_allocation (budget_id, week_id, weight, planned_amount)
SELECT c.budget_id, a.week_id, a.weight, a.planned_amount
FROM weekly_allocation a
JOIN budget_category c ON c.id = a.category_id
WHERE c.account_type = 'CURRENT_ACCOUNT';

DELETE FROM budget_category WHERE account_type = 'CURRENT_ACCOUNT';

ALTER TABLE budget_category DROP CONSTRAINT ck_budget_category_type;
ALTER TABLE budget_category DROP COLUMN account_type;

DELETE FROM category_template WHERE account_type = 'CURRENT_ACCOUNT';

ALTER TABLE category_template DROP CONSTRAINT ck_category_template_type;
ALTER TABLE category_template DROP COLUMN account_type;
