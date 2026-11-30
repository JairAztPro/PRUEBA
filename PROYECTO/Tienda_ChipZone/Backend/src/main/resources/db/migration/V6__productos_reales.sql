-- Convierte 35 productos de ejemplo del catalogo inicial en modelos reales
-- (nombre, marca, precio, descripcion, etiquetas, especificaciones y fotos)
-- y cambia la marca del producto 3 a Kingston. No cambia categoria ni stock.
-- Precios referenciales en soles (noviembre 2026).

-- 3. FURY Impact DDR4 16GB
UPDATE productos SET nombre = 'FURY Impact DDR4 16GB', nombre_completo = 'Kingston FURY Impact DDR4-3200 16 GB SO-DIMM (KF432S20IB/16)', marca = 'kingston',
    precio = 459, descuento = NULL,
    resumen = 'Memoria SO-DIMM DDR4 de 16 GB a 3200 MT/s para laptops y mini PC.',
    descripcion = 'La Kingston FURY Impact DDR4 mejora el rendimiento de laptops y equipos compactos con instalación Plug and Play y perfil Intel XMP. Funciona a 3200 MT/s con solo 1,2 V.'
WHERE id = 3;
DELETE FROM producto_etiquetas WHERE producto_id = 3;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (3, 0, 'RAM'), (3, 1, 'DDR4'), (3, 2, 'Laptop');
DELETE FROM producto_especificaciones WHERE producto_id = 3;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (3, 0, 'Capacidad', '16 GB'),
    (3, 1, 'Tipo', 'DDR4 SO-DIMM 260 pines'),
    (3, 2, 'Velocidad', '3200 MT/s'),
    (3, 3, 'Latencia', 'CL20'),
    (3, 4, 'Voltaje', '1.2 V');

-- 10. Zenbook 14 OLED
UPDATE productos SET nombre = 'Zenbook 14 OLED', nombre_completo = 'ASUS Zenbook 14 OLED UX3405CA, Intel Core Ultra 7 255H', marca = 'asus',
    precio = 6099, descuento = 25,
    resumen = 'Ultraportátil OLED de 14" con Intel Core Ultra 7 y Wi-Fi 7 para trabajo y estudio.',
    descripcion = 'El Zenbook 14 OLED combina una pantalla OLED táctil de 14" con un procesador Intel Core Ultra 7 Serie 2 con NPU para IA. Es delgado, ligero y con chasis de aluminio, pensado para profesionales y estudiantes que se mueven todo el día.'
WHERE id = 10;
DELETE FROM producto_etiquetas WHERE producto_id = 10;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (10, 0, 'OLED'), (10, 1, 'Ultraligera'), (10, 2, 'IA'), (10, 3, 'Oficina');
DELETE FROM producto_especificaciones WHERE producto_id = 10;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (10, 0, 'Procesador', 'Intel Core Ultra 7 255H (16 núcleos, hasta 5.1 GHz)'),
    (10, 1, 'Memoria', '16 GB LPDDR5X'),
    (10, 2, 'Almacenamiento', 'SSD 1 TB PCIe 4.0'),
    (10, 3, 'Pantalla', '14" WUXGA 1920x1200 OLED táctil'),
    (10, 4, 'Gráficos', 'Intel Arc'),
    (10, 5, 'Conectividad', 'Wi-Fi 7, Bluetooth 5.4');
DELETE FROM producto_imagenes WHERE producto_id = 10;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (10, 0, '/img/productos/1-asus-zenbook-14-oled.webp');

-- 11. Prestige 13 AI+ Evo
UPDATE productos SET nombre = 'Prestige 13 AI+ Evo', nombre_completo = 'MSI Prestige 13 AI+ Evo A2VMG, Intel Core Ultra 7 258V', marca = 'msi',
    precio = 4999, descuento = NULL,
    resumen = 'Ultrabook de 0,99 kg con pantalla OLED 2.8K, Core Ultra 7 y 32 GB de RAM.',
    descripcion = 'El Prestige 13 AI+ Evo pesa menos de un kilo gracias a su chasis de magnesio-aluminio. Integra un Intel Core Ultra 7 258V con NPU para IA y una pantalla OLED 2.8K de 13,3", ideal para viajar y para productividad.'
WHERE id = 11;
DELETE FROM producto_etiquetas WHERE producto_id = 11;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (11, 0, 'Ultraligera'), (11, 1, 'OLED'), (11, 2, 'Copilot+ PC'), (11, 3, 'Negocios');
DELETE FROM producto_especificaciones WHERE producto_id = 11;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (11, 0, 'Procesador', 'Intel Core Ultra 7 258V (8 núcleos, hasta 4.8 GHz)'),
    (11, 1, 'Memoria', '32 GB LPDDR5X-8533'),
    (11, 2, 'Almacenamiento', 'SSD 1 TB PCIe 4.0'),
    (11, 3, 'Pantalla', '13.3" OLED 2880x1800'),
    (11, 4, 'Peso', '0.99 kg'),
    (11, 5, 'Puertos', '2 Thunderbolt 4, USB-A, HDMI');
DELETE FROM producto_imagenes WHERE producto_id = 11;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (11, 0, '/img/productos/1-msi-prestige-13-ai-evo.webp');

-- 12. ROG Strix G16 (2025)
UPDATE productos SET nombre = 'ROG Strix G16 (2025)', nombre_completo = 'ASUS ROG Strix G16 G615JMR, Intel Core i7-14650HX + RTX 5060', marca = 'asus',
    precio = 8099, descuento = 11,
    resumen = 'Laptop gamer de 16" con RTX 5060, i7 de 14.a gen y pantalla de 165 Hz.',
    descripcion = 'La ROG Strix G16 2025 está hecha para jugar a alta tasa de refresco, con refrigeración de cámara de vapor y tres ventiladores. Su iluminación RGB y diseño agresivo la convierten en la laptop gaming principal de la línea ROG.'
WHERE id = 12;
DELETE FROM producto_etiquetas WHERE producto_id = 12;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (12, 0, 'Gaming'), (12, 1, 'RTX 50'), (12, 2, '165 Hz'), (12, 3, 'ROG');
DELETE FROM producto_especificaciones WHERE producto_id = 12;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (12, 0, 'Procesador', 'Intel Core i7-14650HX'),
    (12, 1, 'Gráficos', 'NVIDIA GeForce RTX 5060 Laptop 8 GB'),
    (12, 2, 'Memoria', '16 GB DDR5'),
    (12, 3, 'Almacenamiento', 'SSD 512 GB'),
    (12, 4, 'Pantalla', '16" FHD+ 1920x1200 165 Hz');
DELETE FROM producto_imagenes WHERE producto_id = 12;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (12, 0, '/img/productos/1-asus-rog-strix-g16.webp');

