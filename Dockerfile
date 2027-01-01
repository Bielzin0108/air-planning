FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:copy -Dartifact=com.heroku:webapp-runner:9.0.125.0 -DoutputDirectory=/build/runner -Dmdep.stripVersion=true
COPY src ./src
RUN mvn -B -q compile war:war

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/runner/webapp-runner.jar webapp-runner.jar
COPY --from=build /build/target/air-planning.war app.war
ENV PORT=80
EXPOSE 80
CMD ["sh", "-c", "exec java -XX:TieredStopAtLevel=1 -XX:MaxRAMPercentage=70 -Dtomcat.util.scan.StandardJarScanFilter.jarsToSkip=*.jar -Dtomcat.util.scan.StandardJarScanFilter.jarsToScan=*jstl*.jar -jar webapp-runner.jar --port $PORT --temp-directory /tmp/tomcat --expand-war app.war"]
