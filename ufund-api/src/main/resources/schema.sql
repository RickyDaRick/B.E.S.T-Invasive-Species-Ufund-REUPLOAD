CREATE TABLE IF NOT EXISTS app_user(
    id SERIAL PRIMARY KEY NOT NULL,
    user_name varchar(50) NOT NULL,
    password varchar(50) NOT NULL,
    is_manager boolean NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_app_user_user_name
    ON app_user(user_name);

CREATE TABLE IF NOT EXISTS needs(
    id SERIAL PRIMARY KEY NOT NULL,
    name varchar(255) NOT NULL,
    description varchar(500) NOT NULL,
    goal double precision NOT NULL,
    current_amount double precision,
    location varchar(255),
    start_date date,
    end_date date,
    type int NOT NULL,
    hidden boolean NOT NULL,
    proposed boolean NOT NULL,
    votes integer NOT NULL DEFAULT 0,
    cost integer NOT NULL DEFAULT 0
);

ALTER TABLE needs
    ALTER COLUMN description TYPE varchar(500),
    ALTER COLUMN goal TYPE double precision USING goal::double precision,
    ALTER COLUMN current_amount TYPE double precision USING current_amount::double precision;

ALTER TABLE needs
    ADD COLUMN IF NOT EXISTS votes integer NOT NULL DEFAULT 0;
    ALTER TABLE needs
    ADD COLUMN IF NOT EXISTS proposed_by varchar(50);

ALTER TABLE needs
    ADD COLUMN IF NOT EXISTS proposal_status varchar(20);

UPDATE needs SET proposal_status = 'PENDING'
    WHERE proposed = TRUE AND proposal_status IS NULL;

CREATE TABLE IF NOT EXISTS need_voters (
    need_id integer NOT NULL REFERENCES needs(id) ON DELETE CASCADE,
    voter varchar(255) NOT NULL,
    PRIMARY KEY (need_id, voter)
);

CREATE TABLE IF NOT EXISTS basket(
    id SERIAL PRIMARY KEY NOT NULL,
    need_id int NOT NULL,
    user_id int NOT NULL,
    amount int NOT NULL DEFAULT 0,
    CONSTRAINT fk_basket_need_id
        FOREIGN KEY (need_id) REFERENCES needs(id) ON DELETE CASCADE
);

ALTER TABLE basket ALTER COLUMN amount SET DEFAULT 1;

CREATE UNIQUE INDEX IF NOT EXISTS idx_basket_user_need
    ON basket(user_id, need_id);

DELETE FROM basket b
WHERE NOT EXISTS (
    SELECT 1 FROM needs n WHERE n.id = b.need_id
);
