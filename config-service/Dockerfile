FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app
# Copiar POM padre y POM del módulo para cachear dependencias
COPY pom.xml ./pom.xml
COPY config-service/pom.xml ./config-service/pom.xml
RUN mvn dependency:go-offline -pl config-service -am -B -q

COPY config-service/src ./config-service/src
RUN mvn package -pl config-service -am -DskipTests -B -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/config-service/target/*.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]
