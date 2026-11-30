package pe.edu.utp.chipzone.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Retos de las semanas 13 y 14: página privada "Mi sesión".
 * La protege la regla anyRequest().authenticated() de la cadena web; los datos que muestra
 * (nombre y rol) vienen del modelo global "security" (GlobalViewModel), que los lee del SecurityContext.
 */
@Controller
public class PerfilController {

    @GetMapping("/perfil")
    public String perfil() {
        return "perfil";
    }
}
