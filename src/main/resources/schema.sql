-- Create allowlist table with a generated hash column for uniqueness
CREATE TABLE IF NOT EXISTS allowlist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    url VARCHAR(2048) NOT NULL,
    url_hash CHAR(64) AS (SHA2(url, 256)) STORED,
    UNIQUE KEY unique_url_hash (url_hash)
);

-- Create denylist table (adjust if needed)
CREATE TABLE IF NOT EXISTS denylist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    url TEXT NOT NULL,
    fetched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
