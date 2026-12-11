FROM maven:3.10.2-eclipse-temurin-25-noble AS build
WORKDIR /app
COPY pom.xml ./
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:25-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl fontconfig \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system bluemoon && useradd --system --gid bluemoon bluemoon
WORKDIR /app
COPY --from=build --chown=bluemoon:bluemoon /app/target/bluemoon-0.0.1-SNAPSHOT.jar app.jar
USER bluemoon
EXPOSE 8080
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "/app/app.jar"]
