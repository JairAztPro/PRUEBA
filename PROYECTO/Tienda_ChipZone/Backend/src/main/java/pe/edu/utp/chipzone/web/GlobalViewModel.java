package pe.edu.utp.chipzone.web;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Traduce Authentication a datos de presentación para todas las vistas Thymeleaf. */
@ControllerAdvice(annotations = org.springframework.stereotype.Controller.class)
public class GlobalViewModel {
    @ModelAttribute("security")
    public SecurityView security(Authentication authentication) {
        boolean autenticado = authentication != null
            && authentication.isAuthenticated()
            && !(authentication instanceof AnonymousAuthenticationToken);
        if (!autenticado) {
            return SecurityView.anonymous();
        }
        boolean admin = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return new SecurityView(true, authentication.getName(), admin);
    }
}
