FROM openjdk:21-jdk
WORKDIR /app
COPY target/jwt-refresh-token-0.0.1-SNAPSHOT.jar /app/jwt-refresh-token.jar
EXPOSE 8080
CMD ["java", "-jar", "jwt-refresh-token.jar"]