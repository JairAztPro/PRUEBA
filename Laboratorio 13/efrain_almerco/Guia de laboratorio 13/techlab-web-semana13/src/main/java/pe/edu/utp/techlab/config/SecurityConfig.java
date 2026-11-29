package pe.edu.utp.techlab.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.Assert;

/**
 * Semana 13: frontera de seguridad de TechLab.
 * <ul>
 *   <li>Cadena API (Order 1): /api/** con Basic por solicitud, sin sesión y sin CSRF.</li>
 *   <li>Cadena web: formulario, sesión, CSRF activo y logout por POST.</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(
            @Value("${app.security.demo-username}") String username,
            @Value("${app.security.demo-password}") String rawPassword,
            PasswordEncoder encoder) {
        // Si APP_DEMO_PASSWORD no existe, el placeholder no se resuelve y la app no inicia.
        // Si existe pero está vacía, también se rechaza el arranque.
        Assert.hasText(rawPassword, "Defina APP_DEMO_PASSWORD con una contraseña no vacía");
        UserDetails user = User.builder()
            .username(username)
            .password(encoder.encode(rawPassword))
            .roles("USER")
            .build();
        return new InMemoryUserDetailsManager(user);
    }

    @Bean
    @Order(1)
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(authorize -> authorize
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            // Excepción controlada: solo la API sin estado desactiva CSRF.
            .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    SecurityFilterChain webSecurity(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    "/",
                    "/portal",
                    "/login",
                    "/error",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico",
                    "/actuator/health"
                ).permitAll()
                // Debe ir antes que "/cursos/*": nuevo y editar también coinciden con ese patrón.
                .requestMatchers(
                    HttpMethod.GET,
                    "/cursos/nuevo",
                    "/cursos/*/editar"
                ).authenticated()
                .requestMatchers(
                    HttpMethod.GET,
                    "/cursos",
                    "/cursos/*",
                    "/cursos/resumen"
                ).permitAll()
                // Crear, editar, eliminar, /perfil y cualquier otra ruta exigen sesión.
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/cursos", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionFixation(fixation -> fixation.changeSessionId())
            )
            .csrf(Customizer.withDefaults());
        return http.build();
    }
}
