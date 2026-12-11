# Stage 1: Build
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY ./pom.xml /app
RUN mvn dependency:go-offline -B

COPY ./src /app/src

RUN mvn clean package -DskipTests -Dmaven.gitcommitid.skip=true -B

# Stage 2: Lightweight Runtime
FROM eclipse-temurin:25-jre-resolute
WORKDIR /app

RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

ENV JAVA_TOOL_OPTIONS=-Duser.timezone=Europe/Oslo

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
