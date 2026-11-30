package pe.edu.utp.chipzone.security.service;

import java.util.Locale;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.chipzone.security.model.UserAccount;
import pe.edu.utp.chipzone.security.repository.UserAccountRepository;

/** Adapta UserAccount (tabla app_users) al contrato UserDetails de Spring Security. */
@Service
public class JpaUserDetailsService implements UserDetailsService {
    private final UserAccountRepository users;

    public JpaUserDetailsService(UserAccountRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        String clave = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        UserAccount account = users.findByUsername(clave)
            .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));

        return User.withUsername(account.getUsername())
            .password(account.getPasswordHash())
            // Los roles se guardan completos (ROLE_CLIENTE, ROLE_ADMIN): van como authorities.
            .authorities(account.getRoles().toArray(String[]::new))
            .disabled(!account.isEnabled())
            .build();
    }
}
