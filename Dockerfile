# Build stage: compiles the jar, so the host needs nothing but Docker.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Runtime stage: only a JRE and the jar, run by an unprivileged user.
FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S -g 10001 app && adduser -S -D -H -u 10001 -G app -s /sbin/nologin app
WORKDIR /app

# Owned by root and only readable by the app user, so the app can't modify its own code.
COPY --from=build /build/target/evently-form-assignment-1.0-SNAPSHOT.jar app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
