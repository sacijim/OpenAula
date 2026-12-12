# =============================================================
# Imagen del frontend (React) servida por Apache Tomcat.
# 1) "construccion": Node.js genera los archivos estáticos (carpeta dist)
# 2) "ejecucion": Tomcat publica esos archivos por HTTP (8080) y HTTPS (8443)
# =============================================================
FROM node:24-alpine AS construccion
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# La dirección de la API queda fija dentro de los archivos generados.
ARG VITE_API_URL
ENV VITE_API_URL=${VITE_API_URL}
RUN npm run build

FROM tomcat:11.0-jre21
ENV TZ=America/Lima
RUN rm -rf /usr/local/tomcat/webapps/*
COPY tomcat/server.xml /usr/local/tomcat/conf/server.xml
COPY --from=construccion /app/dist /usr/local/tomcat/webapps/ROOT
COPY tomcat/WEB-INF /usr/local/tomcat/webapps/ROOT/WEB-INF
COPY tomcat/META-INF /usr/local/tomcat/webapps/ROOT/META-INF
EXPOSE 8080 8443
