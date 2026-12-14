# Imagen solo con el entorno de ejecución de Java 21 (sin el compilador): más pequeña y segura.
FROM eclipse-temurin:21-jre

# La aplicación no corre como root: si alguien la vulnera, tiene menos permisos.
RUN useradd --system --uid 10001 app
USER app
WORKDIR /app

# El .jar que generó "mvn package"
COPY target/biblioteca-api.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
