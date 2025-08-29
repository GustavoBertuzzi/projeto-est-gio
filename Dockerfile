# -----------------------------
# Stage 1: Build
# -----------------------------
FROM maven:3.9.4-eclipse-temurin-17 AS builder
WORKDIR /app

# Copia o pom e baixa dependências
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o código fonte
COPY src ./src

# Build da aplicação
RUN mvn clean package -DskipTests -B

# -----------------------------
# Stage 2: Runtime
# -----------------------------
FROM eclipse-temurin:17-jdk
WORKDIR /app

# Copia o JAR gerado no build
COPY --from=builder /app/target/*.jar app.jar

# Expõe porta
EXPOSE 9090

# Comando de inicialização
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
