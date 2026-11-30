package pe.edu.utp.chipzone.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Solo muestra la vista; el POST /login lo procesa UsernamePasswordAuthenticationFilter. */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }
}
