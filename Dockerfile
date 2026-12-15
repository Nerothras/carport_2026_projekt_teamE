# Trin 1: bygger projektet med Maven og Java 21. Testene springes over, fordi de kræver databasen carport_test
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -q -B compile dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/lib

# Trin 2: det færdige image har kun Java, klasserne og bibliotekerne
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/lib ./lib
COPY --from=build /build/target/classes ./classes
# Appen skal ikke køre som root
USER 1000
EXPOSE 7070
CMD ["java", "-Xmx256m", "-Duser.timezone=Europe/Copenhagen", "-cp", "classes:lib/*", "Main"]
