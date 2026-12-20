FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jre-jammy
COPY --from=build /app/target/*.jar /app/backend.jar
EXPOSE 80
ENTRYPOINT ["java", "-jar", "/app/backend.jar"]
