# ── Etapa 1: build do JAR ────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Copia o wrapper e o pom antes do código-fonte para aproveitar o cache do Docker.
COPY mvnw mvnw.cmd pom.xml ./
COPY .mvn .mvn

# Baixa dependências (esta camada só é refeita quando o pom.xml muda).
RUN chmod +x mvnw && ./mvnw dependency:go-offline -q

# Copia o restante do código e gera o JAR, pulando testes (já executados separadamente).
COPY src src
RUN ./mvnw package -DskipTests -q

# ── Etapa 2: imagem final mínima ──────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
