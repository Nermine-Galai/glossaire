-- Données de test : l'exemple cargo du cours (slides 6 et 7).
-- Tous les termes sont VALIDE avec au moins un exemple, sauf les deux termes
-- du contexte booking, laissés en PROPOSE pour la démo.

INSERT INTO contexte (id, nom, description, type_sous_domaine) VALUES
  ('booking',  'Booking',            'Réservation du cargo',  'SUPPORTING'),
  ('delivery', 'Delivery',           'Acheminement du cargo', 'CORE'),
  ('customer', 'Customer Logistics', 'Logistique client',     'SUPPORTING'),
  ('billing',  'Billing',            'Facturation',           'GENERIC');

-- Les lignes sont d'abord écrites dans une table temporaire, puis réparties
-- dans terme, terme_exemple et terme_synonyme.
CREATE TEMP TABLE donnees (
  contexte_id VARCHAR(50), nom VARCHAR(50), statut VARCHAR(20),
  definition VARCHAR(500), exemple VARCHAR(300), synonyme VARCHAR(50)
);

INSERT INTO donnees VALUES
  -- delivery (CORE)
  ('delivery', 'Cargo', 'VALIDE',
   'Expédition à acheminer de l''origine à la destination.',
   'Le cargo C-102 part de Tunis vers Marseille.', 'Expédition'),
  ('delivery', 'Route Specification', 'VALIDE',
   'Exigences d''acheminement d''un cargo : origine, destination et date limite d''arrivée.',
   'Tunis vers Marseille, arrivée au plus tard le 15 mars.', NULL),
  ('delivery', 'Itinerary', 'VALIDE',
   'Plan de transport choisi pour un cargo, composé d''une suite de legs.',
   'Tunis vers Gênes par navire, puis Gênes vers Marseille par camion.', 'Itinéraire'),
  ('delivery', 'Leg', 'VALIDE',
   'Étape d''un itinéraire entre deux lieux, effectuée par un seul transporteur.',
   'Le leg Tunis vers Gênes à bord du navire Carthage.', 'Étape'),
  ('delivery', 'Handling Step', 'VALIDE',
   'Opération de manutention réalisée sur un cargo pendant son acheminement.',
   'Le chargement du cargo C-102 au port de Radès.', 'Manutention'),

  -- customer (SUPPORTING)
  ('customer', 'Customer', 'VALIDE',
   'Personne ou entreprise qui confie un cargo et suit son acheminement.',
   'La société Olivex confie dix palettes d''huile d''olive.', 'Client'),
  ('customer', 'Customer Agreement', 'VALIDE',
   'Accord conclu avec un client qui fixe les conditions du service de transport.',
   'L''accord 2027 d''Olivex prévoit une livraison en moins de dix jours.', 'Contrat client'),
  ('customer', 'Requirement', 'VALIDE',
   'Besoin exprimé par le client que le transport doit respecter.',
   'Le cargo doit rester à moins de 18 degrés pendant tout le trajet.', 'Exigence'),
  ('customer', 'Cargo', 'VALIDE',
   'Objet que le client suit, du dépôt de sa marchandise jusqu''à sa réception.',
   'Olivex consulte en ligne la position de son cargo C-102.', NULL),

  -- billing (GENERIC)
  ('billing', 'Invoice', 'VALIDE',
   'Document qui réclame au client le paiement d''un service de transport.',
   'La facture F-2027-018 pour le transport du cargo C-102.', 'Facture'),
  ('billing', 'Pricing Model', 'VALIDE',
   'Règles utilisées pour calculer le prix d''un transport.',
   'Un prix au kilogramme, majoré de vingt pour cent en livraison express.', 'Modèle de tarification'),
  ('billing', 'Money', 'VALIDE',
   'Montant exprimé dans une devise donnée.',
   '1 250 dinars tunisiens.', 'Montant'),
  ('billing', 'Currency', 'VALIDE',
   'Devise dans laquelle un montant est exprimé.',
   'Le dinar tunisien (TND) ou l''euro (EUR).', 'Devise'),
  ('billing', 'Cargo', 'VALIDE',
   'Objet facturable : ce que l''on facture au client pour un transport.',
   'Le cargo C-102 est facturé 1 250 dinars.', NULL),

  -- booking (SUPPORTING) : laissés en PROPOSE pour la démo
  ('booking', 'Booking Agent', 'PROPOSE',
   'Personne qui enregistre la réservation d''un cargo pour un client.',
   'L''agent Sami enregistre la réservation du cargo C-102.', 'Agent de réservation'),
  ('booking', 'Cargo Booked', 'PROPOSE',
   'Fait métier : la réservation d''un cargo vient d''être enregistrée.',
   'Le cargo C-102 est réservé le 10 janvier pour un départ de Tunis.', NULL);

INSERT INTO terme (id, nom, definition, contexte_id, statut, date_creation, date_modification)
  SELECT gen_random_uuid(), nom, definition, contexte_id, statut,
         now() - INTERVAL '2 days',
         CASE WHEN statut = 'VALIDE' THEN now() - INTERVAL '1 day' ELSE now() - INTERVAL '2 days' END
  FROM donnees;

INSERT INTO terme_exemple (terme_id, texte)
  SELECT t.id, d.exemple
  FROM donnees d JOIN terme t ON t.nom = d.nom AND t.contexte_id = d.contexte_id;

INSERT INTO terme_synonyme (terme_id, texte)
  SELECT t.id, d.synonyme
  FROM donnees d JOIN terme t ON t.nom = d.nom AND t.contexte_id = d.contexte_id
  WHERE d.synonyme IS NOT NULL;

-- Le journal des événements raconte la même histoire que les statuts :
-- chaque terme a été proposé, puis les termes VALIDE ont été validés.
INSERT INTO evenement_domaine (id, type, terme_id, date)
  SELECT gen_random_uuid(), 'TermePropose', id, date_creation FROM terme;
INSERT INTO evenement_domaine (id, type, terme_id, date)
  SELECT gen_random_uuid(), 'TermeValide', id, date_modification FROM terme WHERE statut = 'VALIDE';

DROP TABLE donnees;
