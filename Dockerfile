# ====== Build stage ======
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache de dependencias
COPY pom.xml .
RUN mvn -B -q -e -DskipTests dependency:go-offline

# Build del jar
COPY src ./src
RUN mvn -B -q -e -DskipTests clean package

# ====== Runtime stage ======
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=UTC

# Copiamos el jar creado por Spring Boot (target/*-SNAPSHOT.jar o el nombre que tengas)
# Ajusta el nombre si tu artifactId/version difiere
COPY --from=build /app/target/*.jar app.jar

# Variables para la app (overridable por Compose)
ENV JAVA_OPTS=""
ENV SERVER_PORT=8080
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
