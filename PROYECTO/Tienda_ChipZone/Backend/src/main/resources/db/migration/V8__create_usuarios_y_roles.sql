-- Cuentas de la tienda y del panel. Las contraseñas se guardan solo como hash BCrypt.
-- Regla del proyecto: una cuenta = un rol. Los clientes se registran desde la tienda;
-- la cuenta ADMIN se crea al arrancar con variables de entorno (AdminSeeder).
CREATE TABLE app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(120) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    enabled BIT(1) NOT NULL DEFAULT b'1',
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_users_username UNIQUE (username)
) ENGINE=InnoDB;

CREATE TABLE app_user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(32) NOT NULL,
    PRIMARY KEY (user_id, role),
    CONSTRAINT fk_app_user_roles_user FOREIGN KEY (user_id)
        REFERENCES app_users (id) ON DELETE CASCADE,
    CONSTRAINT ck_app_user_roles_role
        CHECK (role IN ('ROLE_CLIENTE', 'ROLE_ADMIN'))
) ENGINE=InnoDB;
