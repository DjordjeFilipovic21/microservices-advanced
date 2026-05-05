-- Brisanje postojećih podataka (redosled je bitan zbog stranih ključeva)
DELETE FROM availability_calendar;
DELETE FROM price_tier;
DELETE FROM unit_facilities;
DELETE FROM facility;
DELETE FROM unit;
DELETE FROM address;

-- Resetovanje auto-increment brojača
ALTER TABLE address ALTER COLUMN id RESTART WITH 1;
ALTER TABLE unit ALTER COLUMN id RESTART WITH 1;
ALTER TABLE facility ALTER COLUMN id RESTART WITH 1;
ALTER TABLE price_tier ALTER COLUMN id RESTART WITH 1;
ALTER TABLE availability_calendar ALTER COLUMN id RESTART WITH 1;

-- 1. Ubaci adrese
INSERT INTO address (city, zip_code, street_address) VALUES
                                                         ('Novi Sad', '21000', 'Bulevar Oslobođenja 1'),
                                                         ('Beograd', '11000', 'Knez Mihailova 5'),
                                                         ('Zlatibor', '31310', 'Naselje Čigota bb'),
                                                         ('Kopaonik', '36354', 'Ski centar bb');

-- 2. Ubaci unit-e
INSERT INTO unit (name, unit_type, base_price_per_night, address_id) VALUES
                                                                         ('Brvnara Bor', 'KOLIBA', 100.0, 1),
                                                                         ('Apartman Sunny', 'APARTMAN', 150.0, 2),
                                                                         ('Vila Zlatibor', 'VILA', 200.0, 3),
                                                                         ('Planinska kuća', 'KOLIBA', 120.0, 4);

-- 3. Ubaci facility-je
INSERT INTO facility (name, extra_cost) VALUES
                                            ('Bazen', 50.0),
                                            ('WiFi', 0.0),
                                            ('Sauna', 30.0),
                                            ('Džakuzi', 70.0),
                                            ('Klima', 10.0),
                                            ('Parking', 5.0),
                                            ('Spa centar', 100.0),
                                            ('Teretana', 20.0);

-- 4. Poveži unit-e sa facility-jima - OBRATI PAŽNJU: units_id (sa s) umesto unit_id!
-- Brvnara Bor (id=1) ima: WiFi, Klima, Parking
INSERT INTO unit_facilities (units_id, facilities_id) VALUES
                                                          (1, 2), (1, 5), (1, 6);

-- Apartman Sunny (id=2) ima: WiFi, Klima, Parking, Teretana
INSERT INTO unit_facilities (units_id, facilities_id) VALUES
                                                          (2, 2), (2, 5), (2, 6), (2, 8);

-- Vila Zlatibor (id=3) ima: Bazen, WiFi, Sauna, Džakuzi, Klima, Parking, Spa
INSERT INTO unit_facilities (units_id, facilities_id) VALUES
                                                          (3, 1), (3, 2), (3, 3), (3, 4), (3, 5), (3, 6), (3, 7);

-- Planinska kuća (id=4) ima: WiFi, Klima, Parking
INSERT INTO unit_facilities (units_id, facilities_id) VALUES
                                                          (4, 2), (4, 5), (4, 6);

-- 5. Ubaci price tier-ove (sezonske cene) - OVDE JE unit_id (bez s)!
-- Brvnara Bor (unit_id=1)
INSERT INTO price_tier (name, multiplier, start_date, end_date, unit_id) VALUES
                                                                             ('Letnja sezona', 1.5, '2026-06-01', '2026-08-31', 1),
                                                                             ('Zimska sezona', 1.3, '2026-12-01', '2027-02-28', 1),
                                                                             ('Van sezone', 1.0, '2026-03-01', '2026-05-31', 1),
                                                                             ('Van sezone', 1.0, '2026-09-01', '2026-11-30', 1);

-- Apartman Sunny (unit_id=2)
INSERT INTO price_tier (name, multiplier, start_date, end_date, unit_id) VALUES
                                                                             ('Letnja sezona', 1.4, '2026-06-01', '2026-08-31', 2),
                                                                             ('Zimska sezona', 1.2, '2026-12-01', '2027-02-28', 2),
                                                                             ('Van sezone', 1.0, '2026-03-01', '2026-05-31', 2),
                                                                             ('Van sezone', 1.0, '2026-09-01', '2026-11-30', 2);

-- Vila Zlatibor (unit_id=3)
INSERT INTO price_tier (name, multiplier, start_date, end_date, unit_id) VALUES
                                                                             ('Letnja sezona', 1.6, '2026-06-01', '2026-08-31', 3),
                                                                             ('Zimska sezona', 1.8, '2026-12-01', '2027-03-15', 3),
                                                                             ('Van sezone', 1.2, '2026-04-01', '2026-05-31', 3),
                                                                             ('Van sezone', 1.2, '2026-09-01', '2026-11-30', 3);

-- Planinska kuća (unit_id=4)
INSERT INTO price_tier (name, multiplier, start_date, end_date, unit_id) VALUES
                                                                             ('Letnja sezona', 1.3, '2026-06-01', '2026-08-31', 4),
                                                                             ('Zimska sezona', 1.7, '2026-12-01', '2027-03-01', 4),
                                                                             ('Van sezone', 1.0, '2026-04-01', '2026-05-31', 4),
                                                                             ('Van sezone', 1.0, '2026-09-01', '2026-11-30', 4);

-- 6. Ubaci availability calendar - OVDE JE unit_id (bez s)!
-- Brvnara Bor (unit_id=1)
INSERT INTO availability_calendar (start_date, end_date, reason, unit_id) VALUES
                                                                              ('2026-07-10', '2026-07-20', 'Rezervisano', 1),
                                                                              ('2026-08-01', '2026-08-10', 'Rezervisano', 1),
                                                                              ('2026-12-25', '2026-12-30', 'Rezervisano - Novogodišnji praznici', 1);

-- Apartman Sunny (unit_id=2)
INSERT INTO availability_calendar (start_date, end_date, reason, unit_id) VALUES
                                                                              ('2026-07-05', '2026-07-15', 'Rezervisano', 2),
                                                                              ('2026-08-15', '2026-08-25', 'Rezervisano', 2);

-- Vila Zlatibor (unit_id=3)
INSERT INTO availability_calendar (start_date, end_date, reason, unit_id) VALUES
                                                                              ('2026-07-01', '2026-07-31', 'Rezervisano - ceo jul', 3),
                                                                              ('2026-12-20', '2027-01-10', 'Rezervisano - Novogodišnji praznici', 3);

-- Planinska kuća (unit_id=4)
INSERT INTO availability_calendar (start_date, end_date, reason, unit_id) VALUES
                                                                              ('2026-07-18', '2026-07-25', 'Rezervisano', 4),
                                                                              ('2026-08-05', '2026-08-12', 'Rezervisano', 4);