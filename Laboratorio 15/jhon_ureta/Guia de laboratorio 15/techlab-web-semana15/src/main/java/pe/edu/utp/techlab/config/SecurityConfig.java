package pe.edu.utp.techlab.config;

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

/**
 * Dos cadenas independientes:
 * <ul>
 *   <li>API (Order 1): JWT Bearer, sin sesión. Lectura para USER y ADMIN; escritura solo ADMIN.</li>
 *   <li>Web (Order 2): formulario, sesión y CSRF; gestión de cursos solo ADMIN.</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationProvider authenticationProvider(
            UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider =
            new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    @Bean
    @Order(1)
    SecurityFilterChain apiSecurity(HttpSecurity http, JwtDecoder decoder,
            JwtAuthenticationConverter converter) throws Exception {
        http.securityMatcher("/api/**")
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/token")
                    .permitAll()
                .requestMatchers(HttpMethod.GET,
                    "/api/v1/cursos", "/api/v1/cursos/**")
                    .hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.HEAD,
                    "/api/v1/cursos", "/api/v1/cursos/**")
                    .hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST,
                    "/api/v1/cursos", "/api/v1/cursos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,
                    "/api/v1/cursos", "/api/v1/cursos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE,
                    "/api/v1/cursos", "/api/v1/cursos/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .oauth2ResourceServer(o -> o.jwt(j -> j
                .decoder(decoder).jwtAuthenticationConverter(converter)))
            .sessionManagement(s -> s
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // El token solo se acepta en la cabecera Authorization; no hay cookies ni Basic en la API.
            .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain webSecurity(HttpSecurity http,
            AuthenticationProvider provider) throws Exception {
        http.authenticationProvider(provider)
            .authorizeHttpRequests(a -> a
                .requestMatchers("/", "/portal", "/login", "/error", "/css/**",
                    "/js/**", "/images/**", "/favicon.ico", "/actuator/health").permitAll()
                // Antes de la regla pública "/cursos/*": nuevo y editar también coinciden con ella.
                .requestMatchers(HttpMethod.GET,
                    "/cursos/nuevo", "/cursos/*/editar").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,
                    "/cursos", "/cursos/", "/cursos/*").permitAll()
                .requestMatchers("/cursos", "/cursos/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login")
                .defaultSuccessUrl("/cursos", true)
                .failureUrl("/login?error").permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout").permitAll())
            .sessionManagement(s -> s
                .sessionFixation(f -> f.changeSessionId()))
            .csrf(Customizer.withDefaults());
        return http.build();
    }
}
