# syntax=docker/dockerfile:1.7
# ---------- Etapa 1: compilación con Maven ----------
FROM maven:3.10.0-eclipse-temurin-27 AS build

WORKDIR /app

# Primero solo el POM para aprovechar la caché de dependencias.
COPY pom.xml ./
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q dependency:go-offline

# Luego el código fuente y el empaquetado sin pruebas (las pruebas corren en CI).
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q clean package -DskipTests

# ---------- Etapa 2: imagen de ejecución mínima ----------
FROM eclipse-temurin:21-jre-alpine AS runtime

RUN apk add --no-cache curl \
    && addgroup -S spring \
    && adduser -S spring -G spring

WORKDIR /app

COPY --from=build /app/target/*.jar /app/app.jar
RUN chown -R spring:spring /app

USER spring:spring

ENV PORT=8080 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=5 \
    CMD curl -fsS "http://localhost:${PORT}/actuator/health" || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
