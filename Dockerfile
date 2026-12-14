FROM node:22-alpine AS frontend
WORKDIR /app
COPY frontend/ .
RUN npm install && npm run build
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app
COPY backend/ .
COPY --from=frontend /app/dist/style-guide/browser/ src/main/resources/static/
RUN mvn -B package -DskipTests
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /app/target/style-guide-0.1.0-SNAPSHOT.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
