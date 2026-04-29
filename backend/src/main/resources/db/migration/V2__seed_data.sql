-- ============================================================
-- Seed data for development and testing
-- ============================================================

INSERT INTO shippers (id, name, email, phone, company_code) VALUES
    ('a0000000-0000-0000-0000-000000000001', 'Acme Corp', 'logistics@acme.com', '555-0101', 'ACME'),
    ('a0000000-0000-0000-0000-000000000002', 'Dirty Labs', 'shipping@dirtylabs.com', '555-0102', 'DLABS'),
    ('a0000000-0000-0000-0000-000000000003', 'Orgain Inc', 'freight@orgain.com', '555-0103', 'ORGAIN');

INSERT INTO carriers (id, name, mc_number, dot_number, max_capacity_lbs) VALUES
    ('b0000000-0000-0000-0000-000000000001', 'Swift Transport', 'MC-123456', 'DOT-111111', 44000),
    ('b0000000-0000-0000-0000-000000000002', 'Western Haulers', 'MC-789012', 'DOT-222222', 44000),
    ('b0000000-0000-0000-0000-000000000003', 'Eagle Freight', 'MC-345678', 'DOT-333333', 42000);
