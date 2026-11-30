// Pruebas del filtro con el ejecutor nativo de Node: node --test tests/
const test = require("node:test");
const assert = require("node:assert/strict");
const { normalizar, coincide } = require("../js/filtro.js");

test("ignora tildes y mayúsculas", () => assert.ok(coincide("Audífonos JBL", "AUDIFONOS")));
test("busca por marca en minúsculas", () => assert.ok(coincide("Logitech G502", "logitech")));
test("consulta vacía muestra todo", () => assert.ok(coincide("Echo Dot", "  ")));
test("consulta sin coincidencia", () => assert.equal(coincide("Echo Dot", "laptop"), false));
test("normaliza nulos y espacios", () => assert.equal(normalizar(null), ""));
test("la ñ se compara como n (Diseño = diseno)", () => assert.equal(normalizar("Diseño"), "diseno"));
