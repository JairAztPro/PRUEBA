# Guía integradora, capítulo 17: imagen en dos etapas.

# Etapa 1: compila con Maven y JDK 21 (esta etapa no llega a la imagen final)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src src
# Las pruebas necesitan MySQL (bd_chipzone_test), que no existe mientras se construye la imagen.
# Por eso se ejecutan ANTES, en el equipo, con "mvnw clean verify" (ver README).
RUN mvn -B clean package -DskipTests

# Etapa 2: solo el JRE y el JAR, ejecutado por un usuario sin privilegios (no root)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/chipzone.jar app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
