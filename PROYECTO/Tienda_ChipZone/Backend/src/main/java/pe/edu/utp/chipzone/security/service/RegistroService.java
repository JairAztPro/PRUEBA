package pe.edu.utp.chipzone.security.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.chipzone.exception.CorreoYaRegistradoException;
import pe.edu.utp.chipzone.exception.RegistroInvalidoException;
import pe.edu.utp.chipzone.security.dto.RegistroRequest;
import pe.edu.utp.chipzone.security.model.Rol;
import pe.edu.utp.chipzone.security.model.UserAccount;
import pe.edu.utp.chipzone.security.repository.UserAccountRepository;

/** Registro público de la tienda: siempre crea cuentas CLIENTE, nunca ADMIN. */
@Service
public class RegistroService {
    private final UserAccountRepository users;
    private final PasswordEncoder encoder;

    public RegistroService(UserAccountRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public static String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserAccount registrarCliente(RegistroRequest datos) {
        String correo = normalizarCorreo(datos.correo());
        // BCrypt solo usa los primeros 72 bytes: una clave más larga se rechaza en vez de recortarla
        if (datos.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegistroInvalidoException("password", "La contraseña debe tener como máximo 72 bytes");
        }
        if (users.existsByUsername(correo)) {
            throw new CorreoYaRegistradoException();
        }
        UserAccount cuenta = new UserAccount(correo, datos.nombre().trim(),
            encoder.encode(datos.password()), Rol.CLIENTE);
        try {
            return users.saveAndFlush(cuenta);
        } catch (DataIntegrityViolationException ex) {
            // Dos registros simultáneos con el mismo correo: lo decide la restricción UNIQUE
            throw new CorreoYaRegistradoException();
        }
    }
}
