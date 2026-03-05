FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml ./pom.xml
COPY eureka-service/pom.xml ./eureka-service/pom.xml
RUN mvn dependency:go-offline -pl eureka-service -am -B -q

COPY eureka-service/src ./eureka-service/src
RUN mvn package -pl eureka-service -am -DskipTests -B -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/eureka-service/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
