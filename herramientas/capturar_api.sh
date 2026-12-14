#!/usr/bin/env bash
# Guarda en capturas/ peticiones curl REALES a la API y sus respuestas (informe de la Semana 04).
# Requiere el backend en marcha con datos demo y la variable JWT_SECRETO. Uso: ./capturar_api.sh
set -euo pipefail
cd "$(dirname "$0")"
PY="${PYTHON:-$LOCALAPPDATA/Programs/Python/Python314/python.exe}"; export PYTHONIOENCODING=utf-8
TOKEN="$("$PY" token_demo.py 2 | tr -d '\r')"; TOKEN_ADMIN="$("$PY" token_demo.py 1 | tr -d '\r')"; export TOKEN TOKEN_ADMIN
OUT="$PWD/capturas"; cd "$(mktemp -d)"
echo '{"titulo":"Spring Boot básico","nivel":"INTERMEDIO","duracionMin":120,"categoriaId":1,"etiquetas":"spring, java"}' > curso.json
echo '{"titulo":"Spring Boot básico con MySQL","nivel":"INTERMEDIO","duracionMin":180,"categoriaId":1,"etiquetas":"spring, java, mysql"}' > curso_editado.json
echo '{"titulo":"","nivel":"PRINCIPIANTE","categoriaId":1,"imagenUrl":"javascript:alert(1)"}' > curso_invalido.json
paso() { # $1 = comando, $2 = archivo con el cuerpo
  echo "\$ $1"; if [ -n "${2:-}" ]; then echo "# $2:"; cat "$2"; fi
  eval "$1 -s -o cuerpo.txt -w '%{http_code}'" > codigo.txt; echo "HTTP $(cat codigo.txt)"
  if [ -s cuerpo.txt ]; then "$PY" -c "import json;print(json.dumps(json.load(open('cuerpo.txt',encoding='utf-8')),ensure_ascii=False,indent=2))"; fi
  rm -f cuerpo.txt; echo
}
A='-H "Authorization: Bearer $TOKEN"'; J='-H "Content-Type: application/json"'; U=${API_URL:-http://localhost:8080}/api/cursos
paso "curl -X POST $U $A $J -d @curso.json" curso.json > "$OUT/api_crear_curso.txt"
ID=$(grep -m1 -o '"id": [0-9]*' "$OUT/api_crear_curso.txt" | grep -o '[0-9]*')
{ paso "curl $U?texto=Spring $A"; paso "curl -X PUT $U/$ID $A $J -d @curso_editado.json" curso_editado.json; } > "$OUT/api_actualizar_curso.txt"
{ paso "curl -X DELETE $U/$ID $A"; paso "curl $U/$ID $A"; } > "$OUT/api_eliminar_curso.txt"
paso "curl -X POST $U $A $J -d @curso_invalido.json" curso_invalido.json > "$OUT/api_validacion.txt"
paso "curl -X POST $U/3/publicar -H \"Authorization: Bearer \$TOKEN_ADMIN\"" > "$OUT/api_regla_negocio.txt"
grep -h HTTP "$OUT"/api_*.txt | tr '\n' ' '; echo
