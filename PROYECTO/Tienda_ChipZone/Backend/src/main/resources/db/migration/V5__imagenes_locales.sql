-- Fotos de producto servidas por el backend en /img/productos/ (src/main/resources/static).
-- 1) Las rutas /images/... del catalogo inicial no existen: se eliminan.
DELETE FROM producto_imagenes WHERE url LIKE '/images/%';

-- 2) Los productos con fotos propias pasan a usar solo esas fotos.

-- ROG Strix B550-F
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'ROG Strix B550-F');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-rog-strix-b550-f.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-rog-strix-b550-f.png' AS url) f ON 1 = 1
WHERE p.nombre = 'ROG Strix B550-F';

-- Ryzen 7 5800X3D
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Ryzen 7 5800X3D');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-procesador-amd-ryzen-7-5800x3d.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-procesador-amd-ryzen-7-5800x3d.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Ryzen 7 5800X3D';

-- Teclado Vigor GK30
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Teclado Vigor GK30');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-teclado-mecanico-msi-vigor-gk30.webp' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-teclado-mecanico-msi-vigor-gk30.webp' AS url) f ON 1 = 1
WHERE p.nombre = 'Teclado Vigor GK30';

-- Monitor TUF 27" 170Hz
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Monitor TUF 27" 170Hz');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-monitor-asus-tuf-gaming-27-170hz.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-monitor-asus-tuf-gaming-27-170hz.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Monitor TUF 27" 170Hz';

-- Fuente 750W Gold
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Fuente 750W Gold');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-fuente-de-poder-msi-750w-gold.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-fuente-de-poder-msi-750w-gold.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Fuente 750W Gold';

-- Silla ROG Chariot
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Silla ROG Chariot');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-silla-gamer-asus-rog-chariot.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-silla-gamer-asus-rog-chariot.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Silla ROG Chariot';

-- Cooler Líquido MAG 240
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Cooler Líquido MAG 240');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-refrigeracion-liquida-msi-mag-240.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-refrigeracion-liquida-msi-mag-240.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Cooler Líquido MAG 240';

-- Laptop Academic
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Laptop Academic');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-laptop-lenovo-v15-g6-itn-15-6.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-laptop-lenovo-v15-g6-itn-15-6.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Laptop Academic';

-- Audífonos Aura
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Audífonos Aura');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-audifonos-bluetooth-true-wireless-jbl.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-audifonos-bluetooth-true-wireless-jbl.png' AS url UNION ALL SELECT 2 AS orden, '/img/productos/3-audifonos-bluetooth-true-wireless-jbl.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Audífonos Aura';

-- Gabinete Cristal
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Gabinete Cristal');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-gabinete-antryx-xtreme-nc-253.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-gabinete-antryx-xtreme-nc-253.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Gabinete Cristal';

-- DJI Osmo Action 6
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'DJI Osmo Action 6');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-camara-de-accion-dji-osmo-action-6.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-camara-de-accion-dji-osmo-action-6.png' AS url UNION ALL SELECT 2 AS orden, '/img/productos/3-camara-de-accion-dji-osmo-action-6.png' AS url) f ON 1 = 1
WHERE p.nombre = 'DJI Osmo Action 6';

-- Mac mini M6 16GB 256GB
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Mac mini M6 16GB 256GB');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-computadora-de-escritorio-mac-mini.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-computadora-de-escritorio-mac-mini.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Mac mini M6 16GB 256GB';

-- EcoFlow RIVER 2 256Wh
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'EcoFlow RIVER 2 256Wh');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-estacion-de-energia-ecoflow-2.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-estacion-de-energia-ecoflow-2.png' AS url) f ON 1 = 1
WHERE p.nombre = 'EcoFlow RIVER 2 256Wh';

-- ASUS ROG XREAL R1
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'ASUS ROG XREAL R1');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-lentes-de-realidad-aumentada-gaming-asus-rog.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-lentes-de-realidad-aumentada-gaming-asus-rog.png' AS url) f ON 1 = 1
WHERE p.nombre = 'ASUS ROG XREAL R1';

-- Panel de luz Roadtrip 10"
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Panel de luz Roadtrip 10"');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-panel-de-luz-roadtrip-10-240.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-panel-de-luz-roadtrip-10-240.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Panel de luz Roadtrip 10"';

-- Echo Dot 5ta Gen
DELETE FROM producto_imagenes WHERE producto_id = (SELECT id FROM productos WHERE nombre = 'Echo Dot 5ta Gen');
INSERT INTO producto_imagenes (producto_id, orden, url)
SELECT p.id, f.orden, f.url FROM productos p
JOIN (SELECT 0 AS orden, '/img/productos/1-parlante-inteligente-amazon-alexa-echo-dot.png' AS url UNION ALL SELECT 1 AS orden, '/img/productos/2-parlante-inteligente-amazon-alexa-echo-dot.png' AS url) f ON 1 = 1
WHERE p.nombre = 'Echo Dot 5ta Gen';
