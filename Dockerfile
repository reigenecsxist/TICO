# ------------------------------------------------------------------
# Receita para publicar o TICO em um serviço como o Render ou o Railway.
# Etapa 1 compila o projeto com o Maven; etapa 2 só roda o .jar pronto
# (a imagem final fica menor e sem o código-fonte).
# ------------------------------------------------------------------

# Etapa 1: compilar
FROM maven:3.9-eclipse-temurin-17 AS compilacao
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

# Etapa 2: rodar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=compilacao /app/target/tico-*.jar tico.jar
# o perfil "prod" usa o PostgreSQL (application-prod.properties)
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
CMD ["java", "-jar", "tico.jar"]
