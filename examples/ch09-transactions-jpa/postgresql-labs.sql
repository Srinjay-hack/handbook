-- PostgreSQL reference snippets. Use a disposable development database.
CREATE TABLE IF NOT EXISTS invoice (
  id text PRIMARY KEY,
  tenant_id text NOT NULL,
  status text NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now(),
  version bigint NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS idempotency_record (
  tenant_id text NOT NULL,
  request_key text NOT NULL,
  request_hash text NOT NULL,
  status text NOT NULL,
  PRIMARY KEY(tenant_id,request_key)
);
CREATE INDEX IF NOT EXISTS idx_invoice_tenant_status_time
  ON invoice(tenant_id,status,created_at DESC,id DESC);

-- Atomic idempotency admission:
INSERT INTO idempotency_record(tenant_id,request_key,request_hash,status)
VALUES ('T1','request-1','sha256:payload-hash','PENDING')
ON CONFLICT (tenant_id,request_key) DO NOTHING;

-- Keyset page, requires matching sort order:
SELECT id,status,created_at FROM invoice
WHERE tenant_id='T1'
  AND (created_at,id) < (TIMESTAMPTZ '2026-01-01 00:00:00+00','cursor-id')
ORDER BY created_at DESC,id DESC
LIMIT 50;

-- Lock wait diagnosis; appropriate permissions required:
SELECT pid,state,wait_event_type,wait_event,
       pg_blocking_pids(pid) AS blocked_by,
       left(query,140) AS sql_text
FROM pg_stat_activity WHERE wait_event_type='Lock';

-- Query plan analysis (read query):
EXPLAIN (ANALYZE,BUFFERS)
SELECT id FROM invoice WHERE tenant_id='T1' AND status='PENDING'
ORDER BY created_at DESC,id DESC LIMIT 50;
