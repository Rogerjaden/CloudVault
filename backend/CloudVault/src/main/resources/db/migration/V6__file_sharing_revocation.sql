-- Day 6: supports revoking shares without deleting the audit record.
ALTER TABLE file_shares ADD COLUMN IF NOT EXISTS revoked_at TIMESTAMP WITH TIME ZONE;
CREATE INDEX IF NOT EXISTS idx_file_shares_token_hash ON file_shares(token_hash);
