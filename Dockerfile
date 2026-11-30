
# Stage 1: Build Java application using Maven
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Stage 2: Run application on Tomcat 11
FROM tomcat:11.0-jdk17-temurin

RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/target/SmartNumberGuessingGame.war /usr/local/tomcat/webapps/SmartNumberGuessingGame.war

EXPOSE 8080

CMD ["catalina.sh", "run"]
