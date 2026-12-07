# Build the jar on your computer first: mvn -DskipTests package
FROM eclipse-temurin:21-jre

ENV TZ=Asia/Shanghai
WORKDIR /app
COPY target/bubbletea-api-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
