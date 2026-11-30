"use strict";

// Búsqueda de texto sin depender de tildes ni mayúsculas (guía integradora, capítulo 4).
// Funciones puras: no tocan el DOM, así que se prueban con Node (tests/filtro.test.cjs).
// "audifonos" encuentra "Audífonos"; "LOGITECH" encuentra "logitech".
const Filtro = (() => {
  function normalizar(valor) {
    return String(valor ?? "")
      .normalize("NFD")
      .replace(/\p{M}/gu, "") // quita los acentos que NFD separó de cada letra
      .toLocaleLowerCase("es")
      .trim();
  }

  /** true si `texto` contiene `consulta`; una consulta vacía coincide con todo. */
  function coincide(texto, consulta) {
    return normalizar(texto).includes(normalizar(consulta));
  }

  return { normalizar, coincide };
})();

// En el navegador queda como global; en Node se exporta para las pruebas.
if (typeof module !== "undefined" && module.exports) {
  module.exports = Filtro;
}
