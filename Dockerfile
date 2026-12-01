# Construction du frontend puis du JAR ; seul Java reste dans l'image finale.
FROM node:22-bookworm-slim@sha256:be979e5523c76fa4d5ca4ebd3099078f220aa47ec39c48ad5b5df9314debd6eb AS frontend
WORKDIR /build/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
# Les API passent par la même origine, y compris si le port hôte change.
RUN VITE_API_URL= npm run build

FROM maven:3.9.11-eclipse-temurin-21@sha256:6fdc855a6ed81d288ca7ca37ac6ff5e9308b612485c0801d70b25a858c83d237 AS backend
WORKDIR /build/backend
COPY backend/ ./
COPY --from=frontend /build/frontend/dist/ /build/frontend/dist/
# Packaging sans tests ; les contrôles du workflow CI restent inchangés.
RUN mvn -B -ntp -DskipTests clean package

FROM eclipse-temurin:21-jre-jammy@sha256:a1f290685211bdddc1bae17d9de360807e6e2c21db84111d9420416786905e9c AS application
LABEL org.opencontainers.image.title="MINDCRIME" \
      org.opencontainers.image.description="Démonstration locale, frontend et backend intégrés" \
      org.opencontainers.image.source="https://github.com/salahbekkaripro/MINDCRIME"
WORKDIR /app
RUN groupadd --gid 10001 mindcrime \
    && useradd --uid 10001 --gid mindcrime --no-create-home --shell /usr/sbin/nologin mindcrime \
    && mkdir -p /app/.data \
    && chown 10001:10001 /app/.data
COPY --from=backend --chown=10001:10001 /build/backend/target/mindcrime-backend-0.1.0-SNAPSHOT.jar /app/app.jar
ENV SPRING_PROFILES_ACTIVE=demo \
    SERVER_ADDRESS=0.0.0.0 \
    SERVER_PORT=8080 \
    SPRING_DATASOURCE_URL="jdbc:h2:file:/app/.data/mindcrime;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
