-- Run manually against the local development database after the application creates the tables.
BEGIN;

INSERT INTO e1_businesses (is_active, id, brand, description)
VALUES
    (true, gen_random_uuid(), 'ISTAD', 'Advanced IT Institute'),
    (true, gen_random_uuid(), 'CHHAYA co, ltd', 'Advanced IT Solution'),
    (true, gen_random_uuid(), 'Dev Mart', 'No mart for non-developers')
ON CONFLICT (brand) DO NOTHING;

INSERT INTO e1_products (is_available, price, quantity, business_id, id, sku_code, name, description)
SELECT true, seed.price, 10, business.id, gen_random_uuid(), seed.sku_code, seed.name, seed.description
FROM e1_businesses AS business
CROSS JOIN (VALUES
    (5000, 'COF-ICE-SMA', 'Coffee Ice Latte', 'Size: Small'),
    (4500, 'COF-ICE-MED', 'Coffee Ice Latte', 'Size: Medium'),
    (7000, 'MAC-ICE-SMA', 'Macha Ice Latte', 'Size: Large')
) AS seed (price, sku_code, name, description)
WHERE business.brand = 'ISTAD'
ON CONFLICT (sku_code) DO NOTHING;

INSERT INTO e1_users (id, username, full_name, password)
VALUES (gen_random_uuid(), 'customer', 'Customer 01', 'qwer')
ON CONFLICT (username) DO NOTHING;

COMMIT;

SELECT * FROM e1_businesses;
SELECT * FROM e1_products;
SELECT id, username, full_name FROM e1_users;
SELECT COUNT(*) FROM e1_users;
