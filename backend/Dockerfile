FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/contractoros-backend-*.jar /app/contractoros.jar
USER 10001:10001
ENTRYPOINT ["java", "-Duser.timezone=Asia/Kolkata", "-jar", "/app/contractoros.jar"]
