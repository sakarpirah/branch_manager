# ============================================================================
# Multi-stage Dockerfile
# Stage 1 builds the jar with Maven, Stage 2 runs it on a small JRE image.
# This keeps the final image small and does not require Maven on the host.
# ============================================================================

# ---- Stage 1: build ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Copy only the pom first so Docker can cache downloaded dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B
# Now copy the source and build the jar (skip tests for a faster image build)
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---- Stage 2: run ----
FROM eclipse-temurin:17-jre
WORKDIR /app
# Copy the built jar from the build stage
COPY --from=build /app/target/*.jar app.jar
# The app listens on 8080 by default
EXPOSE 8080
# Use the 'prod' profile inside the container by default
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-jar", "app.jar"]
