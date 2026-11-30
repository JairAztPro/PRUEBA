package pe.edu.utp.chipzone.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public record Especificacion(String clave, String valor) {
}