-- 14. Titan 18 HX AI
UPDATE productos SET nombre = 'Titan 18 HX AI', nombre_completo = 'MSI Titan 18 HX AI A2XWJG, Intel Core Ultra 9 285HX + RTX 5090', marca = 'msi',
    precio = 34990, descuento = 14,
    resumen = 'Laptop de 18" Mini LED 4K con RTX 5090 de 24 GB y 64 GB de RAM.',
    descripcion = 'El Titan 18 HX AI es el buque insignia de MSI: pantalla Mini LED 4K de 18" con 1000 nits, Core Ultra 9 285HX y RTX 5090. Sirve igual para jugar al máximo que como estación de trabajo móvil para render e IA.'
WHERE id = 14;
DELETE FROM producto_etiquetas WHERE producto_id = 14;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (14, 0, 'Workstation'), (14, 1, 'RTX 5090'), (14, 2, 'Mini LED'), (14, 3, '18 pulgadas');
DELETE FROM producto_especificaciones WHERE producto_id = 14;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (14, 0, 'Procesador', 'Intel Core Ultra 9 285HX (24 núcleos, hasta 5.5 GHz)'),
    (14, 1, 'Gráficos', 'NVIDIA GeForce RTX 5090 Laptop 24 GB GDDR7'),
    (14, 2, 'Memoria', '64 GB DDR5-6400'),
    (14, 3, 'Almacenamiento', '4 TB (2 x 2 TB)'),
    (14, 4, 'Pantalla', '18" 4K UHD+ Mini LED 120 Hz, 1000 nits'),
    (14, 5, 'Sistema', 'Windows 11 Pro');
DELETE FROM producto_imagenes WHERE producto_id = 14;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (14, 0, '/img/productos/1-msi-titan-18-hx-ai.webp');

-- 15. Stealth 16 AI Studio
UPDATE productos SET nombre = 'Stealth 16 AI Studio', nombre_completo = 'MSI Stealth 16 AI Studio A1VFG, Intel Core Ultra 7 155H + RTX 4060', marca = 'msi',
    precio = 10499, descuento = NULL,
    resumen = 'Laptop delgada de 16" QHD+ 240 Hz con RTX 4060 y 32 GB de RAM para gaming y creación.',
    descripcion = 'La Stealth 16 AI Studio combina un diseño fino y sobrio de magnesio-aluminio con potencia para jugar y crear contenido. Su pantalla QHD+ de 240 Hz y la RTX 4060 la vuelven versátil entre la oficina y el juego.'
WHERE id = 15;
DELETE FROM producto_etiquetas WHERE producto_id = 15;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (15, 0, 'Premium'), (15, 1, 'Delgada'), (15, 2, 'Gaming'), (15, 3, 'Creadores');
DELETE FROM producto_especificaciones WHERE producto_id = 15;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (15, 0, 'Procesador', 'Intel Core Ultra 7 155H (16 núcleos)'),
    (15, 1, 'Gráficos', 'NVIDIA GeForce RTX 4060 8 GB GDDR6'),
    (15, 2, 'Memoria', '32 GB DDR5-5600'),
    (15, 3, 'Almacenamiento', 'SSD 1 TB'),
    (15, 4, 'Pantalla', '16" QHD+ 2560x1600 240 Hz');
DELETE FROM producto_imagenes WHERE producto_id = 15;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (15, 0, '/img/productos/1-msi-stealth-16-ai-studio.webp');

-- 16. Vivobook 14 Flip
UPDATE productos SET nombre = 'Vivobook 14 Flip', nombre_completo = 'ASUS Vivobook 14 Flip TP3407SA, Intel Core Ultra 7 256V', marca = 'asus',
    precio = 4399, descuento = NULL,
    resumen = 'Convertible 2 en 1 de 14" OLED táctil con Core Ultra 7 y bisagra de 360°.',
    descripcion = 'El Vivobook 14 Flip gira 360° para usarse como laptop, tienda o tablet, con pantalla OLED táctil. Su procesador Intel Core Ultra 7 256V con NPU ofrece buena autonomía y funciones de IA.'
WHERE id = 16;
DELETE FROM producto_etiquetas WHERE producto_id = 16;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (16, 0, '2 en 1'), (16, 1, 'Táctil'), (16, 2, 'OLED'), (16, 3, 'Estudiantes');
DELETE FROM producto_especificaciones WHERE producto_id = 16;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (16, 0, 'Procesador', 'Intel Core Ultra 7 256V'),
    (16, 1, 'Gráficos', 'Intel Arc 140V'),
    (16, 2, 'Memoria', '16 GB'),
    (16, 3, 'Almacenamiento', 'SSD 1 TB'),
    (16, 4, 'Pantalla', '14" WUXGA OLED táctil'),
    (16, 5, 'Peso', '1.57 kg');
DELETE FROM producto_imagenes WHERE producto_id = 16;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (16, 0, '/img/productos/1-asus-vivobook-14-flip.webp');

-- 17. Cyborg 15 RTX 5060
UPDATE productos SET nombre = 'Cyborg 15 RTX 5060', nombre_completo = 'MSI Cyborg 15 B13WFKG, Intel Core i7-13620H + RTX 5060', marca = 'msi',
    precio = 6349, descuento = 4,
    resumen = 'Laptop gamer de 15,6" con RTX 5060 y pantalla de 144 Hz, de estilo translúcido.',
    descripcion = 'La Cyborg 15 lleva una estética futurista con detalles translúcidos y un hardware equilibrado para jugar en 1080p. Su RTX 5060 y sus 16 GB de DDR5 también la hacen apta para estudiar y crear contenido.'
WHERE id = 17;
DELETE FROM producto_etiquetas WHERE producto_id = 17;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (17, 0, 'Gaming'), (17, 1, 'Translúcida'), (17, 2, 'RTX 50'), (17, 3, '144 Hz');
DELETE FROM producto_especificaciones WHERE producto_id = 17;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (17, 0, 'Procesador', 'Intel Core i7-13620H (10 núcleos)'),
    (17, 1, 'Gráficos', 'NVIDIA GeForce RTX 5060 8 GB'),
    (17, 2, 'Memoria', '16 GB DDR5'),
    (17, 3, 'Almacenamiento', 'SSD 512 GB NVMe'),
    (17, 4, 'Pantalla', '15.6" FHD 144 Hz'),
    (17, 5, 'Sistema', 'Windows 11 Home');
DELETE FROM producto_imagenes WHERE producto_id = 17;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (17, 0, '/img/productos/1-msi-cyborg-15.webp');

