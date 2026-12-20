# Stage: build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

ARG MODULE
RUN test -n "$MODULE" || (echo "ERROR: build arg MODULE is required" && exit 1)

COPY pom.xml .
COPY common/pom.xml common/
COPY config-server/pom.xml config-server/
COPY eureka-server/pom.xml eureka-server/
COPY gateway-service/pom.xml gateway-service/
COPY user-service/pom.xml user-service/
COPY notification-service/pom.xml notification-service/

COPY common/src common/src
RUN --mount=type=cache,target=/root/.m2 mvn -B install -pl common -am -DskipTests

COPY ${MODULE}/src ${MODULE}/src

RUN --mount=type=cache,target=/root/.m2 mvn -B package -pl ${MODULE} -am -DskipTests

RUN java -Djarmode=tools -jar ${MODULE}/target/*.jar extract --layers --destination /workspace/extracted

# Stage: runtime
FROM eclipse-temurin:21-jre
WORKDIR /app

ARG MODULE
ARG PORT=8080
ARG HEALTH_PATH=/actuator/health

RUN groupadd --system --gid 1001 app \
    && useradd --system --uid 1001 --gid app --no-create-home --shell /usr/sbin/nologin app \
    && mkdir -p /app/logs \
    && chown -R app:app /app
USER app

COPY --from=build /workspace/${MODULE}/target/*.jar /app/app.jar

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC"

EXPOSE ${PORT}

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget -qO- http://localhost:${PORT}${HEALTH_PATH} | grep -q '"status":"UP"' || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]