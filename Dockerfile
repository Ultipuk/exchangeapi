FROM maven:3.9.11-eclipse-temurin-21-alpine AS build
WORKDIR .
COPY pom.xml ./pom.xml
RUN mvn dependency:go-offline
COPY ./src ./src
RUN mvn package

FROM tomcat:11.0.11-jdk21-temurin-noble AS deploy
COPY --from=build ./target/*.war $CATALINA_HOME/webapps/exchange-api.war
CMD ["catalina.sh", "run"]