FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

COPY --from=maven:3.9-eclipse-temurin-21 \
    /usr/share/maven /usr/share/maven

ENV PATH="/usr/share/maven/bin:${PATH}"

COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests -B


FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]