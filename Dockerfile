FROM maven:3.9.9-amazoncorretto-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM amazoncorretto:17
WORKDIR /app
COPY --from=build /app/target/DoctorFinder-0.0.1-SNAPSHOT.jar /app/DoctorFinder-0.0.1-SNAPSHOT.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/DoctorFinder-0.0.1-SNAPSHOT.jar"]