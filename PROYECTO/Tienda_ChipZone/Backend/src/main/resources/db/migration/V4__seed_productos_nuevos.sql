-- Nueva categoria y seis productos nuevos del catalogo (fotos en Frontend/img).
-- Precios referenciales en soles (noviembre 2026). Las fotos se resuelven en el frontend por nombre.

INSERT INTO categorias (nombre) VALUES ('computadoras');

-- 1. DJI Osmo Action 6
INSERT INTO productos (nombre, nombre_completo, marca, categoria_id, precio, descuento, stock, resumen, descripcion)
SELECT 'DJI Osmo Action 6', 'DJI Osmo Action 6 Standard Combo - Cámara de acción', 'dji', c.id, 2099, 19, TRUE,
       'Cámara de acción con sensor 1/1.1", apertura variable f/2.0-f/4.0 y video 4K/120fps.',
       'La Osmo Action 6 es la primera cámara de acción de DJI con apertura variable y un sensor cuadrado de 1/1.1" que permite recortar después a formato horizontal o vertical. Es sumergible hasta 20 m sin carcasa y su batería dura hasta 4 horas. Ideal para deportes, viajes y creadores de contenido.'
FROM categorias c WHERE c.nombre = 'accesorios';
SET @p = LAST_INSERT_ID();
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (@p, 0, '4K'), (@p, 1, 'Sumergible'), (@p, 2, 'Estabilización'), (@p, 3, 'Portátil');
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (@p, 0, 'Sensor', 'CMOS 1/1.1" (fotos de 38 MP)'),
    (@p, 1, 'Lente', 'FOV 155°, apertura f/2.0 a f/4.0'),
    (@p, 2, 'Video', '4K a 120 fps; 1080p a 240 fps'),
    (@p, 3, 'Batería', '1950 mAh, hasta 240 min'),
    (@p, 4, 'Resistencia al agua', '20 m sin carcasa'),
    (@p, 5, 'Peso', '149 g');

-- 2. Apple Mac mini M6
INSERT INTO productos (nombre, nombre_completo, marca, categoria_id, precio, descuento, stock, resumen, descripcion)
SELECT 'Mac mini M6 16GB 256GB', 'Apple Mac mini con chip M6, 16 GB de memoria unificada y 256 GB SSD', 'apple', c.id, 4499, 8, TRUE,
       'Computadora compacta con chip M6, 16 GB de memoria unificada, Wi-Fi 7 y Thunderbolt 4.',
       'El Mac mini con chip M6 concentra en 12.7 x 12.7 cm un CPU de 12 núcleos y un GPU de 12 núcleos, pensado para productividad, programación y flujos de IA. Incluye puertos USB-C al frente, Ethernet de 2.5 Gb y soporte para varias pantallas.'
FROM categorias c WHERE c.nombre = 'computadoras';
SET @p = LAST_INSERT_ID();
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (@p, 0, 'Apple Silicon'), (@p, 1, 'Compacto'), (@p, 2, 'Wi-Fi 7'), (@p, 3, 'IA');
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (@p, 0, 'Chip', 'Apple M6, CPU de 12 núcleos, GPU de 12 núcleos'),
    (@p, 1, 'Memoria', '16 GB de memoria unificada'),
    (@p, 2, 'Almacenamiento', '256 GB SSD'),
    (@p, 3, 'Puertos', '3 Thunderbolt 4, HDMI, Ethernet 2.5 Gb, 2 USB-C frontales'),
    (@p, 4, 'Conectividad', 'Wi-Fi 7 y Bluetooth 6'),
    (@p, 5, 'Medidas', '12.7 x 12.7 x 5.0 cm; 0.67 kg');

-- 3. EcoFlow RIVER 2
INSERT INTO productos (nombre, nombre_completo, marca, categoria_id, precio, descuento, stock, resumen, descripcion)
SELECT 'EcoFlow RIVER 2 256Wh', 'EcoFlow RIVER 2 - Estación de energía portátil 256 Wh / 300 W', 'ecoflow', c.id, 1399, 20, TRUE,
       'Estación de energía portátil de 256 Wh con batería LFP, 300 W de salida AC y recarga completa en 1 hora.',
       'La RIVER 2 es una estación de energía compacta de 3.5 kg que alimenta celulares, laptops, cámaras y equipos pequeños en viajes, camping o cortes de luz. Su batería LiFePO4 conserva más del 80 % de capacidad tras 3000 ciclos y se puede cargar con panel solar, en el auto o por USB-C.'
