FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/*.jar /app/portaria.jar
ENV PORTARIA_BIND_ADDRESS=0.0.0.0 SERVER_PORT=10000
EXPOSE 10000
USER 10001:10001
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=50.0", "-jar", "/app/portaria.jar"]
