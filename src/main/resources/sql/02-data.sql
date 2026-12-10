-- Faste værdier og demobrugere. Køres efter 01-schema.sql

-- De tre roller i systemet
INSERT INTO role (name) VALUES ('customer'), ('salesperson'), ('admin');

-- De fire statusser en ordre kan have
INSERT INTO order_status (name) VALUES ('NY'), ('TILBUD_SENDT'), ('BETALT'), ('AFVIST');

-- Materialekategorier. Træ prises pr. meter, beslag pr. stk.
-- Stern er delt i under- og overstern, fordi de er to forskellige brædder i styklisten
INSERT INTO material_category (name, price_per_meter) VALUES
    ('stolpe', TRUE),
    ('rem', TRUE),
    ('spær', TRUE),
    ('understern', TRUE),
    ('overstern', TRUE),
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

-- Materialer til stolper, remme, spær og stern. Træ prises pr. meter, så price er en meterpris.
-- [MANGLER: Fogs rigtige meterpriser]. Priserne herunder er fiktive. Stolpens 50 kr. er den samme som i acceptkriteriet til US-3
INSERT INTO material (category_id, description, unit, price) VALUES
    ((SELECT category_id FROM material_category WHERE name = 'stolpe'), '97x97 mm trykimp. stolpe', 'stk', 50.00),
    ((SELECT category_id FROM material_category WHERE name = 'rem'), '45x195 mm spærtræ ubh.', 'stk', 40.00),
    ((SELECT category_id FROM material_category WHERE name = 'spær'), '45x195 mm spærtræ ubh.', 'stk', 40.00),
    ((SELECT category_id FROM material_category WHERE name = 'understern'), '25x200 mm trykimp. brædt', 'stk', 30.00),
    ((SELECT category_id FROM material_category WHERE name = 'overstern'), '25x125 mm trykimp. brædt', 'stk', 20.00);

-- Stolper findes kun i 300 cm
INSERT INTO material_variant (material_id, length_cm)
SELECT m.material_id, 300
FROM material m JOIN material_category c ON c.category_id = m.category_id
WHERE c.name = 'stolpe';

-- Remme, spær og sternbrædder findes i alle standardlængderne
INSERT INTO material_variant (material_id, length_cm)
SELECT m.material_id, l.length_cm
FROM material m
JOIN material_category c ON c.category_id = m.category_id
CROSS JOIN (VALUES (300), (360), (420), (480), (540), (600)) AS l (length_cm)
WHERE c.name IN ('rem', 'spær', 'understern', 'overstern');
