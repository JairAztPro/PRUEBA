"""Verificación rápida SIN Spring ni base de datos (guía integradora, capítulo 15).

Uso (desde la carpeta Backend):  python scripts/check_local.py
Necesita JDK (javac/java) y Node 22+. PyYAML es opcional (si falta, omite la lectura de YAML).

Comprueba: reglas de dominio (ProductoRules), filtro de la tienda (Node), sintaxis de los JS,
sintaxis de los scripts Python, pom.xml y archivos compose. No reemplaza a "mvnw clean verify".
"""
import py_compile
import shutil
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

BACKEND = Path(__file__).resolve().parent.parent
FRONTEND = BACKEND.parent / "Frontend"


def correr(*comando, cwd=BACKEND):
    r = subprocess.run(comando, cwd=cwd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r.returncode != 0:
        print(r.stdout + r.stderr)
        sys.exit(f"FALLA: {' '.join(map(str, comando))}")
    return r.stdout


for herramienta in ("javac", "java", "node"):
    if not shutil.which(herramienta):
        sys.exit(f"FALLA: no se encontró '{herramienta}' en el PATH")

# 1. Reglas de dominio compiladas y ejecutadas solo con el JDK
with tempfile.TemporaryDirectory() as tmp:
    correr("javac", "-d", tmp, "src/main/java/pe/edu/utp/chipzone/entity/ProductoRules.java", "tests/RulesCheck.java")
    print(correr("java", "-cp", tmp, "RulesCheck").strip())

# 2. Filtro de la tienda con el ejecutor de pruebas de Node
salida = correr("node", "--test", "--test-reporter=tap", str(FRONTEND / "tests" / "filtro.test.cjs"))
resumen = [l for l in salida.splitlines() if l.startswith(("# pass", "# fail"))]
print("PASS: filtro de la tienda (" + ", ".join(l[2:] for l in resumen) + ")")

# 3. Sintaxis de todos los JavaScript del frontend
js = sorted((FRONTEND / "js").glob("*.js"))
for archivo in js:
    correr("node", "--check", str(archivo))
print(f"PASS: sintaxis de {len(js)} archivos JavaScript")

# 4. Sintaxis de los scripts Python y del pom.xml
for archivo in (BACKEND / "scripts").glob("*.py"):
    py_compile.compile(str(archivo), doraise=True)
ET.parse(BACKEND / "pom.xml")
print("PASS: scripts Python y pom.xml legibles")

# 5. Archivos compose (si PyYAML está instalado)
try:
    import yaml
    for nombre in ("compose.yaml", "compose.deploy.yaml"):
        yaml.safe_load((BACKEND / nombre).read_text(encoding="utf-8"))
    print("PASS: compose.yaml y compose.deploy.yaml legibles")
except ImportError:
    print("OMITIDO: lectura de YAML (instala PyYAML con: pip install pyyaml)")

print("Verificación local completa. Falta 'mvnw clean verify' para Spring, MySQL y seguridad.")
