# ============================================================================
# Multi-stage Dockerfile - Build & Runtime Optimization
# ============================================================================

# Stage 1: Build Stage
FROM maven:3.8.1-openjdk-21-slim AS builder

WORKDIR /build

# Copy pom.xml dan download dependencies (untuk cache optimization)
COPY pom.xml .
RUN mvn dependency:resolve -DskipTests

# Copy source code
COPY src ./src

# Build application dengan skip tests (tests sudah dijalankan di CI/CD)
RUN mvn clean package -DskipTests

# ============================================================================
# Stage 2: Runtime Stage (Optimized & Secure)
# ============================================================================
FROM openjdk:21-slim

# Metadata
LABEL maintainer="Riskianaw <tell.riskiana@gmail.com>"
LABEL description="Spring Catalog API - Secure REST API with OWASP compliance"
LABEL version="1.0.0"

WORKDIR /app

# Create non-root user untuk security (principle of least privilege)
RUN groupadd -r springapp && useradd -r -g springapp springapp

# Copy JAR dari builder stage
COPY --from=builder /build/target/*.jar app.jar

# Change ownership ke non-root user
RUN chown -R springapp:springapp /app && chmod 500 /app

# Switch ke non-root user
USER springapp

# Expose port
EXPOSE 8081

# Health check - untuk orchestration platforms
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8081/health || exit 1

# Java runtime options untuk security & performance
# -XX:+UseG1GC = G1 garbage collector
# -XX:MaxRAMPercentage = use percentage of available memory
# -XX:InitialRAMPercentage = initial heap size
# --enable-preview untuk fitur Java 21 (optional)
ENV JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=25.0 -Dspring.profiles.active=prod"

# Default port (dapat di-override saat runtime)
ENV SERVER_PORT=8081

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app.jar --server.port=$SERVER_PORT"]
