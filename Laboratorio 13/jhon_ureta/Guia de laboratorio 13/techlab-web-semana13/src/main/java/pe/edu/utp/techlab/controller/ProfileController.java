package pe.edu.utp.techlab.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Reto semana 13: página privada "Mi sesión".
 * No necesita lógica propia: la protege anyRequest().authenticated() y el nombre
 * llega a la vista mediante el atributo global "security" (GlobalViewModel).
 */
@Controller
public class ProfileController {

    @GetMapping("/perfil")
    public String perfil() {
        return "perfil";
    }
}
