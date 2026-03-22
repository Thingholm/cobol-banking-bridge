FROM ubuntu:24.04 AS cobol-builder
RUN apt-get update && apt-get install -y --no-install-recommends gnucobol \
    && rm -rf /var/lib/apt/lists/*
COPY cobol-core/src /src/
RUN mkdir -p /opt/cobol \
  && cobc -x /src/transaction-engine.cob  -o /opt/cobol/transaction-engine \
  && cobc -x /src/interest-calc.cob        -o /opt/cobol/interest-calc \
  && cobc -x /src/account-statement.cob    -o /opt/cobol/account-statement


FROM maven:3.9-eclipse-temurin-25 AS java-builder
WORKDIR /app
COPY java-api/pom.xml .
RUN mvn dependency:go-offline -q
COPY java-api/src ./src
RUN mvn package -DskipTests -q

FROM eclipse-temurin:25-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends libcob4 \
    && rm -rf /var/lib/apt/lists/*
COPY --from=cobol-builder /opt/cobol /opt/cobol
COPY --from=java-builder /app/target/*.jar /app/app.jar
RUN chmod +x /opt/cobol/*
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]