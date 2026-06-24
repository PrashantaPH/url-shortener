# ---- Build stage ----
# Build the Spring Boot fat JAR with Maven and a JDK 25 image.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

# Cache dependencies first (only re-downloads when pom.xml changes).
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy sources and build (skip tests for a faster image build).
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage ----
# Small JRE-only image to run the application.
FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app

# Run as a non-root user.
RUN useradd --create-home --shell /bin/bash appuser
USER appuser

# Copy the built JAR from the build stage.
COPY --from=build /app/target/url-shortener-*.jar app.jar

EXPOSE 8080
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
