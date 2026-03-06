# ---------- Build stage: Maven + JDK 25 ----------
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app

# Copy pom and prefetch dependencies (for cache)
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

# Copy source and build JAR
COPY src ./src
RUN mvn -q -B -DskipTests package

# ---------- Runtime stage: JRE 25 ----------
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

