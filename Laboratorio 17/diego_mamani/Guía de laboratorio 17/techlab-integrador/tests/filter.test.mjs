import test from 'node:test'; import assert from 'node:assert/strict'; import {matches,normalize} from '../src/main/resources/static/js/filter.mjs';
test('tildes',()=>assert.ok(matches('Programación','PROGRAMACION')));test('vacío',()=>assert.ok(matches('Java',' ')));test('ausente',()=>assert.equal(matches('Java','Python'),false));test('nulo',()=>assert.equal(normalize(null),''));
