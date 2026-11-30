package pe.edu.utp.chipzone.exception;

public class RegistroInvalidoException extends RuntimeException {
    private final String campo;

    public RegistroInvalidoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
