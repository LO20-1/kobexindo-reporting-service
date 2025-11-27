FROM openjdk:17-jdk-slim
LABEL author="Virtue Digital Indonesia"

ARG JAR_FILE=target/kobexindo-reporting-service.jar

ADD ${JAR_FILE} kobexindo-reporting-service.jar

ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/kobexindo-reporting-service.jar"]
