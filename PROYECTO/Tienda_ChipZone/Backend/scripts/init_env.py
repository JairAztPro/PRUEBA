"""Crea Backend/.env con claves aleatorias para Docker (guía integradora, capítulos 6 y 14).

Uso (desde la carpeta Backend):  python scripts/init_env.py

- No modifica un .env existente: si ya lo tienes, no lo regenera (cambiaría claves ya usadas por MySQL).
- No imprime ninguna clave. Para ver la del administrador, abre .env localmente.
- .env está en .gitignore: nunca lo subas a Git ni lo pegues en un chat.
"""
import base64
import os
import secrets
import sys
from pathlib import Path

ENV = Path(__file__).resolve().parent.parent / ".env"

if ENV.exists():
    print(".env ya existe; no se modifica.")
    sys.exit(1)

contenido = "\n".join([
    "# Generado por scripts/init_env.py. No subir a Git.",
    "DB_USER=chipzone_app",
    f"DB_PASSWORD={secrets.token_hex(18)}",
    f"MYSQL_ROOT_PASSWORD={secrets.token_hex(24)}",
    "# Cuenta 'admin' del panel: se crea al primer arranque con esta clave",
    f"CHIPZONE_ADMIN_PASSWORD={secrets.token_hex(16)}",
    "# Clave HS256 de los tokens (32 bytes en Base64)",
    f"CHIPZONE_JWT_SECRET_B64={base64.b64encode(secrets.token_bytes(32)).decode()}",
    "",
])
ENV.write_text(contenido, encoding="utf-8")
try:
    os.chmod(ENV, 0o600)  # en Linux/macOS: solo el dueño puede leerlo
except OSError:
    pass
print(f"Archivo .env creado en {ENV}. No lo subas a Git.")
