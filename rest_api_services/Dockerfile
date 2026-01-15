FROM eclipse-temurin:17-jre
WORKDIR /app

# Arg dari Kaniko/Jenkins: path jar hasil build
ARG JAR=target/rest-api-services-1.0.0.jar
COPY ${JAR} app.jar

# Default env (bisa dioverride lewat Deployment)
ENV SERVER_PORT=9095
ENV SERVER_SERVLET_CONTEXT_PATH=/ingest-raw-data

EXPOSE 9095
ENTRYPOINT ["java","-jar","/app/app.jar"]