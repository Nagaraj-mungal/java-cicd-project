# Use Java 21 runtime
FROM eclipse-temurin:21-jre

# Set working directory inside container
WORKDIR /app

# Copy Spring Boot JAR into container
COPY target/*.jar app.jar

# Set application version
ENV APP_VERSION=1.0.0

# Expose application port
EXPOSE 8080

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]