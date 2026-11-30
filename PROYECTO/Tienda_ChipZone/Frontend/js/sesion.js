"use strict";

// Sesión de clientes de ChipZone contra el backend (Spring Security + JWT).
// - Registro:  POST /api/v1/auth/registro  -> crea una cuenta CLIENTE (la clave se guarda como BCrypt)
// - Ingreso:   POST /api/v1/auth/login     -> devuelve un token JWT firmado (dura 2 horas)
// - Mi cuenta: GET  /api/v1/auth/yo        -> datos de la cuenta, con "Authorization: Bearer <token>"
// El navegador solo guarda el token, nunca la contraseña.
const Sesion = (() => {
    const CLAVE_TOKEN = "chipzone_token";

    function leerToken() {
        return sessionStorage.getItem(CLAVE_TOKEN) ?? localStorage.getItem(CLAVE_TOKEN);
    }

    // El payload del JWT es JSON en Base64URL. Leerlo aquí solo sirve para mostrar datos;
    // quien valida la firma y el vencimiento es el backend en cada solicitud.
    function leerPayload(token) {
        try {
            const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
            const json = decodeURIComponent(Array.from(atob(base64),
                (c) => "%" + c.charCodeAt(0).toString(16).padStart(2, "0")).join(""));
            return JSON.parse(json);
        } catch {
            return null;
        }
    }

    function cerrar() {
        sessionStorage.removeItem(CLAVE_TOKEN);
        localStorage.removeItem(CLAVE_TOKEN);
        document.dispatchEvent(new CustomEvent("sesion:cambio"));
    }

    /** Usuario con sesión vigente ({nombre, correo, roles}) o null. */
    function actual() {
        const token = leerToken();
        if (!token) return null;
        const datos = leerPayload(token);
        if (!datos || !datos.exp || datos.exp * 1000 <= Date.now()) {
            sessionStorage.removeItem(CLAVE_TOKEN);
            localStorage.removeItem(CLAVE_TOKEN);
            return null;
        }
        return { nombre: datos.nombre ?? datos.sub, correo: datos.sub, roles: datos.roles ?? [] };
    }

    /** Cabecera Authorization para llamadas a la API que exigen sesión. */
    function cabeceraAuth() {
        const token = actual() ? leerToken() : null;
        return token ? { Authorization: `Bearer ${token}` } : {};
    }

    async function enviar(ruta, cuerpo) {
        try {
            return await fetch(`${API_URL}${ruta}`, {
                method: "POST",
                headers: { "Content-Type": "application/json", Accept: "application/json" },
                body: JSON.stringify(cuerpo)
            });
        } catch {
            return null; // backend apagado o sin red
        }
    }

    const SIN_SERVIDOR = "No se pudo conectar con el servidor. ¿Está encendido el backend?";

    async function iniciar(correo, pass, recordar) {
        const respuesta = await enviar("/api/v1/auth/login", { username: correo, password: pass });
        if (!respuesta) return { ok: false, error: SIN_SERVIDOR };
        if (respuesta.status === 401 || respuesta.status === 400) {
            // Mismo mensaje si falla el correo o la contraseña: no revela qué correos existen
            return { ok: false, error: "Correo o contraseña incorrectos. Si no tienes cuenta, crea una." };
        }
        if (!respuesta.ok) return { ok: false, error: "No se pudo iniciar sesión. Inténtalo otra vez." };

        const { access_token: token } = await respuesta.json();
        const datos = leerPayload(token);
        // Las cuentas ADMIN son del panel, no de la tienda (una cuenta = un rol)
        if (!datos?.roles?.includes("ROLE_CLIENTE")) {
            return { ok: false, error: "Esta cuenta es del panel de administración. Ingresa en " + API_URL + "/login" };
        }
        sessionStorage.removeItem(CLAVE_TOKEN);
        localStorage.removeItem(CLAVE_TOKEN);
        (recordar ? localStorage : sessionStorage).setItem(CLAVE_TOKEN, token);
        document.dispatchEvent(new CustomEvent("sesion:cambio"));
        return { ok: true, usuario: actual() };
    }

    async function registrar({ nombre, correo, pass }) {
        const respuesta = await enviar("/api/v1/auth/registro", { nombre, correo, password: pass });
        if (!respuesta) return { ok: false, error: SIN_SERVIDOR };
        if (respuesta.status === 409) return { ok: false, error: "Ya existe una cuenta con ese correo." };
        if (respuesta.status === 400) {
            const problema = await respuesta.json().catch(() => ({}));
            const primero = Object.values(problema.errors ?? {})[0]?.[0];
            return { ok: false, error: primero ?? "Revisa los datos del formulario." };
        }
        if (!respuesta.ok) return { ok: false, error: "No se pudo crear la cuenta. Inténtalo otra vez." };
        // La cuenta nueva entra directamente
        return iniciar(correo, pass, false);
    }

    /** Datos de la cuenta según el backend; null si el token ya no es válido. */
    async function cuenta() {
        if (!actual()) return null;
        try {
            const respuesta = await fetch(`${API_URL}/api/v1/auth/yo`, {
                headers: { Accept: "application/json", ...cabeceraAuth() }
            });
            if (respuesta.status === 401) {
                cerrar(); // token vencido o firmado con otra clave (backend reiniciado)
                return null;
            }
            return respuesta.ok ? respuesta.json() : null;
        } catch {
            return null;
        }
    }

    return { actual, registrar, iniciar, cerrar, cuenta, cabeceraAuth };
})();

