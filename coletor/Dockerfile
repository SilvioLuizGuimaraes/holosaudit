# ---------- etapa 1: construir ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src/ src/
RUN ./mvnw -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /build/target/*.jar app.jar

RUN useradd --system --no-create-home coletor
USER coletor

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]