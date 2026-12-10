    -- Databasen til Fog Carport, bygget ud fra ER-diagram v2
    -- Scriptet køres på en tom database

    -- Roller står i en tabel for sig, så samme rolle ikke kan skrives på flere måder
    CREATE TABLE role (
        role_id SERIAL PRIMARY KEY,
        name    VARCHAR(20) NOT NULL UNIQUE
    );

    -- Postnummer og by gemmes én gang pr. postnummer
    CREATE TABLE zip_code (
        zip  INTEGER PRIMARY KEY CHECK (zip BETWEEN 1000 AND 9999),
        city VARCHAR(50) NOT NULL
    );

    -- Alle brugere: kunder, sælgere og admin. Email gemmes altid med små bogstaver
    CREATE TABLE users (
        user_id       SERIAL PRIMARY KEY,
        role_id       INTEGER      NOT NULL REFERENCES role (role_id),
        email         VARCHAR(100) NOT NULL UNIQUE CHECK (email = LOWER(email)),
        password_hash VARCHAR(100) NOT NULL,
        name          VARCHAR(100) NOT NULL,
        phone         VARCHAR(20),
        address       VARCHAR(100),
        zip           INTEGER REFERENCES zip_code (zip)
    );

    -- Ordrestatus står i en tabel for sig af samme grund som roller
    CREATE TABLE order_status (
        status_id SERIAL PRIMARY KEY,
        name      VARCHAR(20) NOT NULL UNIQUE
    );

    -- En ordre er forespørgsel, tilbud og betaling for én carport
    CREATE TABLE orders (
        order_id       SERIAL PRIMARY KEY,
        customer_id    INTEGER       NOT NULL REFERENCES users (user_id),
        salesperson_id INTEGER REFERENCES users (user_id),
        status_id      INTEGER       NOT NULL REFERENCES order_status (status_id),
        created_at     TIMESTAMP     NOT NULL DEFAULT NOW(),
        length_cm      INTEGER       NOT NULL CHECK (length_cm BETWEEN 480 AND 780 AND length_cm % 30 = 0),
        width_cm       INTEGER       NOT NULL CHECK (width_cm BETWEEN 300 AND 600 AND width_cm % 30 = 0),
        cost_price     NUMERIC(10, 2) NOT NULL CHECK (cost_price >= 0),
        sales_price    NUMERIC(10, 2) NOT NULL CHECK (sales_price > 0),
        offer_sent_at  TIMESTAMP,
        paid_at        TIMESTAMP
    );

    -- Materialekategori, fx stolpe eller beslag. Siger også, om prisen er pr. meter
    CREATE TABLE material_category (
        category_id     SERIAL PRIMARY KEY,
        name            VARCHAR(30) NOT NULL UNIQUE,
        price_per_meter BOOLEAN     NOT NULL
    );

    -- Et materiale med beskrivelse og pris. Prisen rettes kun her
    CREATE TABLE material (
        material_id SERIAL PRIMARY KEY,
        category_id INTEGER        NOT NULL REFERENCES material_category (category_id),
        description VARCHAR(100)   NOT NULL,
        unit        VARCHAR(20)    NOT NULL,
        price       NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
    );

    -- Et materiale i en bestemt længde. Beslag har ingen længde
    CREATE TABLE material_variant (
        variant_id  SERIAL PRIMARY KEY,
        material_id INTEGER NOT NULL REFERENCES material (material_id),
        length_cm   INTEGER CHECK (length_cm > 0),
        UNIQUE (material_id, length_cm)
    );

    -- En linje i en ordres stykliste. price er materialets meterpris eller stykpris, da styklisten blev beregnet,
    -- så linjerne stadig passer med ordrens indkøbspris, hvis admin senere retter prisen på materialet
    CREATE TABLE bom_line (
        bom_line_id SERIAL PRIMARY KEY,
        order_id    INTEGER        NOT NULL REFERENCES orders (order_id),
        variant_id  INTEGER        NOT NULL REFERENCES material_variant (variant_id),
        quantity    INTEGER        NOT NULL CHECK (quantity > 0),
        instruction VARCHAR(200)   NOT NULL,
        price       NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
    );
