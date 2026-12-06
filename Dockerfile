# Stage: build-user
FROM maven:3.9-eclipse-temurin-21 AS build-user
WORKDIR /workspace

COPY pom.xml .
COPY common/pom.xml common/
COPY user-service/pom.xml user-service/
COPY notification-service/pom.xml notification-service/

RUN mvn -B -q dependency:go-offline -pl user-service -am

COPY common/src common/src
COPY user-service/src user-service/src

RUN mvn -B clean package -pl user-service -am -DskipTests

RUN java -Djarmode=tools -jar user-service/target/*.jar extract --layers --destination /workspace/extracted

# Stage: user-service (runtime)
FROM eclipse-temurin:21-jre AS user-service
WORKDIR /app

RUN groupadd --system --gid 1001 app \
    && useradd --system --uid 1001 --gid app --no-create-home --shell /usr/sbin/nologin app \
    && mkdir -p /app/logs \
    && chown -R app:app /app
USER app

COPY --from=build-user /workspace/extracted/dependencies/           ./
COPY --from=build-user /workspace/extracted/spring-boot-loader/    ./
COPY --from=build-user /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build-user /workspace/extracted/application/           ./

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget -qO- http://localhost:8080/api/actuator/health | grep -q '"status":"UP"' || exit 1

COPY --from=build-user /workspace/user-service/target/*.jar /app/app.jar
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]


# Stage: build-notification
FROM maven:3.9-eclipse-temurin-21 AS build-notification
WORKDIR /workspace

COPY pom.xml .
COPY common/pom.xml common/
COPY user-service/pom.xml user-service/
COPY notification-service/pom.xml notification-service/

RUN mvn -B -q dependency:go-offline -pl notification-service -am

COPY common/src common/src
COPY notification-service/src notification-service/src

RUN mvn -B clean package -pl notification-service -am -DskipTests

RUN java -Djarmode=tools -jar notification-service/target/*.jar extract --layers --destination /workspace/extracted

# Stage: notification-service (runtime)
FROM eclipse-temurin:21-jre AS notification-service
WORKDIR /app

RUN groupadd --system --gid 1001 app \
    && useradd --system --uid 1001 --gid app --no-create-home --shell /usr/sbin/nologin app \
    && mkdir -p /app/logs \
    && chown -R app:app /app
USER app

COPY --from=build-notification /workspace/extracted/dependencies/           ./
COPY --from=build-notification /workspace/extracted/spring-boot-loader/    ./
COPY --from=build-notification /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build-notification /workspace/extracted/application/           ./

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC"

EXPOSE 8081

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget -qO- http://localhost:8081/actuator/health | grep -q '"status":"UP"' || exit 1

COPY --from=build-notification /workspace/notification-service/target/*.jar /app/app.jar
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]