(function conectarInterfaz() {
    const modal = document.getElementById("loginModal");
    const botonIniciar = document.querySelector('[data-bs-target="#loginModal"]');

    // Cabecera: "Iniciar Sesión" si no hay sesión; saludo y "Cerrar sesión" si la hay
    function pintarCabecera() {
        if (!botonIniciar) return;
        document.getElementById("zonaSesion")?.remove();
        const usuario = Sesion.actual();
        botonIniciar.classList.toggle("d-none", Boolean(usuario));
        if (!usuario) return;

        const zona = document.createElement("div");
        zona.id = "zonaSesion";
        zona.className = "d-flex align-items-center gap-2";

        const saludo = document.createElement("span");
        saludo.className = "text-light";
        saludo.textContent = `Hola, ${usuario.nombre}`; // textContent: el nombre nunca se interpreta como HTML

        const salir = document.createElement("button");
        salir.type = "button";
        salir.className = "btn btn-outline-light btn-sm";
        salir.textContent = "Cerrar sesión";
        salir.addEventListener("click", () => Sesion.cerrar());

        zona.append(saludo, salir);
        botonIniciar.after(zona);
    }

    function mostrarError(formulario, texto) {
        let aviso = formulario.querySelector("[data-aviso]");
        if (!aviso) {
            aviso = document.createElement("div");
            aviso.setAttribute("data-aviso", "");
            aviso.setAttribute("role", "alert");
            aviso.className = "alert alert-danger py-2 small";
            formulario.prepend(aviso);
        }
        aviso.textContent = texto;
    }

    const limpiarError = (formulario) => formulario.querySelector("[data-aviso]")?.remove();

    function ocupado(formulario, si) {
        const boton = formulario.querySelector('[type="submit"]');
        if (boton) boton.disabled = si;
        formulario.setAttribute("aria-busy", String(si));
    }

    function terminar(formulario) {
        formulario.reset();
        formulario.classList.remove("was-validated");
        if (modal && window.bootstrap) bootstrap.Modal.getInstance(modal)?.hide();
    }

    const formLogin = document.getElementById("formLogin");
    formLogin?.addEventListener("submit", async (e) => {
        e.preventDefault();
        limpiarError(formLogin);
        formLogin.classList.add("was-validated");
        if (!formLogin.checkValidity()) {
            formLogin.querySelector(":invalid")?.focus();
            return;
        }
        ocupado(formLogin, true);
        const resultado = await Sesion.iniciar(
            document.getElementById("loginEmail").value,
            document.getElementById("loginPass").value,
            document.getElementById("rememberMe")?.checked ?? false);
        ocupado(formLogin, false);
        if (!resultado.ok) {
            mostrarError(formLogin, resultado.error);
            return;
        }
        terminar(formLogin);
    });

    const formRegistro = document.getElementById("formRegistro");
    const regPass = document.getElementById("regPass");
    const regPass2 = document.getElementById("regPass2");
    const validarCoincidencia = () => regPass2?.setCustomValidity(
        regPass.value === regPass2.value ? "" : "Las contraseñas no coinciden.");
    regPass?.addEventListener("input", validarCoincidencia);
    regPass2?.addEventListener("input", validarCoincidencia);

    formRegistro?.addEventListener("submit", async (e) => {
        e.preventDefault();
        limpiarError(formRegistro);
        validarCoincidencia();
        formRegistro.classList.add("was-validated");
        if (!formRegistro.checkValidity()) {
            formRegistro.querySelector(":invalid")?.focus();
            return;
        }
        const nombre = [document.getElementById("regNombres").value, document.getElementById("regApellidos")?.value]
            .map((t) => (t ?? "").trim()).filter(Boolean).join(" ");
        ocupado(formRegistro, true);
        const resultado = await Sesion.registrar({
            nombre,
            correo: document.getElementById("regCorreo").value,
            pass: regPass.value,
        });
        ocupado(formRegistro, false);
        if (!resultado.ok) {
            mostrarError(formRegistro, resultado.error);
            return;
        }
        terminar(formRegistro); // la cuenta nueva ya queda con la sesión iniciada
    });

    document.addEventListener("sesion:cambio", pintarCabecera);
    pintarCabecera();
})();
