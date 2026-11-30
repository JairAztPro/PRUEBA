package pe.edu.utp.chipzone.exception;

public class CorreoYaRegistradoException extends RuntimeException {
    public CorreoYaRegistradoException() {
        super("Ya existe una cuenta con ese correo");
    }
}
