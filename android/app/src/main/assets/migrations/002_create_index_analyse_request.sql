CREATE INDEX IF NOT EXISTS idx_analyse_requests_status ON analyse_requests(status);
CREATE INDEX IF NOT EXISTS idx_analyse_requests_client ON analyse_requests(client_uid);
CREATE INDEX IF NOT EXISTS idx_analyse_requests_date   ON analyse_requests(date_sampled);
CREATE UNIQUE INDEX IF NOT EXISTS idx_analyse_requests_remote ON analyse_requests(remote_uid) WHERE remote_uid is not null;