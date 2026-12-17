# syntax=docker/dockerfile:1

# Imagens base fixadas pelo digest (#111): a tag sozinha pode passar a apontar para outro conteúdo.
# O Dependabot (ecossistema docker) atualiza tag e digest juntos.

# ---- Console web: build estático da SPA ----
FROM node:24-alpine@sha256:deb5d6677935319519001805859a80efb24b45a7e9e291f574809f3b938eba6f AS console
WORKDIR /console
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# ---- Aplicação: compila e separa o jar em camadas ----
FROM eclipse-temurin:25-jdk@sha256:a3004be8af9de358fb952d3535a3c3475d16d32430b9dff29f91a6fb8f9c8677 AS build
WORKDIR /workspace

# Dependências primeiro: esta camada só é refeita quando o pom.xml muda.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src/ src/
# O console é servido pela própria aplicação, na mesma origem da API (ADR-008).
COPY --from=console /console/dist/ src/main/resources/static/
# Os testes rodam na pipeline de CI, antes da construção da imagem.
RUN ./mvnw -B -q -DskipTests package \
    && cp target/*.jar application.jar \
    && java -Djarmode=tools -jar application.jar extract --layers --destination extracted

# ---- Runtime: apenas JRE e a aplicação ----
FROM eclipse-temurin:25-jre@sha256:daac5882d913911e9e6a8636545b89fa774963a97a2f18f57825d288246ff15a
RUN useradd --system --uid 10001 --no-create-home workflow
WORKDIR /app

# Da camada que menos muda para a que mais muda.
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./

COPY --chmod=0555 docker/app/healthcheck.sh /usr/local/bin/healthcheck

USER workflow
EXPOSE 8080
# Sonda de liveness: o container fica "unhealthy" se a aplicação travar, mesmo com o processo de pé.
HEALTHCHECK --interval=15s --timeout=3s --start-period=90s --retries=3 CMD ["healthcheck"]
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "application.jar"]