-- 18. ProArt P16 OLED 4K
UPDATE productos SET nombre = 'ProArt P16 OLED 4K', nombre_completo = 'ASUS ProArt P16 H7606WP, AMD Ryzen AI 9 HX 370 + RTX 5070', marca = 'asus',
    precio = 11799, descuento = NULL,
    resumen = 'Laptop para creadores de 16" 4K OLED táctil con Ryzen AI 9 y RTX 5070.',
    descripcion = 'La ProArt P16 está pensada para edición de foto y video: pantalla OLED 4K táctil de 16", procesador con NPU de 50 TOPS y RTX 5070. Mide 14,9 mm de grosor y pesa 1,85 kg.'
WHERE id = 18;
DELETE FROM producto_etiquetas WHERE producto_id = 18;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (18, 0, 'Creadores'), (18, 1, '4K OLED'), (18, 2, 'NVIDIA Studio'), (18, 3, 'IA');
DELETE FROM producto_especificaciones WHERE producto_id = 18;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (18, 0, 'Procesador', 'AMD Ryzen AI 9 HX 370 (12 núcleos, NPU 50 TOPS)'),
    (18, 1, 'Gráficos', 'NVIDIA GeForce RTX 5070 Laptop'),
    (18, 2, 'Memoria', '64 GB LPDDR5X'),
    (18, 3, 'Almacenamiento', 'SSD 1 TB PCIe 4.0'),
    (18, 4, 'Pantalla', '16" 4K 3840x2160 OLED táctil'),
    (18, 5, 'Peso y grosor', '1.85 kg / 14.9 mm');
DELETE FROM producto_imagenes WHERE producto_id = 18;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (18, 0, '/img/productos/1-asus-proart-p16.webp');

-- 19. Modern 15 H B13M
UPDATE productos SET nombre = 'Modern 15 H B13M', nombre_completo = 'MSI Modern 15 H B13M, Intel Core i9-13900H', marca = 'msi',
    precio = 5490, descuento = 3,
    resumen = 'Laptop de productividad de 15,6" FHD con Core i9, 32 GB de RAM y 1 TB SSD.',
    descripcion = 'La Modern 15 H es una laptop sobria para oficina y estudios, con un procesador potente y bastante RAM para multitarea. Ofrece puertos USB-A, USB-C y HDMI para conectar todo sin adaptadores.'
WHERE id = 19;
DELETE FROM producto_etiquetas WHERE producto_id = 19;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (19, 0, 'Oficina'), (19, 1, 'Productividad'), (19, 2, 'Conectividad');
DELETE FROM producto_especificaciones WHERE producto_id = 19;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (19, 0, 'Procesador', 'Intel Core i9-13900H (14 núcleos, hasta 5.4 GHz)'),
    (19, 1, 'Gráficos', 'Intel Iris Xe'),
    (19, 2, 'Memoria', '32 GB DDR4-3200'),
    (19, 3, 'Almacenamiento', 'SSD 1 TB NVMe'),
    (19, 4, 'Pantalla', '15.6" FHD IPS'),
    (19, 5, 'Teclado', 'Retroiluminado');
DELETE FROM producto_imagenes WHERE producto_id = 19;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (19, 0, '/img/productos/1-msi-modern-15-h.webp');

-- 20. ROG Phone 9
UPDATE productos SET nombre = 'ROG Phone 9', nombre_completo = 'ASUS ROG Phone 9 12 GB / 256 GB', marca = 'asus',
    precio = 3999, descuento = NULL,
    resumen = 'Smartphone gamer con Snapdragon 8 Elite, pantalla AMOLED de hasta 185 Hz y batería de 5800 mAh.',
    descripcion = 'El ROG Phone 9 comparte con el 9 Pro el chip Snapdragon 8 Elite y la pantalla AMOLED LTPO de 6,78", que llega a 185 Hz en Game Genie. Su batería de 5800 mAh y la certificación IP68 lo hacen apto para juegos exigentes y uso diario.'
WHERE id = 20;
DELETE FROM producto_etiquetas WHERE producto_id = 20;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (20, 0, 'Gaming'), (20, 1, '185 Hz'), (20, 2, '5G'), (20, 3, 'IP68');
DELETE FROM producto_especificaciones WHERE producto_id = 20;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (20, 0, 'Procesador', 'Qualcomm Snapdragon 8 Elite'),
    (20, 1, 'Pantalla', '6.78" AMOLED LTPO FHD+, hasta 185 Hz'),
    (20, 2, 'Memoria', '12 GB LPDDR5X / 256 GB UFS 4.0'),
    (20, 3, 'Batería', '5800 mAh'),
    (20, 4, 'Peso', '227 g'),
    (20, 5, 'Resistencia', 'IP68');
DELETE FROM producto_imagenes WHERE producto_id = 20;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (20, 0, '/img/productos/1-asus-rog-phone-9.webp');

-- 21. Redmi Note 14 Pro+ 5G
UPDATE productos SET nombre = 'Redmi Note 14 Pro+ 5G', nombre_completo = 'Xiaomi Redmi Note 14 Pro+ 5G', marca = 'xiaomi',
    precio = 1699, descuento = NULL,
    resumen = 'Gama media alta con carga HyperCharge de 120 W, cámara de 200 MP e IP68.',
    descripcion = 'El Redmi Note 14 Pro+ 5G destaca por su carga HyperCharge de 120 W y su batería de 5110 mAh. Suma una pantalla AMOLED 1.5K de 120 Hz, cámara principal de 200 MP con OIS y resistencia IP68.'
WHERE id = 21;
DELETE FROM producto_etiquetas WHERE producto_id = 21;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (21, 0, 'Carga rápida'), (21, 1, '5G'), (21, 2, '200 MP'), (21, 3, 'IP68');
DELETE FROM producto_especificaciones WHERE producto_id = 21;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (21, 0, 'Procesador', 'Qualcomm Snapdragon 7s Gen 3'),
    (21, 1, 'Pantalla', '6.67" AMOLED 1.5K, hasta 120 Hz'),
    (21, 2, 'Cámara principal', '200 MP con OIS'),
    (21, 3, 'Batería', '5110 mAh'),
    (21, 4, 'Carga', 'HyperCharge 120 W'),
    (21, 5, 'Resistencia', 'IP68');
DELETE FROM producto_imagenes WHERE producto_id = 21;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (21, 0, '/img/productos/1-xiaomi-redmi-note-14-pro-plus.webp');

-- 22. Galaxy S25 Ultra
UPDATE productos SET nombre = 'Galaxy S25 Ultra', nombre_completo = 'Samsung Galaxy S25 Ultra 256 GB', marca = 'samsung',
    precio = 3499, descuento = NULL,
    resumen = 'Gama alta con marco de titanio, S Pen, pantalla de 6,9" QHD+ y Snapdragon 8 Elite.',
    descripcion = 'El Galaxy S25 Ultra es el buque insignia de Samsung: marco de titanio, S Pen integrado y pantalla de 6,9". Lo impulsa el Snapdragon 8 Elite for Galaxy, con 7 actualizaciones de sistema operativo.'
