# 1. Base image: Linux Alpine + JDK 21 resmi
FROM eclipse-temurin:21-jdk-alpine

# 2. Set default JWT_SECRET untuk development (Base64-encoded)
ENV JWT_SECRET=ZGV2c2VjcmV0a2V5Zm9ybGVhcm5pbmdvbmx5Y2hhbmdlaW5wcm9kdWN0aW9uMTIzNDU2Nzg5MA==

# 3. Salin JAR hasil build Maven ke dalam container
COPY target/*.jar app.jar

# 4. Dokumentasi port aplikasi
EXPOSE 8081

# 5. Perintah utama saat container dinyalakan
ENTRYPOINT ["java", "-jar", "/app.jar"]
