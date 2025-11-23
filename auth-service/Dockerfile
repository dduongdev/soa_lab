# Giai đoạn 1: Build ứng dụng
# SỬ DỤNG TAG HỢP LỆ: maven phiên bản 3.9.6 chạy trên nền eclipse-temurin JDK 21
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

# Giai đoạn 2: Tạo image cuối cùng
# SỬ DỤNG NỀN TẢNG JDK 21 TƯƠNG ỨNG
FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]