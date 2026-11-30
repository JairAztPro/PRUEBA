package pe.edu.utp.chipzone.security.model;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_users")
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Correo del cliente o nombre de la cuenta administradora. Siempre en minúsculas. */
    @Column(nullable = false, unique = true, length = 120)
    private String username;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "creado_en", insertable = false, updatable = false)
    private Instant creadoEn;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "app_user_roles",
        joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role", nullable = false, length = 32)
    private Set<String> roles = new HashSet<>();

    protected UserAccount() {}

    /** Recibe siempre un hash BCrypt, nunca una contraseña sin procesar. */
    public UserAccount(String username, String nombre, String passwordHash, Rol rol) {
        this.username = username;
        this.nombre = nombre;
        this.passwordHash = passwordHash;
        this.enabled = true;
        this.roles = new HashSet<>(Set.of(rol.authority()));
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getNombre() { return nombre; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isEnabled() { return enabled; }
    public Instant getCreadoEn() { return creadoEn; }
    public Set<String> getRoles() { return Set.copyOf(roles); }
}
