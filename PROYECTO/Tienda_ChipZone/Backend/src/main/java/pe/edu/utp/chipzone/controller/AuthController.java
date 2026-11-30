package pe.edu.utp.chipzone.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.chipzone.security.dto.CuentaDto;
import pe.edu.utp.chipzone.security.dto.LoginRequest;
import pe.edu.utp.chipzone.security.dto.RegistroRequest;
import pe.edu.utp.chipzone.security.dto.TokenResponse;
import pe.edu.utp.chipzone.security.model.UserAccount;
import pe.edu.utp.chipzone.security.service.RegistroService;
import pe.edu.utp.chipzone.security.service.TokenService;

/** Cuentas de la tienda: registro de clientes, inicio de sesión (JWT) y datos de la cuenta. */
@RestController
@RequestMapping(value = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {
    private final TokenService tokens;
    private final RegistroService registro;

    public AuthController(TokenService tokens, RegistroService registro) {
        this.tokens = tokens;
        this.registro = registro;
    }

    @PostMapping(value = "/registro", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CuentaDto> registrar(@Valid @RequestBody RegistroRequest datos) {
        UserAccount cuenta = registro.registrarCliente(datos);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new CuentaDto(cuenta.getUsername(), cuenta.getNombre(), List.of("CLIENTE")));
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            TokenResponse respuesta = tokens.emitir(request.username(), request.password());
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header("Pragma", "no-cache").body(respuesta);
        } catch (AuthenticationException ex) {
            // Mismo 401 si falla el correo o la clave: no revela qué cuentas existen
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .cacheControl(CacheControl.noStore()).header("Pragma", "no-cache").build();
        }
    }

    @GetMapping("/yo")
    public CuentaDto yo(@AuthenticationPrincipal Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles").stream()
            .map(r -> r.replaceFirst("^ROLE_", ""))
            .toList();
        String nombre = jwt.getClaimAsString("nombre");
        return new CuentaDto(jwt.getSubject(), nombre == null ? jwt.getSubject() : nombre, roles);
    }
}
