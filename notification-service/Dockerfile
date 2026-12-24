# Built by CI from the jar of the module's test job: docker build notification-service (context = this folder).
# Locally: mvn -pl notification-service -am package -DskipTests && docker build -t notification-service notification-service
FROM eclipse-temurin:25.0.5.1_2-jre

# curl is needed by the healthchecks in docker-compose.yml; the Temurin 25 JRE image has none.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

RUN groupadd --system app \
    &&useradd --system --gid app --home-dir /app --shell /usr/sbin/nologin app

WORKDIR /app
COPY target/*.jar app.jar

USER app
EXPOSE 8082
# The profile comes from the SPRING_PROFILES_ACTIVE environment variable (.env on the server).
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
