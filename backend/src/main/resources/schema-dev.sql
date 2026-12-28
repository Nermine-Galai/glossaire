CREATE TABLE IF NOT EXISTS contexte (
    id          VARCHAR(50) PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    type_sous_domaine VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS evenement_domaine (
    id       UUID PRIMARY KEY,
    type     VARCHAR(50) NOT NULL,
    terme_id UUID NOT NULL,
    date     TIMESTAMP NOT NULL
);
