FROM gradle:8.6-jdk21 AS build

WORKDIR /workspace/app

COPY . .


RUN gradle clean :TomatoEvents:assemble --stacktrace --parallel --console=plain
RUN #gradle --no-daemon assemble --stacktrace --console=plain

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /workspace/app/build/libs/*.jar app.jar

EXPOSE 8000
ENTRYPOINT ["java", "-jar", "app.jar"]
