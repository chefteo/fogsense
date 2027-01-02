CREATE TABLE IF NOT EXISTS authorized_devices (
    device_id TEXT PRIMARY KEY NOT NULL,
    token_hash TEXT NOT NULL,
    encrypted_token TEXT NOT NULL,
    device_type TEXT NOT NULL,
    device_version INTEGER NOT NULL,
    provisioned_at TEXT NOT NULL
);
