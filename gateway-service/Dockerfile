FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml ./pom.xml
COPY gateway-service/pom.xml ./gateway-service/pom.xml
RUN mvn dependency:go-offline -pl gateway-service -am -B -q

COPY gateway-service/src ./gateway-service/src
RUN mvn package -pl gateway-service -am -DskipTests -B -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/gateway-service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
