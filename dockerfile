FROM maven:3.9-eclipse-temurin-21 as build
WORKDIR /app
COPY --chown=maven:maven . /app
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21 as builder
WORKDIR /app
COPY --from=build /app/target/*.jar /app/app.jar
RUN java -Djarmode=layertools -jar app.jar extract

FROM eclipse-temurin:21
WORKDIR /app
COPY --from=builder app/dependencies/ ./
COPY --from=builder app/spring-boot-loader/ ./
COPY --from=builder app/snapshot-dependencies/ ./
COPY --from=builder app/application/ ./
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]