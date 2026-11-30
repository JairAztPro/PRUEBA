package pe.edu.utp.chipzone.config;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import pe.edu.utp.chipzone.security.model.Rol;

/** Firma y validación de los JWT de la tienda (HS256). */
@Configuration
public class JwtConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(JwtConfig.class);

    /**
     * La clave viene de CHIPZONE_JWT_SECRET_B64. Si no está definida (equipo de desarrollo),
     * se genera una clave aleatoria en memoria: funciona igual, pero los clientes deben
     * volver a iniciar sesión cada vez que se reinicia el backend.
     */
    @Bean
    SecretKey jwtKey(@Value("${chipzone.jwt.secret-base64:}") String encoded) {
        byte[] bytes;
        if (encoded == null || encoded.isBlank()) {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            LOGGER.warn("CHIPZONE_JWT_SECRET_B64 no está definida: se usa una clave temporal."
                + " Las sesiones de la tienda se cierran al reiniciar el backend.");
        } else {
            try {
                bytes = Base64.getDecoder().decode(encoded.trim());
            } catch (IllegalArgumentException ex) {
                throw new IllegalStateException("Clave JWT Base64 inválida", ex);
            }
            if (bytes.length < 32) {
                throw new IllegalStateException("La clave JWT requiere 32 bytes como mínimo");
            }
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        return NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key,
            @Value("${chipzone.jwt.issuer}") String issuer,
            @Value("${chipzone.jwt.audience}") String audience,
            @Value("${chipzone.jwt.ttl}") String ttlTexto) {
        Duration ttl = Duration.parse(ttlTexto);
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
            .macAlgorithm(MacAlgorithm.HS256).build();

        // Además de firma, emisor y vencimiento: sujeto, audiencia, duración máxima y roles conocidos
        OAuth2TokenValidator<Jwt> obligatorios = jwt -> {
            Instant iat = jwt.getIssuedAt();
            Instant exp = jwt.getExpiresAt();
            String sub = jwt.getSubject();
            List<String> audiencias = jwt.getAudience();
            Object roles = jwt.getClaims().get("roles");
            boolean rolesValidos = roles instanceof Collection<?> lista
                && !lista.isEmpty()
                && lista.stream().allMatch(Rol::esAuthorityValida);
            boolean tiempoValido = iat != null && exp != null
                && !iat.isAfter(Instant.now().plusSeconds(30))
                && exp.isAfter(iat)
                && !exp.isAfter(iat.plus(ttl));
            boolean valido = sub != null && !sub.isBlank()
                && audiencias != null && audiencias.contains(audience)
                && tiempoValido && rolesValidos;
            return valido ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
            new JwtTimestampValidator(Duration.ofSeconds(30)),
            new JwtIssuerValidator(issuer), obligatorios));
        return decoder;
    }

    /** El claim "roles" ya trae ROLE_CLIENTE / ROLE_ADMIN: se usa sin prefijo adicional. */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }
}
