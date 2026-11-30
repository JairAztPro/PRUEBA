package pe.edu.utp.chipzone.config;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Dos cadenas independientes:
 * <ul>
 *   <li>API (Order 1), usada por la tienda: JWT Bearer y sin sesión. El catálogo es público;
 *       los clientes se registran e inician sesión; solo ADMIN escribe productos.</li>
 *   <li>Web (Order 2), el panel Thymeleaf: formulario, sesión y CSRF; solo ADMIN entra a /admin.</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    private static final String[] PRODUCTOS = {"/api/v1/productos", "/api/v1/productos/**"};

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationProvider authenticationProvider(UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    /** La tienda (Live Server) es otro origen: puede leer, iniciar sesión y enviar el token. */
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${chipzone.cors.origins:http://localhost:5500,http://127.0.0.1:5500}")
            String[] origenes) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(origenes));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setAllowCredentials(false); // el token viaja en la cabecera, no en cookies
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    @Bean
    @Order(1)
    SecurityFilterChain apiSecurity(HttpSecurity http, JwtDecoder decoder,
            JwtAuthenticationConverter converter) throws Exception {
        http.securityMatcher("/api/**")
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/registro").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/auth/yo").authenticated()
                // Reto semana 15: el resumen exige sesión; va antes de la regla pública de lectura
                .requestMatchers(HttpMethod.GET, "/api/v1/productos/resumen").hasAnyRole("CLIENTE", "ADMIN")
                .requestMatchers(HttpMethod.HEAD, "/api/v1/productos/resumen").hasAnyRole("CLIENTE", "ADMIN")
                // El catálogo de la tienda es público: se navega sin cuenta
                .requestMatchers(HttpMethod.GET, PRODUCTOS).permitAll()
                .requestMatchers(HttpMethod.HEAD, PRODUCTOS).permitAll()
                .requestMatchers(HttpMethod.POST, PRODUCTOS).hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, PRODUCTOS).hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, PRODUCTOS).hasRole("ADMIN")
                .anyRequest().denyAll())
            .oauth2ResourceServer(o -> o.jwt(j -> j
                .decoder(decoder).jwtAuthenticationConverter(converter)))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // El token solo se acepta en la cabecera Authorization; sin cookies no hay riesgo de CSRF
            .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain webSecurity(HttpSecurity http, AuthenticationProvider provider) throws Exception {
        http.authenticationProvider(provider)
            .authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/error", "/css/**", "/js/**", "/img/**",
                    "/favicon.ico", "/actuator/health").permitAll()
                .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login")
                .defaultSuccessUrl("/admin/productos", true)
                .failureUrl("/login?error").permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
            .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
            .csrf(Customizer.withDefaults());
        return http.build();
    }
}
