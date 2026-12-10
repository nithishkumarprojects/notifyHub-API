
# Stage 1: Build Spring Boot application
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .

# Download dependencies with retry support
RUN mvn -B -ntp dependency:go-offline \
    -Dmaven.wagon.http.retryHandler.count=5

COPY src ./src

# Build application with retry support
RUN mvn -B -ntp clean package -DskipTests \
    -Dmaven.wagon.http.retryHandler.count=5

# Stage 2: Run Spring Boot application
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 10000

ENTRYPOINT ["java", "-jar", "app.jar"]
