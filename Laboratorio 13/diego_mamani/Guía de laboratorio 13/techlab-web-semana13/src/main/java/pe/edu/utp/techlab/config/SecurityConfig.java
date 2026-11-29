package pe.edu.utp.techlab.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
 @Bean UserDetailsService userDetailsService(@Value("${app.security.demo-username}") String username,
     @Value("${app.security.demo-password}") String password, PasswordEncoder encoder) {
   if (password.isBlank()) throw new IllegalArgumentException("APP_DEMO_PASSWORD es obligatoria");
   return new InMemoryUserDetailsManager(User.withUsername(username).password(encoder.encode(password)).roles("USER").build());
 }
 @Bean @Order(1) SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
   return http.securityMatcher("/api/**").authorizeHttpRequests(a -> a.anyRequest().authenticated())
     .httpBasic(Customizer.withDefaults()).sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
     .csrf(AbstractHttpConfigurer::disable).build();
 }
 @Bean @Order(2) SecurityFilterChain webSecurity(HttpSecurity http) throws Exception {
   return http.authorizeHttpRequests(a -> a
     .requestMatchers("/", "/login", "/error", "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
     .requestMatchers(HttpMethod.GET, "/cursos/nuevo", "/cursos/*/editar").authenticated()
     .requestMatchers(HttpMethod.GET, "/cursos", "/cursos/*", "/cursos/resumen").permitAll()
     .anyRequest().authenticated())
     .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/cursos", true).failureUrl("/login?error").permitAll())
     .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll())
     .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
     .csrf(Customizer.withDefaults()).build();
 }
}
