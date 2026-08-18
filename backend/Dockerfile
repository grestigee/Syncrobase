# Stage 1: Build the application using Maven
FROM maven:3.9.4-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
# Mem-build file jar, mengabaikan unit tests agar deployment lebih cepat
RUN mvn clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Menyalin file jar hasil build
COPY --from=build /app/target/*.jar app.jar
# Menginstal postgresql-client agar fitur download backup manual (pg_dump) berfungsi
RUN apk add --no-cache postgresql-client
# Membuat direktori uploads secara eksplisit untuk pemetaan volume yang lancar
RUN mkdir -p /app/uploads
# Mengekspos port default Spring Boot
EXPOSE 8080
# Menjalankan aplikasi
ENTRYPOINT ["java", "-jar", "app.jar"]
