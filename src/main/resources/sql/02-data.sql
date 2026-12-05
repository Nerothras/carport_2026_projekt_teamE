-- Faste værdier og demobrugere. Køres efter 01-schema.sql

-- De tre roller i systemet
INSERT INTO role (name) VALUES ('customer'), ('salesperson'), ('admin');

-- De fire statusser en ordre kan have
INSERT INTO order_status (name) VALUES ('NY'), ('TILBUD_SENDT'), ('BETALT'), ('AFVIST');

-- Materialekategorier. Træ prises pr. meter, beslag pr. stk.
INSERT INTO material_category (name, price_per_meter) VALUES
    ('stolpe', TRUE),
    ('rem', TRUE),
    ('spær', TRUE),
    ('stern', TRUE),
    ('tagplade', FALSE),
    ('beslag', FALSE);

-- Postnummer til demobrugerne
INSERT INTO zip_code (zip, city) VALUES (2800, 'Kongens Lyngby');

-- Demobrugere til test og demo. Kun hashen af passwordet står her
INSERT INTO users (role_id, email, password_hash, name, phone, address, zip) VALUES
    ((SELECT role_id FROM role WHERE name = 'salesperson'), 'saelger@fog.dk',
     '$2a$10$/fAKKL.VM09MbnNK36eVTujHpZLKK0Th0GOjJIAWm6GFezVccUn0u', 'Demo Sælger', '45870000', 'Firskovvej 20', 2800),
    ((SELECT role_id FROM role WHERE name = 'admin'), 'admin@fog.dk',
     '$2a$10$4URstJPqU/E8Rh1HZSg9g.zWhdj2zD7QRm64mloXWhIH4eyUCPyhm', 'Demo Admin', '45870001', 'Firskovvej 20', 2800);