WHERE id = 22;
DELETE FROM producto_etiquetas WHERE producto_id = 22;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (22, 0, 'Titanio'), (22, 1, 'S Pen'), (22, 2, 'Gama alta'), (22, 3, 'IA');
DELETE FROM producto_especificaciones WHERE producto_id = 22;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (22, 0, 'Pantalla', '6.9" 1440x3120'),
    (22, 1, 'Procesador', 'Snapdragon 8 Elite for Galaxy'),
    (22, 2, 'Memoria', '12 GB / 256 GB'),
    (22, 3, 'Batería', '5000 mAh'),
    (22, 4, 'Peso y grosor', '218 g / 8.2 mm'),
    (22, 5, 'Soporte', '7 actualizaciones de sistema');
DELETE FROM producto_imagenes WHERE producto_id = 22;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (22, 0, '/img/productos/1-samsung-galaxy-s25-ultra.webp');

-- 23. Galaxy A56 5G
UPDATE productos SET nombre = 'Galaxy A56 5G', nombre_completo = 'Samsung Galaxy A56 5G', marca = 'samsung',
    precio = 1599, descuento = NULL,
    resumen = 'Gama media 5G con pantalla Super AMOLED de 120 Hz y carga de 45 W.',
    descripcion = 'El Galaxy A56 5G ofrece conectividad 5G, pantalla Super AMOLED de 6,7" a 120 Hz y 6 actualizaciones de sistema. Su batería de 5000 mAh con carga de 45 W y su cámara de 50 MP con OIS lo hacen muy equilibrado.'
WHERE id = 23;
DELETE FROM producto_etiquetas WHERE producto_id = 23;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (23, 0, '5G'), (23, 1, 'Gama media'), (23, 2, 'AMOLED');
DELETE FROM producto_especificaciones WHERE producto_id = 23;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (23, 0, 'Procesador', 'Samsung Exynos 1580 (4 nm)'),
    (23, 1, 'Pantalla', '6.7" Super AMOLED FHD+, 120 Hz'),
    (23, 2, 'Cámara principal', '50 MP con OIS'),
    (23, 3, 'Batería', '5000 mAh'),
    (23, 4, 'Carga', '45 W'),
    (23, 5, 'Peso', '198 g');
DELETE FROM producto_imagenes WHERE producto_id = 23;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (23, 0, '/img/productos/1-samsung-galaxy-a56.webp');

-- 24. ROG Phone 9 FE
UPDATE productos SET nombre = 'ROG Phone 9 FE', nombre_completo = 'ASUS ROG Phone 9 FE 16 GB / 256 GB', marca = 'asus',
    precio = 3999, descuento = 17,
    resumen = 'Versión más accesible del ROG Phone 9, con Snapdragon 8 Gen 3 y batería de 5500 mAh.',
    descripcion = 'El ROG Phone 9 FE lleva la experiencia ROG a un precio menor, con el chip Snapdragon 8 Gen 3 y la misma pantalla AMOLED de 6,78" de la serie. Su batería de 5500 mAh aguanta juegos exigentes, video y streaming.'
WHERE id = 24;
DELETE FROM producto_etiquetas WHERE producto_id = 24;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (24, 0, 'Gaming'), (24, 1, 'Multimedia'), (24, 2, '5G');
DELETE FROM producto_especificaciones WHERE producto_id = 24;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (24, 0, 'Procesador', 'Qualcomm Snapdragon 8 Gen 3'),
    (24, 1, 'Pantalla', '6.78" AMOLED LTPO FHD+, hasta 185 Hz'),
    (24, 2, 'Memoria', '16 GB LPDDR5X / 256 GB UFS 4.0'),
    (24, 3, 'Batería', '5500 mAh, carga 65 W'),
    (24, 4, 'Peso', '225 g'),
    (24, 5, 'Resistencia', 'IP68');
DELETE FROM producto_imagenes WHERE producto_id = 24;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (24, 0, '/img/productos/1-asus-rog-phone-9-fe.webp');

-- 25. Zenfone 12 Ultra
UPDATE productos SET nombre = 'Zenfone 12 Ultra', nombre_completo = 'ASUS Zenfone 12 Ultra 16 GB / 512 GB', marca = 'asus',
    precio = 4199, descuento = NULL,
    resumen = 'Gama alta con Snapdragon 8 Elite, pantalla de 144 Hz y cámara con estabilización gimbal.',
    descripcion = 'El Zenfone 12 Ultra ofrece una pantalla AMOLED LTPO de 6,78" a 144 Hz muy fluida, junto al chip Snapdragon 8 Elite y funciones de IA en el dispositivo. Su cámara principal de 50 MP con estabilización gimbal se acompaña de un teleobjetivo 3x.'
WHERE id = 25;
DELETE FROM producto_etiquetas WHERE producto_id = 25;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (25, 0, 'Fluido'), (25, 1, 'IA'), (25, 2, 'Gama alta'), (25, 3, '144 Hz');
DELETE FROM producto_especificaciones WHERE producto_id = 25;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (25, 0, 'Pantalla', '6.78" AMOLED LTPO FHD+ 144 Hz'),
    (25, 1, 'Procesador', 'Qualcomm Snapdragon 8 Elite'),
    (25, 2, 'Memoria', '16 GB / 512 GB'),
    (25, 3, 'Cámaras', '50 MP OIS + 13 MP UW + 32 MP tele 3x'),
    (25, 4, 'Batería', '5500 mAh, carga 65 W'),
    (25, 5, 'Peso', '220 g');
DELETE FROM producto_imagenes WHERE producto_id = 25;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (25, 0, '/img/productos/1-asus-zenfone-12-ultra.webp');

-- 26. ROG Phone 9 Pro
UPDATE productos SET nombre = 'ROG Phone 9 Pro', nombre_completo = 'ASUS ROG Phone 9 Pro 16 GB / 512 GB', marca = 'asus',
    precio = 5039, descuento = 7,
    resumen = 'El celular gamer más potente de ASUS: Snapdragon 8 Elite, 185 Hz y 16 GB de RAM.',
    descripcion = 'El ROG Phone 9 Pro está hecho para jugar: pantalla AMOLED de 185 Hz, gatillos AirTrigger y refrigeración avanzada. Su Snapdragon 8 Elite y su batería de gran capacidad aguantan sesiones largas.'
