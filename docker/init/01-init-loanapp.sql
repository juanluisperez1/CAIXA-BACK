-- Schema + seed data for Loan App
-- This script is executed by Postgres only on first container initialization.

CREATE TABLE IF NOT EXISTS loan_requests (
    id UUID PRIMARY KEY,
    applicant_name VARCHAR(255) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    document_id VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT chk_loan_requests_status
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED'))
);

CREATE INDEX IF NOT EXISTS idx_loan_requests_created_at
    ON loan_requests (created_at);

CREATE INDEX IF NOT EXISTS idx_loan_requests_document_id
    ON loan_requests (document_id);

-- Seed data useful to test endpoints:
-- GET /loans
-- GET /loans/{id}
-- PATCH /loans/{id}/status with valid and invalid transitions
INSERT INTO loan_requests (
    id, applicant_name, amount, currency, document_id, created_at, status
) VALUES
    ('11111111-1111-1111-1111-111111111111', 'Ana Perez', 1200.00, 'EUR', 'DOC-001', '2026-01-15T10:00:00Z', 'PENDING'),
    ('22222222-2222-2222-2222-222222222222', 'Luis Gomez', 5000.00, 'EUR', 'DOC-002', '2026-01-16T11:00:00Z', 'APPROVED'),
    ('33333333-3333-3333-3333-333333333333', 'Marta Diaz', 2300.00, 'EUR', 'DOC-003', '2026-01-17T12:00:00Z', 'REJECTED'),
    ('44444444-4444-4444-4444-444444444444', 'Carlos Ruiz', 800.00, 'EUR', 'DOC-004', '2026-01-18T13:00:00Z', 'CANCELLED')
ON CONFLICT (id) DO NOTHING;

