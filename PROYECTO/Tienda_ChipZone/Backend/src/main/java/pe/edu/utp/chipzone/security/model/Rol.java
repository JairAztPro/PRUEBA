package pe.edu.utp.chipzone.security.model;

/** Roles de ChipZone. En la base se guardan con el prefijo ROLE_ (authority de Spring Security). */
public enum Rol {
    CLIENTE,
    ADMIN;

    public String authority() {
        return "ROLE_" + name();
    }

    public static boolean esAuthorityValida(Object valor) {
        return CLIENTE.authority().equals(valor) || ADMIN.authority().equals(valor);
    }
}
