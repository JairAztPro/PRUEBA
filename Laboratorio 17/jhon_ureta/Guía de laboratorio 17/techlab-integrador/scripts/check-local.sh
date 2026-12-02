#!/usr/bin/env bash
set -euo pipefail
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
javac -d "$out" src/main/java/pe/edu/utp/techlab/domain/CourseRules.java tests/RulesCheck.java
java -cp "$out" RulesCheck
node --test tests/filter.test.mjs
python3 -m py_compile scripts/smoke.py scripts/init-env.py
