FROM eclipse-temurin:21-jre-jammy
WORKDIR /usr/local/app

COPY fakepost-0.0.1.jar ./fakepost-0.0.1.jar
EXPOSE 8080

CMD ["java", "-jar", "fakepost-0.0.1.jar"]

