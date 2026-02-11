-- View: Consistent invoices searchable by status
CREATE OR REPLACE VIEW v_invoices_by_status AS
SELECT i.number, i.date, i.status, i.total_amount, i.days_to_due,
       i.payment_due_date, i.payment_status, i.consistent, i.customer_run
FROM invoice i
WHERE i.consistent = true;

-- View: Consistent invoices searchable by payment status
CREATE OR REPLACE VIEW v_invoices_by_payment AS
SELECT i.number, i.date, i.status, i.total_amount, i.days_to_due,
       i.payment_due_date, i.payment_status, i.consistent, i.customer_run
FROM invoice i
WHERE i.consistent = true;

-- View: Overdue invoices (30+ days overdue, no payment, no credit notes)
CREATE OR REPLACE VIEW v_overdue_report AS
SELECT i.number, i.date, i.status, i.total_amount, i.days_to_due,
       i.payment_due_date, i.payment_status, i.customer_run
FROM invoice i
LEFT JOIN invoice_payment p ON p.invoice_number = i.number
LEFT JOIN credit_note cn ON cn.invoice_number = i.number
WHERE i.consistent = true
  AND i.payment_due_date < CURRENT_DATE - INTERVAL '30 days'
  AND p.payment_date IS NULL
  AND cn.invoice_number IS NULL;

-- View: Inconsistent invoices
CREATE OR REPLACE VIEW v_inconsistent_invoices AS
SELECT i.number, i.date, i.status, i.total_amount, i.days_to_due,
       i.payment_due_date, i.payment_status, i.customer_run
FROM invoice i
WHERE i.consistent = false;

-- View: Payment status summary with count and percentage
CREATE OR REPLACE VIEW v_payment_status_summary AS
SELECT i.payment_status,
       COUNT(*) AS invoice_count,
       ROUND(COUNT(*) * 100.0 / NULLIF((SELECT COUNT(*) FROM invoice WHERE consistent = true), 0), 2) AS percentage
FROM invoice i
WHERE i.consistent = true
GROUP BY i.payment_status;