FROM maven:3.9-amazoncorretto-21 AS BUILD

WORKDIR /app
COPY pom.xml .
COPY src ./src

RUN mvn package -DskipTests -q

FROM amazoncorretto:21 AS APP

ARG workdir=/app
COPY --from=BUILD /app/target/trading-application.jar app.jar
COPY .docker/entrypoint.sh entrypoint.sh

EXPOSE 8080

ENTRYPOINT ["./entrypoint.sh"]
