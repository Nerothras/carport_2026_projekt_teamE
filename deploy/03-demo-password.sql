-- Demobrugernes password fra 02-data.sql er kendt fra repoet, så på serveren får de et nyt fra DEMO_PASSWORD i .env
\getenv demo_password DEMO_PASSWORD

CREATE EXTENSION IF NOT EXISTS pgcrypto;

UPDATE users
SET password_hash = crypt(:'demo_password', gen_salt('bf', 10))
WHERE email IN ('saelger@fog.dk', 'admin@fog.dk');

-- Lucas' egne brugere på serveren. De får samme password som demobrugerne
INSERT INTO users (role_id, email, password_hash, name) VALUES
    ((SELECT role_id FROM role WHERE name = 'salesperson'), 'lucas.saelger@fog.dk',
     crypt(:'demo_password', gen_salt('bf', 10)), 'Lucas Sælger'),
    ((SELECT role_id FROM role WHERE name = 'admin'), 'lucas.admin@fog.dk',
     crypt(:'demo_password', gen_salt('bf', 10)), 'Lucas Admin');
