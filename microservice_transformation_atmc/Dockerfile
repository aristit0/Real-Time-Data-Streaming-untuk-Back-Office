# ---- build stage (tetap sama) ----
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -q -T 1C -DskipTests clean package

# ---- runtime stage (diperbarui) ----
FROM eclipse-temurin:17-jre
ENV TZ=Asia/Jakarta \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Duser.timezone=Asia/Jakarta"
WORKDIR /app
RUN useradd -ms /bin/bash appuser
USER appuser
COPY --from=build /app/target/microservice-transformation-atmc-*.jar /app/app.jar
EXPOSE 8080

# ENTRYPOINT disederhanakan, tidak perlu lagi argumen config location
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