WHERE id = 26;
DELETE FROM producto_etiquetas WHERE producto_id = 26;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (26, 0, 'Gaming'), (26, 1, '185 Hz'), (26, 2, 'ROG'), (26, 3, '5G');
DELETE FROM producto_especificaciones WHERE producto_id = 26;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (26, 0, 'Pantalla', '6.78" AMOLED LTPO 185 Hz'),
    (26, 1, 'Procesador', 'Qualcomm Snapdragon 8 Elite'),
    (26, 2, 'Memoria', '16 GB / 512 GB'),
    (26, 3, 'Cámaras', '50 MP OIS + 32 MP tele 3x + 13 MP UW'),
    (26, 4, 'Peso', '227 g');
DELETE FROM producto_imagenes WHERE producto_id = 26;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (26, 0, '/img/productos/1-asus-rog-phone-9-pro.webp');

-- 27. Galaxy S25
UPDATE productos SET nombre = 'Galaxy S25', nombre_completo = 'Samsung Galaxy S25 12 GB / 256 GB', marca = 'samsung',
    precio = 2999, descuento = NULL,
    resumen = 'Gama alta compacto de 6,2" con Snapdragon 8 Elite y Galaxy AI.',
    descripcion = 'El Galaxy S25 concentra la potencia de gama alta en un cuerpo de 6,2" y 162 g, fácil de usar con una mano. Incluye Galaxy AI, resistencia IP68 y un soporte de actualizaciones prolongado.'
WHERE id = 27;
DELETE FROM producto_etiquetas WHERE producto_id = 27;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (27, 0, 'Compacto'), (27, 1, 'Gama alta'), (27, 2, 'IA');
DELETE FROM producto_especificaciones WHERE producto_id = 27;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (27, 0, 'Pantalla', '6.2" Dynamic AMOLED 2X, 120 Hz'),
    (27, 1, 'Procesador', 'Snapdragon 8 Elite for Galaxy'),
    (27, 2, 'Memoria', '12 GB'),
    (27, 3, 'Batería', '4000 mAh'),
    (27, 4, 'Peso', '162 g'),
    (27, 5, 'Resistencia', 'IP68');
DELETE FROM producto_imagenes WHERE producto_id = 27;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (27, 0, '/img/productos/1-samsung-galaxy-s25.webp');

-- 28. Edge 60 Pro
UPDATE productos SET nombre = 'Edge 60 Pro', nombre_completo = 'Motorola Edge 60 Pro', marca = 'motorola',
    precio = 2199, descuento = NULL,
    resumen = 'Pantalla pOLED curva de 120 Hz, batería de 6000 mAh y resistencia IP68/IP69.',
    descripcion = 'El Edge 60 Pro ofrece una pantalla curva en los cuatro bordes y acabados con validación Pantone. Suma batería de 6000 mAh con carga de 90 W, carga inalámbrica y certificación IP68/IP69 y MIL-STD-810H.'
WHERE id = 28;
DELETE FROM producto_etiquetas WHERE producto_id = 28;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (28, 0, 'Pantalla curva'), (28, 1, 'Inmersivo'), (28, 2, 'IP69');
DELETE FROM producto_especificaciones WHERE producto_id = 28;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (28, 0, 'Pantalla', '6.67" pOLED curva, 120 Hz'),
    (28, 1, 'Procesador', 'MediaTek Dimensity 8350 Extreme'),
    (28, 2, 'Batería', '6000 mAh'),
    (28, 3, 'Carga', '90 W con cable, 15 W inalámbrica'),
    (28, 4, 'Resistencia', 'IP68/IP69, MIL-STD-810H'),
    (28, 5, 'Peso', '186 g');
DELETE FROM producto_imagenes WHERE producto_id = 28;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (28, 0, '/img/productos/1-motorola-edge-60-pro.webp');

-- 29. Galaxy XCover7
UPDATE productos SET nombre = 'Galaxy XCover7', nombre_completo = 'Samsung Galaxy XCover7', marca = 'samsung',
    precio = 1199, descuento = NULL,
    resumen = 'Smartphone robusto IP68 y MIL-STD-810H con batería extraíble.',
    descripcion = 'El Galaxy XCover7 está pensado para trabajo de campo, con certificaciones de resistencia a caídas, agua y polvo. Su batería extraíble y su conectividad 5G lo hacen práctico en entornos exigentes.'
WHERE id = 29;
DELETE FROM producto_etiquetas WHERE producto_id = 29;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (29, 0, 'Resistente'), (29, 1, 'IP68'), (29, 2, 'Batería extraíble');
DELETE FROM producto_especificaciones WHERE producto_id = 29;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (29, 0, 'Pantalla', '6.6" FHD+, 60 Hz'),
    (29, 1, 'Procesador', 'MediaTek Dimensity 6100+'),
    (29, 2, 'Memoria', '6 GB / 128 GB'),
    (29, 3, 'Batería', '4050 mAh extraíble'),
    (29, 4, 'Resistencia', 'IP68, MIL-STD-810H'),
    (29, 5, 'Peso', '240 g');
DELETE FROM producto_imagenes WHERE producto_id = 29;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (29, 0, '/img/productos/1-samsung-galaxy-xcover7.webp');

-- 30. ROG Strix Impact III WL
UPDATE productos SET nombre = 'ROG Strix Impact III WL', nombre_completo = 'ASUS ROG Strix Impact III Wireless', marca = 'asus',
    precio = 631, descuento = 20,
    resumen = 'Mouse gamer inalámbrico ultraligero de 57 g con sensor de 36 000 dpi y RGB.',
    descripcion = 'El ROG Strix Impact III Wireless es ambidiestro y muy ligero, con conexión de 2,4 GHz o Bluetooth. Su batería dura cientos de horas y tiene iluminación Aura Sync.'
WHERE id = 30;
DELETE FROM producto_etiquetas WHERE producto_id = 30;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (30, 0, 'Gaming'), (30, 1, 'Inalámbrico'), (30, 2, 'RGB'), (30, 3, 'Ligero');
DELETE FROM producto_especificaciones WHERE producto_id = 30;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (30, 0, 'Sensor', 'Óptico, 36 000 dpi'),
    (30, 1, 'Peso', '57 g'),
    (30, 2, 'Conexión', '2.4 GHz + Bluetooth'),
    (30, 3, 'Batería', 'Hasta 618 h'),
    (30, 4, 'Forma', 'Ambidiestra');
DELETE FROM producto_imagenes WHERE producto_id = 30;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (30, 0, '/img/productos/1-asus-rog-strix-impact-iii.webp');

-- 32. ROG Sheath XXL
UPDATE productos SET nombre = 'ROG Sheath XXL', nombre_completo = 'ASUS ROG Sheath Extended Gaming Mouse Pad', marca = 'asus',
    precio = 149, descuento = NULL,
    resumen = 'Alfombrilla extendida de 900x440 mm con base antideslizante y bordes cosidos.',
    descripcion = 'La ROG Sheath cubre el teclado y el mouse con una superficie de tela suave para un deslizamiento rápido. Su base de goma evita desplazamientos y los bordes cosidos impiden que se deshilache.'
