CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO users (email, password, role)
VALUES
    ('admin@example.com', crypt('admin123', gen_salt('bf', 12)), 'ADMIN'),
    ('user@example.com',  crypt('user123',  gen_salt('bf', 12)), 'USER')
    ON CONFLICT (email) DO NOTHING;