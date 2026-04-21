# ── Stage 1: Build ────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

COPY pom.xml .
COPY paytend-verification/pom.xml paytend-verification/pom.xml
COPY paytend-verification/paytend-verification-api/pom.xml paytend-verification/paytend-verification-api/pom.xml
COPY paytend-verification/paytend-verification-core/pom.xml paytend-verification/paytend-verification-core/pom.xml
COPY paytend-verification/paytend-verification-server/pom.xml paytend-verification/paytend-verification-server/pom.xml

RUN mvn dependency:go-offline -B || true

COPY paytend-verification paytend-verification
RUN mvn package -DskipTests -B

# ── Stage 2: Runtime ──────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=builder /build/paytend-verification/paytend-verification-server/target/paytend-verification-server.jar app.jar

RUN chown -R appuser:appgroup /app
USER appuser

EXPOSE 9921

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget -qO- http://localhost:9921/actuator/health || exit 1

ENTRYPOINT ["java", \
  "-XX:+UseZGC", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "/app/app.jar"]
