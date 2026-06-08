FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY eureka-server/pom.xml .
RUN mvn dependency:go-offline -B
COPY eureka-server/src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar
USER appuser
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
