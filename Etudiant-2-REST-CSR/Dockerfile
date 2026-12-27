FROM maven:3.9-eclipse-temurin-21 AS construction
WORKDIR /application
COPY pom.xml .
COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /application
COPY --from=construction /application/target/gestion-stages-0.0.1-SNAPSHOT.jar application.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "application.jar"]
