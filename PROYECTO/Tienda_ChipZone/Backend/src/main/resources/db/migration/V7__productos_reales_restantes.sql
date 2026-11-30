-- Convierte los 3 productos de ejemplo restantes en el modelo real de su foto.
-- Las fotos ya se asignaron en V5; aqui solo cambian datos, etiquetas y especificaciones.
-- No cambia categoria ni stock. Precios referenciales en soles (noviembre 2026).

-- 13. Lenovo V15 G5 IRL
UPDATE productos SET nombre = 'Lenovo V15 G5 IRL', nombre_completo = 'Lenovo V15 G5 IRL 15.6" FHD, Intel Core i5-13420H, 16 GB, 512 GB SSD', marca = 'lenovo',
    precio = 2699, descuento = NULL,
    resumen = 'Laptop de 15,6" FHD con Core i5 de 13.a generación para estudio y oficina.',
    descripcion = 'La Lenovo V15 G5 IRL es una laptop confiable para el día a día: trabajo, clases virtuales y tareas administrativas. Su Intel Core i5-13420H de 8 núcleos y el SSD NVMe hacen fluida la multitarea, e incluye obturador físico de cámara y TPM 2.0.'
WHERE id = 13;
DELETE FROM producto_etiquetas WHERE producto_id = 13;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (13, 0, 'Estudiantes'), (13, 1, 'Oficina'), (13, 2, 'Calidad-precio');
DELETE FROM producto_especificaciones WHERE producto_id = 13;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (13, 0, 'Procesador', 'Intel Core i5-13420H (8 núcleos / 12 hilos, hasta 4.6 GHz)'),
    (13, 1, 'Memoria', '16 GB DDR5'),
    (13, 2, 'Almacenamiento', 'SSD 512 GB M.2 PCIe 4.0 NVMe'),
    (13, 3, 'Pantalla', '15.6" FHD 1920x1080'),
    (13, 4, 'Gráficos', 'Intel UHD Graphics'),
    (13, 5, 'Puertos', 'USB-A, USB-C, HDMI, RJ-45, audio 3.5 mm');

-- 31. JBL Vibe Beam
UPDATE productos SET nombre = 'JBL Vibe Beam', nombre_completo = 'Audífonos inalámbricos JBL Vibe Beam True Wireless', marca = 'jbl',
    precio = 249, descuento = 10,
    resumen = 'Audífonos true wireless con JBL Deep Bass y hasta 32 horas de batería.',
    descripcion = 'Los JBL Vibe Beam tienen drivers de 8 mm con sonido JBL Deep Bass y un diseño tipo stick cerrado que se ajusta cómodo y aísla el ruido externo. Ofrecen 8 horas en los audífonos más 24 en el estuche, y con 10 minutos de carga rápida suman 2 horas más.'
WHERE id = 31;
DELETE FROM producto_etiquetas WHERE producto_id = 31;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (31, 0, 'Audio'), (31, 1, 'True Wireless'), (31, 2, 'Bluetooth');
DELETE FROM producto_especificaciones WHERE producto_id = 31;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (31, 0, 'Driver', '8 mm dinámico'),
    (31, 1, 'Respuesta de frecuencia', '20 Hz - 20 kHz'),
    (31, 2, 'Batería', 'Hasta 32 h (8 h + 24 h estuche)'),
    (31, 3, 'Conexión', 'Bluetooth 5.2'),
    (31, 4, 'Resistencia', 'IP54 audífonos / IPX2 estuche'),
    (31, 5, 'Peso', '8.8 g por audífono');

-- 39. Antryx Xtreme NC-253
UPDATE productos SET nombre = 'Antryx Xtreme NC-253', nombre_completo = 'Case Antryx Xtreme NC-253 ARGB con fuente B500W (AC-XNC253K-500CP)', marca = 'antryx',
    precio = 299, descuento = 10,
    resumen = 'Case mid tower con barra frontal ARGB, vidrio templado y fuente de 500 W incluida.',
    descripcion = 'El Antryx Xtreme NC-253 tiene panel frontal de malla con una barra de iluminación ARGB y lateral completo de vidrio templado. Admite placas ATX, Micro ATX e ITX, hasta 6 ventiladores, radiadores de hasta 360 mm y tarjetas de video de hasta 345 mm.'
WHERE id = 39;
DELETE FROM producto_etiquetas WHERE producto_id = 39;
INSERT INTO producto_etiquetas (producto_id, orden, etiqueta) VALUES
    (39, 0, 'Gabinete'), (39, 1, 'ARGB'), (39, 2, 'Con fuente');
DELETE FROM producto_especificaciones WHERE producto_id = 39;
INSERT INTO producto_especificaciones (producto_id, orden, clave, valor) VALUES
    (39, 0, 'Formato', 'Mid tower (ATX, Micro ATX, ITX)'),
    (39, 1, 'Fuente', 'B500W incluida'),
    (39, 2, 'Ventiladores', 'Hasta 6 (3 frontal, 2 superior, 1 trasero)'),
    (39, 3, 'Radiador', '120 / 240 / 360 mm'),
    (39, 4, 'Compatibilidad', 'GPU hasta 345 mm, cooler CPU hasta 160 mm'),
    (39, 5, 'Puertos', '1 USB 3.0, 2 USB 2.0, audio + mic');
