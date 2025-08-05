FROM openjdk:17-jdk-alpine

# working directory in the container
WORKDIR /app

# copy the built jar
COPY target/*.jar app.jar

# starts the application & tells where the config is
ENTRYPOINT ["java","-jar","app.jar"]
