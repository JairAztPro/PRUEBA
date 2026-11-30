"use strict";

const API_URL = "http://127.0.0.1:8080"; // el backend escucha solo en 127.0.0.1 (BIND_ADDRESS)

async function obtenerProductos(q = "", categoria = "") {
  const parametros = new URLSearchParams({ q, categoria });
  const respuesta = await fetch(`${API_URL}/api/v1/productos?${parametros}`, {
    headers: { Accept: "application/json" }
  });
  if (!respuesta.ok) {
    throw new Error(`HTTP ${respuesta.status}`);
  }
  return respuesta.json();
}

// Precio final = precio de lista menos el porcentaje de descuento (si tiene).
// Ejemplo: precio 899 con 20% de descuento -> 719.
function precioFinal(producto) {
  const descuento = Number(producto.descuento) || 0;
  if (descuento <= 0) {
    return producto.precio;
  }
  return Math.round(producto.precio * (100 - descuento) / 100);
}

// ---------------------------------------------------------------------------
// Imagenes de producto
// Las URLs vienen de la API (tabla producto_imagenes). Las fotos propias las
// sirve el backend en /img/productos/..., por eso las rutas que empiezan con "/"
// se completan con la direccion del backend.
// ---------------------------------------------------------------------------
// Icono de reemplazo cuando un producto no tiene ninguna imagen disponible
const ICONOS_CATEGORIA = {
  laptops: "bi-laptop",
  computadoras: "bi-pc-display",
  celulares: "bi-phone",
  accesorios: "bi-headset",
  gaming: "bi-motherboard"
};

/**
 * Imagenes que debe mostrar un producto, como URLs completas.
 * Puede devolver [] (entonces se usa el icono de su categoria).
 */
function imagenesProducto(producto) {
  return (producto.imagenes ?? [])
    .map((url) => (url.startsWith("/") ? API_URL + url : url))
    .filter((url) => /^https?:\/\//i.test(url));
}

function iconoCategoria(producto) {
  return ICONOS_CATEGORIA[producto.categoria] ?? "bi-box-seam";
}

// Si una imagen falla al cargar, se reemplaza por el icono de su categoria
document.addEventListener("error", (evento) => {
  const img = evento.target;
  if (!(img instanceof HTMLImageElement) || !img.dataset.icono) return;
  const icono = document.createElement("i");
  icono.className = `bi ${img.dataset.icono} imagen-reemplazo`;
  icono.setAttribute("aria-hidden", "true");
  img.replaceWith(icono);
}, true);

