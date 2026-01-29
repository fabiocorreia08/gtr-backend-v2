FROM amazoncorretto:17.0.12-alpine3.19

WORKDIR /app

COPY /target/*.jar /app/gtr.jar

EXPOSE 8092

ENTRYPOINT ["java", "-jar", "gtr.jar"]