WHERE id = 32;
DELETE FROM producto_etiquetas WHERE producto_id = 32;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (32, 0, 'XXL'), (32, 1, 'Gaming'), (32, 2, 'Escritorio');
DELETE FROM producto_especificaciones WHERE producto_id = 32;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (32, 0, 'Tamaño', '900 x 440 x 3 mm'),
    (32, 1, 'Superficie', 'Tela suave'),
    (32, 2, 'Base', 'Goma antideslizante'),
    (32, 3, 'Bordes', 'Cosidos');
DELETE FROM producto_imagenes WHERE producto_id = 32;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (32, 0, '/img/productos/1-asus-rog-sheath.webp');

-- 33. Logitech Brio 4K
UPDATE productos SET nombre = 'Logitech Brio 4K', nombre_completo = 'Logitech BRIO Ultra HD Pro 4K', marca = 'logitech',
    precio = 850, descuento = 23,
    resumen = 'Webcam 4K con HDR, autoenfoque y Windows Hello por infrarrojos.',
    descripcion = 'La Logitech Brio graba en 4K y ajusta la luz automáticamente con RightLight 3 y HDR. Incluye reconocimiento facial Windows Hello y campo de visión ajustable para videollamadas y streaming.'
WHERE id = 33;
DELETE FROM producto_etiquetas WHERE producto_id = 33;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (33, 0, '4K'), (33, 1, 'Streaming'), (33, 2, 'HDR');
DELETE FROM producto_especificaciones WHERE producto_id = 33;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (33, 0, 'Resolución', '4K a 30 fps; 1080p a 30/60 fps'),
    (33, 1, 'Enfoque', 'Autoenfoque'),
    (33, 2, 'Campo de visión', '90° / 78° / 65°'),
    (33, 3, 'Zoom', 'Digital 5x'),
    (33, 4, 'Extras', 'RightLight 3 con HDR, IR para Windows Hello');
DELETE FROM producto_imagenes WHERE producto_id = 33;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (33, 0, '/img/productos/1-logitech-brio-4k.webp');

-- 34. ROG Carnyx
UPDATE productos SET nombre = 'ROG Carnyx', nombre_completo = 'ASUS ROG Carnyx - Micrófono USB de condensador', marca = 'asus',
    precio = 999, descuento = 20,
    resumen = 'Micrófono USB de condensador de 25 mm, 192 kHz/24 bits, cardioide y con RGB.',
    descripcion = 'El ROG Carnyx ofrece calidad de estudio para streaming y podcasts, con cápsula de condensador de 25 mm y grabación de 192 kHz/24 bits. Trae filtro antipop integrado, silencio con un toque e iluminación Aura Sync.'
WHERE id = 34;
DELETE FROM producto_etiquetas WHERE producto_id = 34;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (34, 0, 'Streaming'), (34, 1, 'Podcast'), (34, 2, 'USB'), (34, 3, 'RGB');
DELETE FROM producto_especificaciones WHERE producto_id = 34;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (34, 0, 'Cápsula', 'Condensador de 25 mm'),
    (34, 1, 'Muestreo', '192 kHz / 24 bits'),
    (34, 2, 'Patrón', 'Cardioide'),
    (34, 3, 'Extras', 'Filtro antipop, silencio táctil'),
    (34, 4, 'Iluminación', 'Aura Sync RGB');
DELETE FROM producto_imagenes WHERE producto_id = 34;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (34, 0, '/img/productos/1-asus-rog-carnyx.webp');

-- 35. Anker 341 Hub 7 en 1
UPDATE productos SET nombre = 'Anker 341 Hub 7 en 1', nombre_completo = 'Anker 341 USB-C Hub (7 en 1, 4K HDMI)', marca = 'anker',
    precio = 159, descuento = NULL,
    resumen = 'Hub USB-C 7 en 1 con HDMI 4K, carga pass-through y lector de tarjetas SD y microSD.',
    descripcion = 'El Anker 341 amplía un solo puerto USB-C a HDMI, USB-A, USB-C y lectores SD/microSD. Permite cargar la laptop mientras se usa y pesa menos de 150 g.'
WHERE id = 35;
DELETE FROM producto_etiquetas WHERE producto_id = 35;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (35, 0, 'USB-C'), (35, 1, 'Productividad'), (35, 2, 'Portátil');
DELETE FROM producto_especificaciones WHERE producto_id = 35;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (35, 0, 'Video', 'HDMI 4K a 30 Hz'),
    (35, 1, 'Carga', 'USB-C Power Delivery pass-through hasta 85 W'),
    (35, 2, 'Datos', '2 USB-A + 1 USB-C de 5 Gbps'),
    (35, 3, 'Tarjetas', 'SD y microSD'),
    (35, 4, 'Modelo', 'A8346');
DELETE FROM producto_imagenes WHERE producto_id = 35;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (35, 0, '/img/productos/1-anker-341-hub.webp');

-- 36. NotePal X3
UPDATE productos SET nombre = 'NotePal X3', nombre_completo = 'Cooler Master NotePal X3 - Base refrigerante para laptop', marca = 'cooler master',
    precio = 149, descuento = NULL,
    resumen = 'Base refrigerante con ventilador de 200 mm con LED azul para laptops de hasta 17".',
    descripcion = 'La NotePal X3 baja la temperatura de la laptop con un gran ventilador silencioso de 200 mm y superficie de malla metálica. Tiene control de velocidad y un puerto USB adicional.'
WHERE id = 36;
DELETE FROM producto_etiquetas WHERE producto_id = 36;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (36, 0, 'Refrigeración'), (36, 1, 'Laptop'), (36, 2, 'LED azul');
DELETE FROM producto_especificaciones WHERE producto_id = 36;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (36, 0, 'Ventilador', '200 mm con LED azul'),
    (36, 1, 'Compatibilidad', 'Laptops de hasta 17"'),
    (36, 2, 'Velocidad', '500 a 850 RPM'),
    (36, 3, 'Ruido', '16 a 23 dBA'),
    (36, 4, 'Extra', 'Puerto USB adicional'),
    (36, 5, 'Peso', '0.9 kg');
DELETE FROM producto_imagenes WHERE producto_id = 36;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (36, 0, '/img/productos/1-cooler-master-notepal-x3.webp');

-- 37. MSI Force GC30 V2
UPDATE productos SET nombre = 'MSI Force GC30 V2', nombre_completo = 'MSI Force GC30 V2 - Gamepad inalámbrico', marca = 'msi',
    precio = 207, descuento = 24,
    resumen = 'Gamepad inalámbrico para PC y Android con doble vibración y más de 8 h de batería.',
    descripcion = 'El MSI Force GC30 V2 se conecta por receptor USB o por cable y funciona en PC y Android. Tiene doble motor de vibración y una ergonomía cómoda para sesiones largas.'
