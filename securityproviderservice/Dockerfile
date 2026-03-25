# ---- Build stage ----
FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

ENV MAVEN_OPTS="-Daether.connector.https.securityMode=insecure \
                -Dmaven.wagon.http.ssl.insecure=true \
                -Dmaven.wagon.http.ssl.allowall=true"

COPY pom.xml .
COPY mvnw* ./
COPY .mvn .mvn

RUN mvn -B dependency:go-offline

COPY src src
RUN mvn clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN addgroup --system --gid 1001 appgroup && \
    adduser --system --uid 1001 --gid 1001 appuser

COPY --from=builder /app/target/*.jar app.jar

USER appuser
ENTRYPOINT ["java", "-jar", "app.jar"]