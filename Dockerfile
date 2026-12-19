FROM eclipse-temurin:21-jdk AS build
WORKDIR /project
COPY . .
RUN cp src/main/resources/hibernate.properties.template src/main/resources/hibernate.properties
RUN --mount=type=cache,target=/root/.gradle ./gradlew installDist --no-daemon

FROM eclipse-temurin:21-jre
COPY --from=build /project/build/install/TMS /app
# the CSV files are saved here, docker-compose.yml connects it to the files folder of the project
WORKDIR /files
ENTRYPOINT ["/app/bin/TMS"]