WHERE id = 37;
DELETE FROM producto_etiquetas WHERE producto_id = 37;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (37, 0, 'Gamepad'), (37, 1, 'Inalámbrico'), (37, 2, 'PC'), (37, 3, 'Android');
DELETE FROM producto_especificaciones WHERE producto_id = 37;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (37, 0, 'Conexión', 'Inalámbrica 2.4 GHz (receptor USB) o cable'),
    (37, 1, 'Compatibilidad', 'Windows 10+, Android 4.1+'),
    (37, 2, 'Vibración', 'Doble motor'),
    (37, 3, 'Batería', 'Más de 8 h'),
    (37, 4, 'Peso', '212 g aprox.');
DELETE FROM producto_imagenes WHERE producto_id = 37;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (37, 0, '/img/productos/1-msi-force-gc30-v2.webp');

-- 38. iFixit Laptop Cleaning Kit
UPDATE productos SET nombre = 'iFixit Laptop Cleaning Kit', nombre_completo = 'iFixit Laptop Cleaning Kit - Kit de limpieza para laptop', marca = 'ifixit',
    precio = 79, descuento = NULL,
    resumen = 'Kit para limpiar pantalla, teclado y ventiladores de la laptop sin dañarlos.',
    descripcion = 'Incluye el limpiador iFixit Screen Saver y paños de microfibra para la pantalla, un soplador para el polvo del teclado y los ventiladores, y un cepillo antiestático para la suciedad difícil. Todo se guarda en un estuche.'
WHERE id = 38;
DELETE FROM producto_etiquetas WHERE producto_id = 38;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (38, 0, 'Limpieza'), (38, 1, 'Mantenimiento');
DELETE FROM producto_especificaciones WHERE producto_id = 38;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (38, 0, 'Pantalla', 'Limpiador Screen Saver y paños de microfibra'),
    (38, 1, 'Polvo', 'Soplador'),
    (38, 2, 'Cepillos', 'Cepillo antiestático'),
    (38, 3, 'Extras', 'Toallitas con alcohol y estuche');
DELETE FROM producto_imagenes WHERE producto_id = 38;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (38, 0, '/img/productos/1-ifixit-cleaning-kit.webp');

-- 40. TUF Gaming Combo K1+M3
UPDATE productos SET nombre = 'TUF Gaming Combo K1+M3', nombre_completo = 'ASUS TUF Gaming Combo K1 & M3 - Teclado y mouse', marca = 'asus',
    precio = 229, descuento = NULL,
    resumen = 'Combo de teclado RGB de 5 zonas y mouse gamer de 7000 dpi con Aura Sync.',
    descripcion = 'El combo TUF Gaming junta un teclado K1 con iluminación RGB de 5 zonas, perilla de volumen y resistencia a salpicaduras, con un mouse M3 de 7 botones programables. Es una opción económica para armar un setup gamer iluminado.'
WHERE id = 40;
DELETE FROM producto_etiquetas WHERE producto_id = 40;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (40, 0, 'Combo'), (40, 1, 'RGB'), (40, 2, 'Gaming');
DELETE FROM producto_especificaciones WHERE producto_id = 40;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (40, 0, 'Teclado', 'TUF Gaming K1, membrana, RGB de 5 zonas'),
    (40, 1, 'Extras del teclado', 'Perilla de volumen, resistencia a salpicaduras, reposamuñecas'),
    (40, 2, 'Mouse', 'TUF Gaming M3, sensor óptico de 7000 dpi'),
    (40, 3, 'Botones', '7 programables'),
    (40, 4, 'Iluminación', 'Aura Sync'),
    (40, 5, 'Conexión', 'USB');
DELETE FROM producto_imagenes WHERE producto_id = 40;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (40, 0, '/img/productos/1-asus-tuf-gaming-combo.webp');

-- 41. MSI HERALD BE9400 WiFi 7
UPDATE productos SET nombre = 'MSI HERALD BE9400 WiFi 7', nombre_completo = 'MSI HERALD BE9400 WiFi 7 PCIe Card', marca = 'msi',
    precio = 229, descuento = NULL,
    resumen = 'Tarjeta PCIe Wi-Fi 7 tribanda de hasta 5,8 Gbps con Bluetooth 5.4 y antena magnética.',
    descripcion = 'La HERALD BE9400 lleva Wi-Fi 7 a cualquier PC de escritorio, con canales de 320 MHz y MLO para menos latencia. Incluye una antena externa de base magnética y Bluetooth 5.4.'
WHERE id = 41;
DELETE FROM producto_etiquetas WHERE producto_id = 41;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (41, 0, 'Wi-Fi 7'), (41, 1, 'PCIe'), (41, 2, 'Bluetooth');
DELETE FROM producto_especificaciones WHERE producto_id = 41;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (41, 0, 'Estándar', 'Wi-Fi 7 (802.11be) tribanda'),
    (41, 1, 'Velocidad', '6 GHz 5764 Mbps / 5 GHz 2882 Mbps / 2.4 GHz 688 Mbps'),
    (41, 2, 'Tecnologías', 'Canal de 320 MHz, MLO, 4K-QAM'),
    (41, 3, 'Bluetooth', '5.4'),
    (41, 4, 'Seguridad', 'WPA3');
DELETE FROM producto_imagenes WHERE producto_id = 41;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (41, 0, '/img/productos/1-msi-herald-be9400.webp');

-- 42. Kingston NV3 1TB
UPDATE productos SET nombre = 'Kingston NV3 1TB', nombre_completo = 'Kingston NV3 PCIe 4.0 NVMe SSD 1 TB (SNV3S/1000G)', marca = 'kingston',
    precio = 592, descuento = NULL,
    resumen = 'SSD NVMe PCIe 4.0 de 1 TB con lecturas de hasta 6000 MB/s.',
    descripcion = 'El Kingston NV3 acelera el arranque y la carga de juegos con interfaz PCIe 4.0 x4. Su formato M.2 2280 es compatible con la mayoría de laptops y placas madre.'
WHERE id = 42;
DELETE FROM producto_etiquetas WHERE producto_id = 42;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (42, 0, 'SSD'), (42, 1, 'NVMe'), (42, 2, 'PCIe 4.0');
DELETE FROM producto_especificaciones WHERE producto_id = 42;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (42, 0, 'Capacidad', '1 TB'),
    (42, 1, 'Interfaz', 'NVMe PCIe 4.0 x4'),
    (42, 2, 'Formato', 'M.2 2280'),
    (42, 3, 'Lectura / escritura', 'Hasta 6000 / 4000 MB/s');
DELETE FROM producto_imagenes WHERE producto_id = 42;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (42, 0, '/img/productos/1-kingston-nv3-1tb.webp');

