FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml ./pom.xml
COPY calendar-service/pom.xml ./calendar-service/pom.xml
RUN mvn dependency:go-offline -pl calendar-service -am -B -q

COPY calendar-service/src ./calendar-service/src
RUN mvn package -pl calendar-service -am -DskipTests -B -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/calendar-service/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
