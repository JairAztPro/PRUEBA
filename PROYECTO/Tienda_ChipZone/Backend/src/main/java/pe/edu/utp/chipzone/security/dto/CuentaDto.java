package pe.edu.utp.chipzone.security.dto;

import java.util.List;

/** Datos públicos de la cuenta con sesión iniciada (GET /api/v1/auth/yo). */
public record CuentaDto(String correo, String nombre, List<String> roles) {}
