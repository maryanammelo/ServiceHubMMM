FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace
COPY servicehub-api/.mvn .mvn
COPY servicehub-api/mvnw servicehub-api/pom.xml ./
RUN sh mvnw -B -DskipTests dependency:go-offline
COPY servicehub-api/src src
RUN sh mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S servicehub && adduser -S servicehub -G servicehub
WORKDIR /app
COPY --from=build /workspace/target/servicehub-api-*.jar app.jar
COPY docker/entrypoint.sh /app/entrypoint.sh
USER servicehub
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=5s --start-period=60s --retries=12 CMD wget -q -O - http://127.0.0.1:8080/actuator/health | grep -q '"status":"UP"' || exit 1
ENTRYPOINT ["/bin/sh","/app/entrypoint.sh"]
