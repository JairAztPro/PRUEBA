import getpass
import json
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

BASE = "http://127.0.0.1:8080"


def request(path, method="GET", payload=None, token=None):
    headers = {"Accept": "application/json"}
    body = None
    if payload is not None:
        headers["Content-Type"] = "application/json"
        body = json.dumps(payload).encode("utf-8")
    if token is not None:
        headers["Authorization"] = "Bearer " + token
    req = Request(BASE + path, data=body, headers=headers, method=method)
    try:
        with urlopen(req, timeout=5) as response:
            return response.status, response.read()
    except HTTPError as error:
        return error.code, error.read()


try:
    name = input("Usuario de laboratorio: ")
    password = getpass.getpass("Contraseña: ")
    status, body = request("/api/v1/auth/token", "POST",
                           {"username": name, "password": password})
    del password
    if status != 200:
        raise SystemExit(f"No se emitió el token. HTTP {status}")
    token = json.loads(body)["access_token"]
    status, _ = request("/api/v1/cursos")
    print("GET sin token:", status, "(esperado 401)")
    status, _ = request("/api/v1/cursos", token=token)
    print("GET con token:", status, "(esperado 200)")
    course_id = input("ID del curso (Enter para omitir): ").strip()
    if course_id:
        if not course_id.isascii() or not course_id.isdecimal():
            raise SystemExit("Ingresa un ID numérico positivo.")
        if len(course_id) > 19 or not 1 <= int(course_id) < 2**63:
            raise SystemExit("Ingresa un ID numérico válido.")
        status, detail = request(
            f"/api/v1/cursos/{int(course_id)}", token=token
        )
        print("GET detalle:", status)
        if status == 200:
            course = json.loads(detail)
            for field in ("id", "titulo", "horas", "categoriaNombre"):
                print(f"{field}: {course[field]}")
    status, _ = request("/api/v1/cursos/resumen", token=token)
    print("GET resumen con token:", status, "(esperado 200)")
    status, _ = request("/api/v1/cursos", "POST", {}, token)
    print("POST vacío:", status, "(USER: 403; ADMIN: 400)")
    del token
except URLError:
    raise SystemExit("No se pudo conectar al servidor local")
