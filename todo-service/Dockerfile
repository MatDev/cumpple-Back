FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml ./pom.xml
COPY todo-service/pom.xml ./todo-service/pom.xml
RUN mvn dependency:go-offline -pl todo-service -am -B -q

COPY todo-service/src ./todo-service/src
RUN mvn package -pl todo-service -am -DskipTests -B -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN mkdir -p /app/uploads/todos
COPY --from=builder /app/todo-service/target/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
