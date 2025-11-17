FROM --platform=linux/amd64 eclipse-temurin:21-jdk-alpine
VOLUME /tmp
# Create /data directory for SQLite database
RUN mkdir -p /data && chmod 755 /data
COPY target/user-service-0.0.1-SNAPSHOT.jar user-service.jar
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/user-service.jar"]