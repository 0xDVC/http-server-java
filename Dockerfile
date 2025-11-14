# build stage
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# production stage
FROM gcr.io/distroless/java21-debian12:nonroot
COPY --from=build /app/target/HttpServer-1.0.0.jar /app/server.jar
WORKDIR /app
USER nonroot:nonroot
EXPOSE 4500
ENTRYPOINT ["java", "-jar", "server.jar"]

