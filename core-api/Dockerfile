# Etapa 1: compila com Maven (não precisa de Java nem Maven na máquina)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# Etapa 2: imagem final só com o JRE e o .jar
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system focinho
COPY --from=build /app/target/core-api-*.jar app.jar
USER focinho
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
