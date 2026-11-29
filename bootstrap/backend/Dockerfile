FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /build

# 阿里云镜像 + 放宽容器内 TLS 校验（规避 PKIX 证书链问题）
COPY maven-settings.xml /root/.m2/settings.xml

# Download dependencies in a separate layer so source changes do not invalidate
# the Maven dependency cache.
COPY pom.xml ./
RUN mvn -B -DskipTests \
        -Dmaven.resolver.transport=wagon \
        -Dmaven.wagon.http.ssl.insecure=true \
        -Dmaven.wagon.http.ssl.allowall=true \
        dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests \
        -Dmaven.resolver.transport=wagon \
        -Dmaven.wagon.http.ssl.insecure=true \
        -Dmaven.wagon.http.ssl.allowall=true \
        package

FROM eclipse-temurin:17-jre-jammy

WORKDIR /app
RUN useradd --system --uid 10001 --create-home appuser
COPY --from=build /build/target/*.jar /app/app.jar
RUN chown -R appuser:appuser /app

USER appuser
EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-jar", "/app/app.jar"]
