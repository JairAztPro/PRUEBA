package pe.edu.utp.chipzone.security.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.chipzone.security.dto.TokenResponse;
import pe.edu.utp.chipzone.security.model.Rol;
import pe.edu.utp.chipzone.security.repository.UserAccountRepository;

/** Verifica credenciales con el DaoAuthenticationProvider y emite un JWT firmado (HS256). */
@Service
public class TokenService {
    private final AuthenticationProvider provider;
    private final JwtEncoder encoder;
    private final UserAccountRepository users;
    private final String issuer;
    private final String audience;
    private final Duration ttl;

    public TokenService(AuthenticationProvider provider, JwtEncoder encoder,
            UserAccountRepository users,
            @Value("${chipzone.jwt.issuer}") String issuer,
            @Value("${chipzone.jwt.audience}") String audience,
            @Value("${chipzone.jwt.ttl}") String ttl) {
        this.provider = provider;
        this.encoder = encoder;
        this.users = users;
        this.issuer = issuer;
        this.audience = audience;
        this.ttl = Duration.parse(ttl);
    }

    @Transactional(readOnly = true)
    public TokenResponse emitir(String username, String password) {
        if (password == null || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        String usuario = RegistroService.normalizarCorreo(username);
        Authentication auth = provider.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(usuario, password));
        if (auth == null || !auth.isAuthenticated()) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        List<String> roles = auth.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(Rol::esAuthorityValida)
            .toList();
        if (roles.isEmpty()) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        String nombre = users.findByUsername(auth.getName())
            .map(u -> u.getNombre()).orElse(auth.getName());

        Instant ahora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(auth.getName())
            .audience(List.of(audience))
            .issuedAt(ahora)
            .expiresAt(ahora.plus(ttl))
            .id(UUID.randomUUID().toString())
            .claim("roles", roles)
            .claim("nombre", nombre)
            .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", ttl.toSeconds());
    }
}
