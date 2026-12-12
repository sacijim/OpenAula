# =============================================================
# Imagen del backend (Spring Boot). Se construye en dos etapas:
# 1) "construccion": Maven compila y genera el .jar
# 2) "ejecucion": solo el JRE y el .jar, sin código fuente ni Maven
# =============================================================
FROM maven:3.9-eclipse-temurin-21 AS construccion
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
# Usuario sin privilegios: si alguien vulnerara la aplicación, no tendría control del contenedor.
RUN groupadd --system --gid 10001 openaula \
 && useradd --system --uid 10001 --gid openaula openaula \
 && mkdir -p /app/materiales \
 && chown -R openaula:openaula /app
COPY --from=construccion /app/target/openaula.jar app.jar
USER openaula
ENV TZ=America/Lima \
    UPLOADS_DIR=/app/materiales \
    JAVA_OPTS="-XX:MaxRAMPercentage=60"
EXPOSE 8443
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
