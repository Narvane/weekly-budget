CREATE TABLE category_template (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    account_type VARCHAR(24) NOT NULL,
    default_total DECIMAL(14, 2) NOT NULL DEFAULT 0,
    position INTEGER NOT NULL,
    CONSTRAINT uq_category_template_position UNIQUE (position),
    CONSTRAINT ck_category_template_type CHECK (account_type IN ('CURRENT_ACCOUNT', 'SAVINGS')),
    CONSTRAINT ck_category_template_total CHECK (default_total >= 0),
    CONSTRAINT ck_category_template_position CHECK (position >= 0)
);

INSERT INTO category_template(id, name, account_type, default_total, position) VALUES
    ('10000000-0000-0000-0000-000000000001', 'Gastos livres', 'CURRENT_ACCOUNT', 0, 0),
    ('10000000-0000-0000-0000-000000000002', 'Saídas baratas', 'SAVINGS', 0, 1),
    ('10000000-0000-0000-0000-000000000003', 'Eventos', 'SAVINGS', 0, 2),
    ('10000000-0000-0000-0000-000000000004', 'Presentes', 'SAVINGS', 0, 3),
    ('10000000-0000-0000-0000-000000000005', 'Saídas caras', 'SAVINGS', 0, 4),
    ('10000000-0000-0000-0000-000000000006', 'Aquisições', 'SAVINGS', 0, 5);
