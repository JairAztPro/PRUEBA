SELECT DATABASE() AS esquema;
SELECT version, description, success FROM flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank;
SELECT c.id, c.titulo, c.horas, ca.nombre AS categoria FROM cursos c JOIN categorias ca ON ca.id=c.categoria_id WHERE c.titulo='TechLab S16 01';
SELECT COUNT(*) AS coincidencias FROM cursos WHERE titulo='TechLab S16 01';
