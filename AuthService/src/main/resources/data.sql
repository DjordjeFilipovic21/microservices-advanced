-- Brisanje postojećih podataka
SET FOREIGN_KEY_CHECKS=0;
DELETE FROM user_roles;
DELETE FROM users;
DELETE FROM roles;
SET FOREIGN_KEY_CHECKS=1;

-- Resetovanje auto-increment brojača
ALTER TABLE roles AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;

-- Insertovanje 5 rolova
INSERT INTO roles (id, role) VALUES (1, 'ROLE_ADMIN');
INSERT INTO roles (id, role) VALUES (2, 'ROLE_GUEST');
INSERT INTO roles (id, role) VALUES (3, 'ROLE_GUIDE');
INSERT INTO roles (id, role) VALUES (4, 'ROLE_HOST');
INSERT INTO roles (id, role) VALUES (5, 'ROLE_SUPPORT');

-- Insertovanje test korisnika
-- Napomena: User entitet nema polja za email i password, samo username i apiKey!
INSERT INTO users (id, username, api_key)
VALUES (1, 'admin', 'RAF-ADMIN-1744320000-abc123def456-admin');

INSERT INTO users (id, username, api_key)
VALUES (2, 'guest1', 'RAF-GUEST-1744320000-ghi789jkl012-guest');

INSERT INTO users (id, username, api_key)
VALUES (3, 'guide1', 'RAF-GUIDE-1744320000-mno345pqr678-guide');

-- Dodela uloga korisnicima (user_roles)
-- Admin ima ADMIN ulogu
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);

-- Guest ima GUEST ulogu
INSERT INTO user_roles (user_id, role_id) VALUES (2, 2);

-- Guide ima GUIDE ulogu
INSERT INTO user_roles (user_id, role_id) VALUES (3, 3);

-- Admin ima i HOST i SUPPORT ulogu (više uloga)
INSERT INTO user_roles (user_id, role_id) VALUES (1, 4);  -- admin kao HOST
INSERT INTO user_roles (user_id, role_id) VALUES (1, 5);  -- admin kao SUPPORT

-- Resetovanje sekvenci na sledecu slobodnu vrednost
ALTER TABLE roles AUTO_INCREMENT = 6;
ALTER TABLE users AUTO_INCREMENT = 4;