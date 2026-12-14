#!/usr/bin/env bash
# Compila y ejecuta cada programa del curso; guarda su salida real en salidas/<Programa>.txt.
# Si existe <Programa>.entrada, se usa como teclado y se escribe en la salida, como se verÃ­a en la consola.
set -euo pipefail
cd "$(dirname "$0")"
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}"
rm -rf clases salidas && mkdir -p clases/soporte salidas
# En Windows (Git Bash) el separador del classpath es «;».
SEP=":"; case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=";";; esac
"${JAVA_BIN}javac" -encoding UTF-8 -d clases/soporte soporte/Consola.java
for f in *.java; do
  p="${f%.java}"
  mkdir -p "clases/$p"
  "${JAVA_BIN}javac" -encoding UTF-8 -d "clases/$p" "$f"
  [ "$p" = "Adivina" ] && continue   # depende de un nÃºmero al azar: no se muestra salida fija
  if [ -f "$p.entrada" ]; then
    "${JAVA_BIN}java" -Dstdout.encoding=UTF-8 -cp "clases/$p${SEP}clases/soporte" Consola "$p" "$p.entrada" > "salidas/$p.txt"
  else
    "${JAVA_BIN}java" -Dstdout.encoding=UTF-8 -cp "clases/$p" "$p" > "salidas/$p.txt"
  fi
  echo "ok $p"
done
rm -rf clases
