# ─── Stage 1: Build ───────────────────────────────────────────────
# This stage compiles and packages. It is DISCARDED after building.
# Nothing from here leaks into the final image except the JAR.
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copy parent POM first — needed because service-b's POM
# declares the parent, so Maven must resolve it.
COPY pom.xml /app/pom.xml
COPY service-b/pom.xml /app/service-b/pom.xml

# Copy Maven wrapper scripts
COPY mvnw .
COPY .mvn .mvn
RUN sed -i 's/\r//' mvnw && chmod +x mvnw

# Copy all module POMs so Maven can resolve the reactor without
# downloading anything it doesn't need to.
COPY rabbit-demo/pom.xml /app/rabbit-demo/pom.xml
COPY service-a/pom.xml /app/service-a/pom.xml
COPY gateway/pom.xml /app/gateway/pom.xml

# Download dependencies BEFORE copying source.
# Docker caches this layer. If your pom.xml hasn't changed,
# this entire step is skipped on rebuild — huge time saver.
RUN ./mvnw -f /app/pom.xml dependency:go-offline -pl service-b -am -q

# Now copy source and build.
COPY service-b/src /app/service-b/src

RUN ./mvnw -f /app/pom.xml package -pl service-b -am -DskipTests -q

# ─── Stage 2: Runtime ─────────────────────────────────────────────
# This is the ONLY stage that ends up in your final image.
# No Maven, no JDK, no source code — just the JRE and your JAR.
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Non-root user — running as root inside a container is a security risk
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=builder /app/service-b/target/*.jar app.jar

# Explicit port documentation (doesn't actually publish — that's docker run / compose)
EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]