# Giai đoạn 1: Build ứng dụng
# SỬ DỤNG TAG HỢP LỆ: maven phiên bản 3.9.6 chạy trên nền eclipse-temurin JDK 21
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# Docker sẽ cache lại file pom.xml, bởi vì việc tải dependency là I/O bounds, nếu chỉ thay đổi code trong src thì sẽ không phân giải denpendency.
COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

# Giai đoạn 2: Tạo image cuối cùng
# SỬ DỤNG NỀN TẢNG JDK 21 TƯƠNG ỨNG
FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Cổng trong mạng nội bộ Docker, khi chạy thì sẽ được ánh xạ tới một cổng khác trên máy host.
EXPOSE 8081 

ENTRYPOINT ["java", "-jar", "app.jar"]