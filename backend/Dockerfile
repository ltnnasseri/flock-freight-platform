# -------------------------------------------------------
# Stage 1: Build
# -------------------------------------------------------
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app
COPY gradle/ gradle/
COPY gradlew settings.gradle build.gradle ./
RUN chmod +x gradlew

# Download dependencies separately for layer caching
RUN ./gradlew dependencies --no-daemon --quiet || true

COPY src ./src
RUN ./gradlew bootJar --no-daemon -x test

# -------------------------------------------------------
# Stage 2: Runtime (minimal JRE image)
# -------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app
RUN addgroup -S flock && adduser -S flock -G flock
USER flock

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080 9090

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
