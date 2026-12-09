# Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml first to cache Maven dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source and build the executable JAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

ENV TZ=Asia/Kolkata

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# -Xmx384m keeps heap safely within Render's 512MB free-tier container limit
ENTRYPOINT ["java", "-Duser.timezone=Asia/Kolkata", "-Xmx384m", "-jar", "app.jar"]
