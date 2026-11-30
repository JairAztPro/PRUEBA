"""Smoke test de ChipZone contra una instancia EN EJECUCIÓN (guía integradora, capítulo 16).

Uso, con el backend encendido, desde la carpeta Backend:
    python scripts/smoke.py            (Docker: toma las claves de Backend/.env)
    python scripts/smoke.py --xampp    (XAMPP o JAR local: ignora .env y pide la clave del admin)

Comprueba salud, JWT (sin token, token falso, vencido, emisor y audiencia ajenos), permisos por rol,
validación, CRUD completo, nombre repetido, CORS, login web con CSRF y logout.
- Crea y borra un producto temporal. Registra un cliente temporal smoke_<id>@chipzone.test
  (queda en app_users: no hay endpoint para borrar cuentas).
- Lee la clave del admin y la del JWT de las variables de entorno o de Backend/.env; si falta la del
  admin, la pide sin mostrarla. Si falta la del JWT, omite las pruebas de tokens falsificados.
- Nunca imprime claves ni tokens. Usar solo en una instancia de laboratorio.
"""
import base64
import getpass
import hashlib
import hmac
import http.cookiejar
import json
import os
import re
import sys
import time
import urllib.error
import urllib.request
import uuid
from pathlib import Path
from urllib.parse import urlencode

BASE = os.getenv("BASE_URL", "http://127.0.0.1:8080").rstrip("/")
ORIGEN_TIENDA = "http://127.0.0.1:5501"
ISSUER, AUDIENCE = "https://chipzone.local", "chipzone-tienda"


def leer_env():
    """Variables de Backend/.env sin exportarlas ni imprimirlas."""
    valores = {}
    archivo = Path(__file__).resolve().parent.parent / ".env"
    if archivo.exists():
        for linea in archivo.read_text(encoding="utf-8").splitlines():
            if "=" in linea and not linea.lstrip().startswith("#"):
                clave, valor = linea.split("=", 1)
                valores[clave.strip()] = valor.strip()
    return valores


ENV = {} if "--xampp" in sys.argv else leer_env()
def secreto(nombre):
    return os.getenv(nombre) or ENV.get(nombre)


pasos = 0
def ok(texto):
    global pasos
    pasos += 1
    print(f"  OK  {texto}")


def falla(texto):
    print(f"  FALLA  {texto}")
    sys.exit(1)


def llamar(metodo, ruta, datos=None, token=None, cabeceras=None):
    h = {"Accept": "application/json", **(cabeceras or {})}
    if datos is not None:
        h["Content-Type"] = "application/json"
    if token:
        h["Authorization"] = "Bearer " + token
    url = ruta if ruta.startswith("http") else BASE + ruta
    cuerpo = None if datos is None else json.dumps(datos).encode()
    req = urllib.request.Request(url, data=cuerpo, headers=h, method=metodo)
    try:
        with urllib.request.urlopen(req, timeout=15) as r:
            return r.status, r.read().decode(), r.headers
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode(errors="replace"), e.headers
    except urllib.error.URLError as e:
        falla(f"No se pudo conectar con {BASE} ({e.reason}). ¿Está encendido el backend?")


def esperar(codigo, resultado, texto):
    if resultado[0] != codigo:
        falla(f"{texto}: se esperaba {codigo} y llegó {resultado[0]} {resultado[1][:300]}")
    ok(f"{texto} -> {codigo}")
    return resultado


def token(usuario, clave):
    r = esperar(200, llamar("POST", "/api/v1/auth/login", {"username": usuario, "password": clave}),
                f"Login API de {'admin' if '@' not in usuario else 'cliente'}")
    return json.loads(r[1])["access_token"]


def firmar(**cambios):
    """Token de prueba firmado con la clave LOCAL, para casos inválidos a propósito."""
    def b64(raw):
        return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()
    ahora = int(time.time())
    claims = {"iss": ISSUER, "aud": [AUDIENCE], "sub": "smoke@chipzone.test",
              "iat": ahora, "exp": ahora + 600, "roles": ["ROLE_CLIENTE"]}
    claims.update(cambios)
    cuerpo = ".".join(b64(json.dumps(p, separators=(",", ":")).encode())
                      for p in [{"alg": "HS256", "typ": "JWT"}, claims])
    clave = base64.b64decode(secreto("CHIPZONE_JWT_SECRET_B64"))
    return cuerpo + "." + b64(hmac.new(clave, cuerpo.encode(), hashlib.sha256).digest())


print(f"Smoke test contra {BASE}")

# 1. Salud y autenticación
esperar(200, llamar("GET", "/actuator/health"), "Salud del backend")
esperar(401, llamar("GET", "/api/v1/productos/resumen"), "Resumen sin token")
esperar(401, llamar("GET", "/api/v1/productos/resumen", token="no.es.un-token"), "Resumen con token falso")
esperar(401, llamar("POST", "/api/v1/auth/login", {"username": "admin", "password": "incorrecta-123"}),
        "Login con clave equivocada")

# 2. Cuentas: cliente temporal y admin
clave_admin = secreto("CHIPZONE_ADMIN_PASSWORD") or getpass.getpass("Clave de admin: ")
correo = f"smoke_{uuid.uuid4().hex[:8]}@chipzone.test"
clave_cliente = "Smoke-" + uuid.uuid4().hex[:12]
esperar(201, llamar("POST", "/api/v1/auth/registro",
                    {"nombre": "Smoke Test", "correo": correo, "password": clave_cliente}),
        "Registro de cliente temporal")
