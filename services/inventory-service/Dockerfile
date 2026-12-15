# Two stages: build the jar with Maven and JDK 21, then run it on a JRE-only image.
# Tests are not run here (they need a container runtime); run them with scripts/run-tests.sh.
FROM docker.io/library/maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

FROM docker.io/library/eclipse-temurin:21-jre
RUN useradd --system app
WORKDIR /app
COPY --from=build /src/target/inventory-service.jar app.jar
USER app
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