-- 43. FURY Beast RGB 32GB DDR5
UPDATE productos SET nombre = 'FURY Beast RGB 32GB DDR5', nombre_completo = 'Kingston FURY Beast RGB DDR5-6000 32 GB (2 x 16 GB) KF560C40BBAK2-32', marca = 'kingston',
    precio = 1599, descuento = NULL,
    resumen = 'Kit DDR5 de 32 GB (2x16) a 6000 MT/s con iluminación RGB.',
    descripcion = 'El kit FURY Beast RGB DDR5 ofrece 32 GB en doble canal a 6000 MT/s con perfil Intel XMP 3.0. Su disipador con iluminación RGB personalizable completa la estética del PC.'
WHERE id = 43;
DELETE FROM producto_etiquetas WHERE producto_id = 43;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (43, 0, 'RAM'), (43, 1, 'DDR5'), (43, 2, 'RGB');
DELETE FROM producto_especificaciones WHERE producto_id = 43;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (43, 0, 'Capacidad', '32 GB (2 x 16 GB)'),
    (43, 1, 'Tipo', 'DDR5 DIMM 288 pines'),
    (43, 2, 'Velocidad', '6000 MT/s'),
    (43, 3, 'Latencia', 'CL40 (40-40-40)'),
    (43, 4, 'Voltaje', '1.35 V'),
    (43, 5, 'Iluminación', 'RGB');
DELETE FROM producto_imagenes WHERE producto_id = 43;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (43, 0, '/img/productos/1-kingston-fury-beast-ddr5-32gb.webp');

-- 44. Arctic MX-6 4g
UPDATE productos SET nombre = 'Arctic MX-6 4g', nombre_completo = 'ARCTIC MX-6 - Pasta térmica 4 g', marca = 'arctic',
    precio = 52, descuento = NULL,
    resumen = 'Pasta térmica no conductora de electricidad, de alto rendimiento y fácil aplicación.',
    descripcion = 'La Arctic MX-6 mejora la transferencia de calor entre el procesador o la GPU y el disipador. No conduce electricidad, así que es segura y fácil de aplicar.'
WHERE id = 44;
DELETE FROM producto_etiquetas WHERE producto_id = 44;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (44, 0, 'Pasta térmica'), (44, 1, 'Mantenimiento');
DELETE FROM producto_especificaciones WHERE producto_id = 44;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (44, 0, 'Contenido', '4 g'),
    (44, 1, 'Conductividad eléctrica', 'No conductora'),
    (44, 2, 'Densidad', '2.6 g/cm3'),
    (44, 3, 'Temperatura de trabajo', '-50 a 150 °C');
DELETE FROM producto_imagenes WHERE producto_id = 44;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (44, 0, '/img/productos/1-arctic-mx-6.webp');

-- 45. MSI PRO MT81D
UPDATE productos SET nombre = 'MSI PRO MT81D', nombre_completo = 'MSI PRO MT81D - Brazo doble para monitor', marca = 'msi',
    precio = 249, descuento = NULL,
    resumen = 'Brazo doble VESA para dos monitores de 17" a 32" y hasta 8 kg cada uno.',
    descripcion = 'El PRO MT81D libera el escritorio y permite ajustar altura, inclinación, giro y rotación de dos monitores. Se instala con abrazadera o pasacables y tiene placa VESA de liberación rápida.'
WHERE id = 45;
DELETE FROM producto_etiquetas WHERE producto_id = 45;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (45, 0, 'Ergonomía'), (45, 1, 'VESA'), (45, 2, 'Doble monitor');
DELETE FROM producto_especificaciones WHERE producto_id = 45;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (45, 0, 'Pantallas', 'Dos, de 17" a 32"'),
    (45, 1, 'Carga máxima', '8 kg por pantalla'),
    (45, 2, 'VESA', '75 x 75 / 100 x 100 mm'),
    (45, 3, 'Escritorio', 'Abrazadera 10-80 mm, pasacables 10-40 mm'),
    (45, 4, 'Ajustes', 'Inclinación -30° a 90°, giro -90° a 90°, rotación 360°');
DELETE FROM producto_imagenes WHERE producto_id = 45;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (45, 0, '/img/productos/1-msi-mag-mt81.webp');

-- 46. Lian Li Strimer Plus V2
UPDATE productos SET nombre = 'Lian Li Strimer Plus V2', nombre_completo = 'Lian Li Strimer Plus V2 24 pines ARGB', marca = 'lian li',
    precio = 231, descuento = NULL,
    resumen = 'Extensión de cable de 24 pines con 120 LEDs ARGB direccionables.',
    descripcion = 'La Strimer Plus V2 reemplaza el cable visible de la placa madre por una extensión iluminada con efectos ARGB. Se controla con L-Connect 3 o con la placa madre.'
WHERE id = 46;
DELETE FROM producto_etiquetas WHERE producto_id = 46;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (46, 0, 'ARGB'), (46, 1, 'Cables'), (46, 2, 'Modding');
DELETE FROM producto_especificaciones WHERE producto_id = 46;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (46, 0, 'Conector', 'ATX 24 pines'),
    (46, 1, 'LEDs', '120 ARGB direccionables'),
    (46, 2, 'Control', 'L-Connect 3 o placa madre');
DELETE FROM producto_imagenes WHERE producto_id = 46;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (46, 0, '/img/productos/1-lian-li-strimer-plus-v2.webp');

-- 47. Thermalright HR-09 PRO
UPDATE productos SET nombre = 'Thermalright HR-09 PRO', nombre_completo = 'Thermalright HR-09 2280 PRO Black', marca = 'thermalright',
    precio = 47, descuento = NULL,
    resumen = 'Disipador de aluminio para SSD M.2 2280 con dos heatpipes de 6 mm.',
    descripcion = 'El HR-09 2280 PRO reduce la temperatura de SSD NVMe de alto rendimiento y evita la reducción de velocidad por calor. Usa dos heatpipes y 33 aletas de aluminio.'
WHERE id = 47;
DELETE FROM producto_etiquetas WHERE producto_id = 47;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (47, 0, 'SSD'), (47, 1, 'Refrigeración'), (47, 2, 'M.2');
DELETE FROM producto_especificaciones WHERE producto_id = 47;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (47, 0, 'Formato', 'M.2 2280'),
    (47, 1, 'Heatpipes', '2 de 6 mm'),
    (47, 2, 'Aletas', '33'),
    (47, 3, 'Medidas', '86 x 24 x 74 mm'),
    (47, 4, 'Color', 'Negro');
DELETE FROM producto_imagenes WHERE producto_id = 47;
INSERT INTO producto_imagenes (producto_id, orden, url) VALUES (47, 0, '/img/productos/1-thermalright-hr-09-pro.webp');
