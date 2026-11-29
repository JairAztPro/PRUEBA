package pe.edu.utp.techlab.web;

/** Estado mínimo de seguridad que necesitan las vistas. */
public record SecurityView(
    boolean authenticated,
    String username
) {
    public static SecurityView anonymous() {
        return new SecurityView(false, "");
    }
}
