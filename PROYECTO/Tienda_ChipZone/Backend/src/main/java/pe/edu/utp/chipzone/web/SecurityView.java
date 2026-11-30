package pe.edu.utp.chipzone.web;

/** Estado mínimo de seguridad que necesitan las vistas del panel. */
public record SecurityView(boolean authenticated, String username, boolean admin) {
    public static SecurityView anonymous() {
        return new SecurityView(false, "", false);
    }

    /** Etiqueta legible del rol, sin exponer nombres internos (ROLE_*). */
    public String roleLabel() {
        if (!authenticated) {
            return "";
        }
        return admin ? "Administrador" : "Cliente";
    }
}