cliente = token(correo, clave_cliente)
admin = token("admin", clave_admin)

# 3. Tokens falsificados (requieren la clave local del JWT)
if secreto("CHIPZONE_JWT_SECRET_B64"):
    ahora = int(time.time())
    for nombre, t in [("vencido", firmar(iat=ahora - 1200, exp=ahora - 120)),
                      ("de otro emisor", firmar(iss="https://otro.local")),
                      ("de otra audiencia", firmar(aud=["otra-api"])),
                      ("con rol inventado", firmar(roles=["ROLE_ROOT"]))]:
        esperar(401, llamar("GET", "/api/v1/productos/resumen", token=t), f"Token {nombre}")
else:
    print("  OMITIDO  tokens falsificados: falta CHIPZONE_JWT_SECRET_B64 (el backend usa una clave temporal)")

# 4. Lectura y permisos
esperar(200, llamar("GET", "/api/v1/productos"), "Catálogo público sin token")
r = esperar(200, llamar("GET", "/api/v1/productos/resumen", token=cliente), "Resumen con token de cliente")
if json.loads(r[1])["total"] < 1:
    falla("El resumen no tiene productos")
datos = {"nombre": "Smoke " + uuid.uuid4().hex[:8], "marca": "msi", "categoriaId": 1, "precio": 10, "stock": True}
esperar(403, llamar("POST", "/api/v1/productos", datos, cliente), "Cliente intenta crear")
esperar(400, llamar("POST", "/api/v1/productos", {}, admin), "Admin con cuerpo vacío")
esperar(400, llamar("POST", "/api/v1/productos", dict(datos, categoriaId=999999), admin),
        "Admin con categoría inexistente")

# 5. CRUD completo y nombre repetido
r = esperar(201, llamar("POST", "/api/v1/productos", datos, admin), "Admin crea producto temporal")
ruta = r[2]["Location"]
try:
    esperar(200, llamar("GET", ruta), "Leer el producto creado")
    esperar(409, llamar("POST", "/api/v1/productos", dict(datos, nombre=datos["nombre"].upper()), admin),
            "Nombre repetido")
    esperar(200, llamar("PUT", ruta, dict(datos, precio=15), admin), "Admin actualiza el precio")
    if json.loads(llamar("GET", ruta)[1])["precio"] != 15:
        falla("El precio no se actualizó")
    ok("El cambio se ve en la API")
    esperar(403, llamar("DELETE", ruta, token=cliente), "Cliente intenta borrar")
finally:
    esperar(204, llamar("DELETE", ruta, token=admin), "Admin borra el producto temporal")
esperar(404, llamar("GET", ruta), "Producto borrado ya no existe")

# 6. CORS para la tienda (Live Server)
r = llamar("OPTIONS", "/api/v1/auth/login",
           cabeceras={"Origin": ORIGEN_TIENDA, "Access-Control-Request-Method": "POST",
                      "Access-Control-Request-Headers": "content-type"})
if r[0] != 200 or r[2].get("Access-Control-Allow-Origin") != ORIGEN_TIENDA:
    falla(f"CORS para {ORIGEN_TIENDA}: {r[0]}")
ok(f"CORS permite la tienda ({ORIGEN_TIENDA})")

# 7. Panel web: cookies, CSRF y logout (sin JWT)
navegador = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
def pagina(ruta, formulario=None):
    cuerpo = None if formulario is None else urlencode(formulario).encode()
    try:
        with navegador.open(BASE + ruta, cuerpo, timeout=15) as r:
            return r.status, r.read().decode(), r.geturl()
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode(errors="replace"), e.geturl()

def csrf(html):
    m = re.search(r'name="_csrf"[^>]*value="([^"]+)"', html)
    if not m:
        falla("La página no trae token CSRF")
    return m.group(1)

estado, html, url = pagina("/admin/productos")
if not url.endswith("/login"):
    falla(f"Sin sesión, /admin/productos debía llevar a /login y llevó a {url}")
ok("Panel sin sesión redirige a /login")
estado, html, url = pagina("/login", {"username": "admin", "password": clave_admin, "_csrf": csrf(html)})
if estado != 200 or not url.endswith("/admin/productos"):
    falla(f"Login web del admin: {estado} {url}")
ok("Login web del admin con CSRF")
estado, _, _ = pagina("/logout", {})
if estado != 403:
    falla(f"POST sin token CSRF debía dar 403 y dio {estado}")
ok("POST sin token CSRF -> 403")
estado, html, _ = pagina("/perfil")
estado, html, url = pagina("/logout", {"_csrf": csrf(html)})
if not url.endswith("/login?logout"):
    falla(f"Logout debía volver a /login?logout y fue a {url}")
ok("Logout con CSRF vuelve al login")
if not pagina("/admin/productos")[2].endswith("/login"):
    falla("Después del logout el panel sigue accesible")
ok("Después del logout el panel pide login otra vez")

print(f"PASS: {pasos} comprobaciones (salud, JWT, roles, validación, CRUD, 409, CORS, sesión, CSRF y logout)")
print(f"Nota: quedó la cuenta temporal {correo} en app_users.")
