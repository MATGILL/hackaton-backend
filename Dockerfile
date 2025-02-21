FROM openjdk:21-bookworm AS builder

WORKDIR /app
COPY . /app

RUN apt-get update\
    && apt-get install --no-install-recommends -y maven=3.8.7-1\
    && rm -rf /var/lib/apt/lists/*\
    && mvn package -DskipTests

FROM gcr.io/distroless/java21-debian12:nonroot AS runner

WORKDIR /app

COPY --from=builder /app/target/backend-0.0.1-SNAPSHOT.jar /app/backend-0.0.1-SNAPSHOT.jar

ENV spring.datasource.username=caca

ENTRYPOINT [ "java", "-jar", "-Dspring.profiles.active=prod", "backend-0.0.1-SNAPSHOT.jar" ]