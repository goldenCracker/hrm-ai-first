# syntax=docker/dockerfile:1.7

FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/

RUN chmod +x ./mvnw && ./mvnw -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system hrm && useradd --system --gid hrm --home-dir /app hrm

COPY --from=build /workspace/target/hrm-backend-*.jar /app/hrm-backend.jar

RUN mkdir -p /var/lib/hrm/documents && chown -R hrm:hrm /app /var/lib/hrm

USER hrm

EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-jar", "/app/hrm-backend.jar"]
