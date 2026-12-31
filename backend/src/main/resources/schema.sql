CREATE TABLE IF NOT EXISTS url_dictionary (
    url_id BIGSERIAL PRIMARY KEY,
    url TEXT NOT NULL UNIQUE,
    last_checked_timestamp TIMESTAMPTZ NOT NULL,
    last_checked_day DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS system_report (
    id BIGSERIAL PRIMARY KEY,
    url_id BIGINT NOT NULL REFERENCES url_dictionary(url_id) ON DELETE CASCADE,
    url TEXT NOT NULL,
    report_time_stamp TIMESTAMPTZ NOT NULL,
    report_date DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS manual_report (
    id BIGSERIAL PRIMARY KEY,
    url_id BIGINT NOT NULL REFERENCES url_dictionary(url_id) ON DELETE CASCADE,
    url TEXT NOT NULL,
    report_time_stamp TIMESTAMPTZ NOT NULL,
    report_date DATE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_system_report_url_date
    ON system_report (url_id, report_date);

CREATE INDEX IF NOT EXISTS idx_manual_report_url_date
    ON manual_report (url_id, report_date);
