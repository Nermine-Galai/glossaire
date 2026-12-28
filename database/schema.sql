-- Schéma de la base glossaire_db : copie exacte du contrat (Partie 1, section 7.3).

CREATE TABLE contexte (
  id          VARCHAR(50) PRIMARY KEY,       -- 'delivery', 'billing'...
  nom         VARCHAR(100) NOT NULL,
  description VARCHAR(500),
  type_sous_domaine VARCHAR(20) NOT NULL    -- CORE | SUPPORTING | GENERIC
);
CREATE TABLE terme (
  id                UUID PRIMARY KEY,
  nom               VARCHAR(50)  NOT NULL,
  definition        VARCHAR(500) NOT NULL,
  contexte_id       VARCHAR(50)  NOT NULL REFERENCES contexte(id),
  statut            VARCHAR(20)  NOT NULL,   -- PROPOSE | VALIDE | OBSOLETE
  date_creation     TIMESTAMP    NOT NULL,
  date_modification TIMESTAMP    NOT NULL
);
CREATE UNIQUE INDEX ux_terme_nom_contexte ON terme (LOWER(nom), contexte_id);
CREATE TABLE terme_exemple  (terme_id UUID REFERENCES terme(id) ON DELETE CASCADE,
                             texte VARCHAR(300) NOT NULL);
CREATE TABLE terme_synonyme (terme_id UUID REFERENCES terme(id) ON DELETE CASCADE,
                             texte VARCHAR(50) NOT NULL);
CREATE TABLE evenement_domaine (
  id UUID PRIMARY KEY, type VARCHAR(50) NOT NULL,
  terme_id UUID NOT NULL, date TIMESTAMP NOT NULL
);
