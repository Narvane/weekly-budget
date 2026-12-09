ALTER TABLE budget ADD COLUMN week_boundary_mode VARCHAR(24) NOT NULL DEFAULT 'GROUP_SHORT_EDGES';
ALTER TABLE budget ADD CONSTRAINT ck_budget_week_boundary_mode
    CHECK (week_boundary_mode IN ('GROUP_SHORT_EDGES', 'KEEP_SHORT_EDGES'));
