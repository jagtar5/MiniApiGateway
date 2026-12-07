ALTER TABLE routes
    ADD COLUMN upstream_urls TEXT NOT NULL DEFAULT '[]',
    ADD COLUMN methods TEXT NOT NULL DEFAULT '["GET"]',
    ADD COLUMN auth_required BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN cache_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN priority INTEGER NOT NULL DEFAULT 10;

UPDATE routes
SET upstream_urls = json_build_array(upstream_url)::TEXT,
    cache_enabled = cache_ttl_seconds > 0;

ALTER TABLE routes
    ALTER COLUMN cache_ttl_seconds TYPE BIGINT;
