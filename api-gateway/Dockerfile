# Sử dụng cùng một phiên bản JDK với các service khác để đảm bảo tính nhất quán
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Cổng bên trong container mà Gateway sẽ chạy
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]