FROM maven:3.9.4-eclipse-temurin-17 AS builder
WORKDIR /app

# Copia apenas o pom.xml para baixar dependências
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# -----------------------------
FROM eclipse-temurin:17-jdk
WORKDIR /app
# Copia o JAR gerado do builder
COPY target/EstagioEmissorTRProject-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
# Define variáveis de ambiente do banco
ENV SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/postgres
ENV SPRING_DATASOURCE_USERNAME=postgres
ENV SPRING_DATASOURCE_PASSWORD=postgres
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
