#!/usr/bin/env bash
# Ejecuta el proyecto del curso de Spring Boot y guarda sus salidas REALES en salidas/:
#  1) levanta un MySQL 8.4 temporal en Docker (puerto 3310),
#  2) corre "mvn test" y "mvn package",
#  3) arranca el .jar y le hace peticiones con curl,
#  4) detiene todo y borra el contenedor.
# Uso (Git Bash):  ./herramientas/curso_spring/ejecutar.sh
set -uo pipefail
cd "$(dirname "$0")"
AQUI="$PWD"
SALIDAS="$AQUI/salidas"
MVN="${MVN:-/c/Program Files/NetBeans-25/netbeans/java/maven/bin/mvn}"
export JAVA_HOME="${JDK21:-/c/Program Files/Eclipse Adoptium/jdk-21.0.12.101-hotspot}"
export PATH="$JAVA_HOME/bin:$PATH"
NOMBRE=curso-spring-mysql
PUERTO_BD=3310
API=http://localhost:8081
rm -rf "$SALIDAS"; mkdir -p "$SALIDAS"

docker rm -f "$NOMBRE" >/dev/null 2>&1 || true
docker run -d --name "$NOMBRE" -p 127.0.0.1:$PUERTO_BD:3306 \
  -e MYSQL_ROOT_PASSWORD=raiz-temporal -e MYSQL_DATABASE=biblioteca \
  -e MYSQL_USER=biblioteca -e MYSQL_PASSWORD=clave-temporal -e TZ=America/Lima mysql:8.4 >/dev/null
for _ in $(seq 1 60); do
  docker logs "$NOMBRE" 2>&1 | grep -q "ready for connections.*port: 3306" && break; sleep 2
done

export DB_URL="jdbc:mysql://localhost:$PUERTO_BD/biblioteca?serverTimezone=America/Lima"
export DB_USUARIO=biblioteca DB_CLAVE=clave-temporal ADMIN_CLAVE=clave-del-curso LECTOR_CLAVE=lector-del-curso

cd biblioteca-api
# Pruebas: se guarda el resumen que imprime Maven (sin las líneas de descarga)
"$MVN" -B test > "$AQUI/mvn_test_completo.log" 2>&1
grep -E "Tests run:|BUILD|Running com" "$AQUI/mvn_test_completo.log" | sed 's/^\[INFO\] //; s/^\[ERROR\] //' > "$SALIDAS/mvn_test.txt"
"$MVN" -B -q -DskipTests package
ls -l target/biblioteca-api.jar | awk '{print $5, $9}' > "$SALIDAS/jar.txt"

java -jar target/biblioteca-api.jar > "$SALIDAS/arranque_completo.log" 2>&1 &
PID=$!
for _ in $(seq 1 60); do curl -s "$API/api/hola" >/dev/null && break; sleep 1; done
grep -E "Tomcat started|Started BibliotecaApplication" "$SALIDAS/arranque_completo.log" \
  | sed -E 's/^[0-9T:.+-]+ +//; s/ +--- \[[^]]*\] +/ /; s/\b[0-9]{3,6}\b ---//' > "$SALIDAS/arranque.txt"
rm -f "$SALIDAS/arranque_completo.log"

# pedir ARCHIVO "comando" : guarda el comando y la respuesta (cabecera de estado + cuerpo formateado)
pedir() {
  local archivo="$1"; shift
  {
    local cmd="curl" a
    for a in "$@"; do [[ "$a" == *" "* || "$a" == *"&"* ]] && cmd+=" \"$a\"" || cmd+=" $a"; done
    echo "\$ $cmd"
    curl -s -i "$@" | tr -d '\r' | awk 'NR==1{print; next} /^$/{cuerpo=1; next} cuerpo{print}' \
      | python -c "import sys,json
l=sys.stdin.read().split('\n',1)
print(l[0])
c=l[1].strip() if len(l)>1 else ''
if c:
    try: print(json.dumps(json.loads(c),ensure_ascii=False,indent=2))
    except Exception: print(c)"
    echo
  } >> "$SALIDAS/$archivo.txt"
}
cd "$AQUI"
printf '{"titulo":"Rayuela","isbn":"9788437604572","anio":1963,"ejemplares":2,"autorId":3}' > /tmp/libro_nuevo.json
printf '{"titulo":"Rayuela (edición conmemorativa)","isbn":"9788437604572","anio":2013,"ejemplares":4,"autorId":3}' > /tmp/libro_editado.json
printf '{"titulo":"","isbn":"123","anio":3000,"ejemplares":-1}' > /tmp/libro_malo.json
printf '{"titulo":"Copia","isbn":"9780307474728","anio":2000,"ejemplares":1,"autorId":1}' > /tmp/libro_repetido.json

