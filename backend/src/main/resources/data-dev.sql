MERGE INTO contexte (id, nom, description, type_sous_domaine) KEY (id) VALUES
    ('booking',  'Booking',            'Reservation du cargo',  'SUPPORTING'),
    ('delivery', 'Delivery',           'Acheminement du cargo', 'CORE'),
    ('customer', 'Customer Logistics', 'Logistique client',     'SUPPORTING'),
    ('billing',  'Billing',            'Facturation',           'GENERIC');