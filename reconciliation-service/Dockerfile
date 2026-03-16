FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
COPY webhook-service/pom.xml webhook-service/pom.xml
COPY reconciliation-service/pom.xml reconciliation-service/pom.xml
RUN mvn -q -pl reconciliation-service -am dependency:go-offline

COPY reconciliation-service/src reconciliation-service/src
RUN mvn -q -pl reconciliation-service -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/reconciliation-service/target/reconciliation-service-0.1.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
