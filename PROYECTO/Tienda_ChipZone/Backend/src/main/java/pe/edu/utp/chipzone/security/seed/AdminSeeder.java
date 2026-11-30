package pe.edu.utp.chipzone.security.seed;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.chipzone.security.model.Rol;
import pe.edu.utp.chipzone.security.model.UserAccount;
import pe.edu.utp.chipzone.security.repository.UserAccountRepository;

/**
 * Crea la cuenta ADMIN del panel al arrancar, a partir de variables de entorno.
 * Solo guarda el hash BCrypt y nunca imprime la clave. Si la cuenta ya existe, no la modifica.
 * Si CHIPZONE_ADMIN_PASSWORD no está definida, no crea nada (las pruebas no la usan).
 */
@Component
@Profile("!test")
public class AdminSeeder implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserAccountRepository users;
    private final PasswordEncoder encoder;
    private final String usuario;
    private final String password;

    public AdminSeeder(UserAccountRepository users, PasswordEncoder encoder,
            @Value("${CHIPZONE_ADMIN_USER:admin}") String usuario,
            @Value("${CHIPZONE_ADMIN_PASSWORD:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.usuario = usuario.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByUsername(usuario)) {
            return;
        }
        if (password.isBlank()) {
            LOGGER.warn("No existe la cuenta '{}' del panel. Defina CHIPZONE_ADMIN_PASSWORD"
                + " (12 a 72 caracteres) y reinicie para crearla.", usuario);
            return;
        }
        if (!usuario.matches("[a-z0-9._@-]{3,120}")) {
            throw new IllegalArgumentException("CHIPZONE_ADMIN_USER no es un nombre de usuario válido");
        }
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (bytes < 12 || bytes > 72) {
            throw new IllegalArgumentException("CHIPZONE_ADMIN_PASSWORD debe tener de 12 a 72 caracteres");
        }
        users.save(new UserAccount(usuario, "Administrador", encoder.encode(password), Rol.ADMIN));
        LOGGER.info("Cuenta '{}' del panel creada con rol ADMIN.", usuario);
    }
}