FROM categorias c WHERE c.nombre = 'accesorios';
SET @p = LAST_INSERT_ID();
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (@p, 0, 'Portátil'), (@p, 1, 'LiFePO4'), (@p, 2, 'Carga rápida'), (@p, 3, 'Solar');
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (@p, 0, 'Capacidad', '256 Wh, batería LFP'),
    (@p, 1, 'Salida AC', '300 W onda senoidal pura (pico 600 W con X-Boost)'),
    (@p, 2, 'Recarga AC', '0 a 100 % en 60 min'),
    (@p, 3, 'Entrada solar', '110 W'),
    (@p, 4, 'Vida útil', 'Más de 3000 ciclos al 80 %'),
    (@p, 5, 'Peso', '3.5 kg');

-- 4. ASUS ROG XREAL R1
INSERT INTO productos (nombre, nombre_completo, marca, categoria_id, precio, descuento, stock, resumen, descripcion)
SELECT 'ASUS ROG XREAL R1', 'ASUS ROG XREAL R1 - Lentes de realidad aumentada gaming Micro-OLED 240 Hz', 'asus', c.id, 3789, 0, TRUE,
       'Lentes AR gaming con pantallas micro-OLED de 240 Hz y una pantalla virtual de 171" con audio Bose.',
       'Las ROG XREAL R1 proyectan una pantalla virtual de 171" a 4 m con dos paneles Sony micro-OLED Full HD de hasta 240 Hz. Se conectan por USB-C a la ROG Ally o, con el ROG Control Dock incluido, a PC y consolas por HDMI y DisplayPort.'
FROM categorias c WHERE c.nombre = 'gaming';
SET @p = LAST_INSERT_ID();
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (@p, 0, '240Hz'), (@p, 1, 'Micro-OLED'), (@p, 2, 'AR'), (@p, 3, 'ROG');
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (@p, 0, 'Pantalla', 'Sony Micro-OLED 1920 x 1080 por ojo, hasta 240 Hz'),
    (@p, 1, 'Campo de visión', '57°, pantalla virtual de 171" a 4 m'),
    (@p, 2, 'Brillo', '700 nits'),
    (@p, 3, 'Seguimiento', '3DoF nativo'),
    (@p, 4, 'Audio', 'Sound by Bose'),
    (@p, 5, 'Peso', '91 g');

-- 5. Panel de luz Roadtrip 10" 240 LEDs
INSERT INTO productos (nombre, nombre_completo, marca, categoria_id, precio, descuento, stock, resumen, descripcion)
SELECT 'Panel de luz Roadtrip 10"', 'Panel de luz LED Roadtrip 10" 240 LEDs 42 W (HT240)', 'roadtrip', c.id, 129, 16, TRUE,
       'Panel LED de 10" con 240 LEDs y 42 W, brillo regulable para foto, video y streaming.',
       'El panel de luz Roadtrip de 10" usa 240 LEDs para una iluminación uniforme, ideal para reels, transmisiones en vivo, tutoriales y maquillaje. Su intensidad es regulable y su diseño compacto permite usarlo en casa, en estudio o de viaje. No incluye trípode.'
FROM categorias c WHERE c.nombre = 'accesorios';
SET @p = LAST_INSERT_ID();
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (@p, 0, 'LED'), (@p, 1, 'Streaming'), (@p, 2, 'Regulable'), (@p, 3, 'Portátil');
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (@p, 0, 'Tamaño', '10"'),
    (@p, 1, 'LEDs', '240'),
    (@p, 2, 'Potencia', '42 W'),
    (@p, 3, 'Alimentación', '12 V, adaptador AC');

-- 6. Amazon Echo Dot 5.a generación
INSERT INTO productos (nombre, nombre_completo, marca, categoria_id, precio, descuento, stock, resumen, descripcion)
SELECT 'Echo Dot 5ta Gen', 'Amazon Echo Dot (5.a generación) - Parlante inteligente con Alexa', 'amazon', c.id, 299, 17, TRUE,
       'Parlante inteligente con Alexa, altavoz de 1.73", sensor de temperatura y compatibilidad con Matter.',
       'El Echo Dot de 5.a generación es un parlante inteligente compacto con Alexa que reproduce música, responde preguntas y controla el hogar con la voz. Su altavoz frontal de 1.73" mejora los graves frente a la generación anterior y su sensor de temperatura permite crear rutinas automáticas.'
FROM categorias c WHERE c.nombre = 'accesorios';
SET @p = LAST_INSERT_ID();
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (@p, 0, 'Alexa'), (@p, 1, 'Smart Home'), (@p, 2, 'Bluetooth'), (@p, 3, 'Wi-Fi');
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (@p, 0, 'Altavoz', 'Frontal de 1.73"'),
    (@p, 1, 'Wi-Fi', 'Doble banda 2.4 y 5 GHz'),
    (@p, 2, 'Bluetooth', 'A2DP y AVRCP'),
    (@p, 3, 'Sensores', 'Temperatura'),
    (@p, 4, 'Hogar inteligente', 'Compatible con Matter'),
    (@p, 5, 'Medidas', '100 x 100 x 89 mm; 304 g');
