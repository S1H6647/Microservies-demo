FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
RUN sed -i 's/\r//' mvnw && chmod +x mvnw

COPY pom.xml .
COPY gateway/pom.xml gateway/pom.xml
COPY service-a/pom.xml service-a/pom.xml
COPY service-b/pom.xml service-b/pom.xml
COPY rabbit-demo/pom.xml rabbit-demo/pom.xml

RUN ./mvnw dependency:go-offline -pl gateway -am -q

COPY gateway/src gateway/src

RUN ./mvnw package -pl gateway -am -DskipTests -q

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=builder /app/gateway/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]