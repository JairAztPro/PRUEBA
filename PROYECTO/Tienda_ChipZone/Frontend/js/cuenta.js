"use strict";

// Página "Mi cuenta": sin sesión muestra ingreso y registro; con sesión, los datos de la cuenta.
document.addEventListener("DOMContentLoaded", () => {
  const anioSpan = document.getElementById("anioActual");
  if (anioSpan) anioSpan.textContent = new Date().getFullYear();

  const panelInvitado = document.getElementById("panelInvitado");
  const panelCuenta = document.getElementById("panelCuenta");
  const ETIQUETAS_ROL = { CLIENTE: "Cliente", ADMIN: "Administrador" };

  async function pintar() {
    const usuario = Sesion.actual();
    panelInvitado?.classList.toggle("d-none", Boolean(usuario));
    panelCuenta?.classList.toggle("d-none", !usuario);
    if (!usuario) return;

    // Datos inmediatos del token y luego confirmados por el backend
    mostrar(usuario.nombre, usuario.correo, "Cliente");
    const cuenta = await Sesion.cuenta();
    if (cuenta) {
      mostrar(cuenta.nombre, cuenta.correo, cuenta.roles.map((r) => ETIQUETAS_ROL[r] ?? r).join(", "));
    }
  }

  function mostrar(nombre, correo, rol) {
    // textContent: los datos nunca se interpretan como HTML
    document.getElementById("cuentaNombre").textContent = nombre;
    document.getElementById("cuentaCorreo").textContent = correo;
    document.getElementById("cuentaRol").textContent = rol;
  }

  document.getElementById("btnCerrarSesion")?.addEventListener("click", () => Sesion.cerrar());
  document.addEventListener("sesion:cambio", pintar);
  pintar();
});