pedir hola "$API/api/hola"
pedir hola "$API/api/hola?nombre=Ana"
pedir listar "$API/api/libros"
pedir obtener "$API/api/libros/1"
pedir obtener "$API/api/libros/999"
pedir crear -u admin:clave-del-curso -H "Content-Type: application/json" -d @/tmp/libro_nuevo.json "$API/api/libros"
pedir actualizar -u admin:clave-del-curso -X PUT -H "Content-Type: application/json" -d @/tmp/libro_editado.json "$API/api/libros/5"
pedir eliminar -u admin:clave-del-curso -X DELETE "$API/api/libros/5"
pedir eliminar "$API/api/libros/5"
pedir validacion -u admin:clave-del-curso -H "Content-Type: application/json" -d @/tmp/libro_malo.json "$API/api/libros"
pedir validacion -u admin:clave-del-curso -H "Content-Type: application/json" -d @/tmp/libro_repetido.json "$API/api/libros"
pedir buscar "$API/api/libros?texto=de&size=2&page=0"
pedir buscar "$API/api/libros?sort=anio,desc&size=3"
pedir seguridad -H "Content-Type: application/json" -d @/tmp/libro_nuevo.json "$API/api/libros"
pedir seguridad -u admin:clave-equivocada -X DELETE "$API/api/libros/1"
pedir seguridad -u lector:lector-del-curso -X DELETE "$API/api/libros/1"
pedir seguridad -u lector:lector-del-curso "$API/api/libros/1"
rm -f /tmp/libro_*.json

# Lo que guardó MySQL
docker exec "$NOMBRE" mysql --default-character-set=utf8mb4 -ubiblioteca -pclave-temporal biblioteca --table \
  -e "SELECT l.id, l.titulo, l.anio, a.nombre AS autor FROM libros l JOIN autores a ON a.id = l.autor_id ORDER BY l.id;" \
  2>/dev/null > "$SALIDAS/mysql_libros.txt"

kill $PID; wait $PID 2>/dev/null

# Docker: construir la imagen y arrancarla junto a MySQL en una red propia
cd biblioteca-api
docker build -q -t biblioteca-api:1.0 . >/dev/null
docker images biblioteca-api:1.0 --format "table {{.Repository}}\t{{.Tag}}\t{{.Size}}" > "$SALIDAS/docker_imagen.txt"
docker network create red-curso >/dev/null
docker network connect --alias mysql red-curso "$NOMBRE"
docker run -d --name curso-spring-api --network red-curso -p 127.0.0.1:8082:8081 \
  -e DB_URL="jdbc:mysql://mysql:3306/biblioteca?serverTimezone=America/Lima" \
  -e DB_USUARIO=biblioteca -e DB_CLAVE=clave-temporal -e ADMIN_CLAVE=clave-del-curso -e LECTOR_CLAVE=lector-del-curso \
  biblioteca-api:1.0 >/dev/null
for _ in $(seq 1 90); do curl -s http://localhost:8082/api/hola >/dev/null && break; sleep 1; done
cd "$AQUI"
{ echo '$ docker ps --format "table {{.Names}}\t{{.Image}}\t{{.Status}}"'
  docker ps --filter name=curso-spring --format "table {{.Names}}\t{{.Image}}\t{{.Status}}" | sed -E 's/Up [0-9]+ (seconds|minutes?)/Up/'
  echo; echo '$ docker exec curso-spring-api id'; docker exec curso-spring-api id; echo; } > "$SALIDAS/docker.txt"
API=http://localhost:8082 pedir docker "http://localhost:8082/api/libros/4"
docker rm -f curso-spring-api >/dev/null
docker network disconnect red-curso "$NOMBRE"; docker network rm red-curso >/dev/null
docker rmi biblioteca-api:1.0 >/dev/null
docker rm -f "$NOMBRE" >/dev/null
echo "Salidas en $SALIDAS:"; ls "$SALIDAS"
