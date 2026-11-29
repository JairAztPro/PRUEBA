package pe.edu.utp.techlab.web;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@ControllerAdvice
public class GlobalViewModel {
 @ModelAttribute("security") public SecurityView security(Authentication authentication) {
   return authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)
      ? new SecurityView(true, authentication.getName()) : SecurityView.anonymous();
 }
}
