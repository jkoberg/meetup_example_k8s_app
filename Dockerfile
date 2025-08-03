# Multi-stage Docker build for Scala application
# Stage 1: Build environment with SBT and OpenJDK
FROM openjdk:23-jdk-slim as build

# Install SBT
RUN apt-get update && \
    apt-get install -y curl && \
    curl -fLo sbt.tgz https://github.com/sbt/sbt/releases/download/v1.11.3/sbt-1.11.3.tgz && \
    tar -xzf sbt.tgz -C /opt && \
    ln -s /opt/sbt/bin/sbt /usr/local/bin/sbt && \
    rm sbt.tgz && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy SBT configuration files first for dependency caching
COPY build.sbt ./
COPY project/build.properties project/plugins.sbt ./project/

# Download dependencies as a separate layer for better caching
RUN sbt update

# Copy source code
COPY src ./src

# Compile and stage the application (no uber-JAR)
RUN sbt stage

# Run tests
RUN sbt test

# Stage 2: Minimal runtime environment
FROM openjdk:23-jdk-slim as runtime

# Create non-root user for security
RUN groupadd -r appuser && useradd -r -g appuser appuser

WORKDIR /app

# Copy staged application and dependencies from build stage
COPY --from=build /app/target/universal/stage/lib ./lib
COPY --from=build /app/target/universal/stage/bin ./bin

# Change ownership to non-root user
RUN chown -R appuser:appuser /app

USER appuser

# Expose default port
EXPOSE 8080

# Set the entrypoint to run the application
ENTRYPOINT ["./bin/meetup_example_k8s_app"]