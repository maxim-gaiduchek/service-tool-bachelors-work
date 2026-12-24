# One image definition for all backend services: docker build -f docker/backend.Dockerfile --build-arg SERVICE=root-service .
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q package -DskipTests

FROM eclipse-temurin:25.0.5.1_2-jre
ARG SERVICE

# curl is needed by the healthchecks in docker-compose.yml.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

RUN groupadd --system app \
    && useradd --system --gid app --home-dir /app --shell /usr/sbin/nologin app

WORKDIR /app
COPY --from=build /build/${SERVICE}/target/${SERVICE}-v0.1.jar app.jar

USER app
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
