import pe.edu.utp.chipzone.entity.ProductoRules;

/** Comprobación de reglas sin Maven ni Spring (la usa scripts/check_local.py). */
public class RulesCheck {
    static void igual(Object a, Object b) {
        if (!a.equals(b)) throw new AssertionError(a + " != " + b);
    }
    static void rechaza(Runnable r) {
        try { r.run(); } catch (IllegalArgumentException e) { return; }
        throw new AssertionError("Se esperaba rechazo");
    }
    public static void main(String[] args) {
        igual(ProductoRules.normalizarNombre("  Java  "), "Java");
        igual(ProductoRules.normalizarMarca(" MSI "), "msi");
        igual(ProductoRules.normalizarNombreCompleto(" ", "Echo"), "Echo");
        igual(ProductoRules.validarPrecio(1_000_000), 1_000_000);
        rechaza(() -> ProductoRules.normalizarNombre(" "));
        rechaza(() -> ProductoRules.normalizarNombre("x".repeat(121)));
        rechaza(() -> ProductoRules.validarPrecio(0));
        rechaza(() -> ProductoRules.validarPrecio(1_000_001));
        rechaza(() -> ProductoRules.validarDescuento(101));
        System.out.println("PASS: 9 comprobaciones de reglas de dominio");
    }
}
