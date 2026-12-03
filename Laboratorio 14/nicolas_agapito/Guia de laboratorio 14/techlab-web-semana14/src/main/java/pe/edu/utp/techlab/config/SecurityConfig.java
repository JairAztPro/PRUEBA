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
import org.springframework.security.web.SecurityFilterChain;

/**
 * Semana 14: identidades persistentes (JpaUserDetailsService) y autorización por rol.
 * <ul>
 *   <li>API (Order 1): solo GET/HEAD con USER o ADMIN; todo lo demás denegado, incluso para ADMIN.</li>
 *   <li>Web (Order 2): catálogo público, gestión de cursos solo ADMIN, CSRF activo.</li>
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
    SecurityFilterChain apiSecurity(HttpSecurity http,
            AuthenticationProvider provider) throws Exception {
        http.securityMatcher("/api/**")
            .authenticationProvider(provider)
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/api/**")
                    .hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.HEAD, "/api/**")
                    .hasAnyRole("USER", "ADMIN")
                .anyRequest().denyAll())
            .httpBasic(Customizer.withDefaults())
            .sessionManagement(s -> s
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // CSRF desactivado solo porque la API es de solo lectura (GET/HEAD sin efectos).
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
                // POST de crear, actualizar y eliminar.
                .requestMatchers("/cursos", "/cursos/**").hasRole("ADMIN")
                // /perfil y cualquier otra ruta: solo autenticación.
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
