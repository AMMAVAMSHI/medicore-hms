FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Tests run as part of the image build, so a broken build never ships.
RUN mvn -B -q package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system hms && mkdir data && chown hms data
COPY --from=build /app/target/hms.jar app.jar
USER hms
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
