# Build the executable Spring Boot jar in a separate stage.
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# Keep the runtime image smaller by excluding Maven and build tools.
FROM eclipse-temurin:21-jre

WORKDIR /app
RUN mkdir -p /app/data && chown -R 10001:0 /app
COPY --from=build --chown=10001:0 /build/target/doodle-0.0.1-SNAPSHOT.jar /app/app.jar

# Run without root privileges; the mounted data directory remains writable.
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
