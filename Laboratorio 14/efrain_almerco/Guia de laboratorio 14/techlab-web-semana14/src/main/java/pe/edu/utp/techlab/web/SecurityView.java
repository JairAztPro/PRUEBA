package pe.edu.utp.techlab.web;

/** Estado mínimo de seguridad que necesitan las vistas. */
public record SecurityView(boolean authenticated,
                           String username, boolean admin) {
    public static SecurityView anonymous() {
        return new SecurityView(false, "", false);
    }

    /** Reto semana 14: etiqueta comprensible del rol, sin exponer nombres internos (ROLE_*). */
    public String roleLabel() {
        if (!authenticated) {
            return "";
        }
        return admin ? "Administrador" : "Estudiante";
    }
}
