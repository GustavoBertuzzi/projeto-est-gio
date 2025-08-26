package br.com.hst.interniship;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EstagioEmissorTrProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(EstagioEmissorTrProjectApplication.class, args);
	}
//mvn clean package -DskipTests
	//docker build -t hello-docker:0.0.1-SNAPSHOT .
	//powershell: docker images
	/*
	FROM openjdk:8-jdk-alpine
	ARG JAR_FILE=target/*.jar
	COPY ${JAR_FILE} app.jar
	ENTRYPOINT ["java", "-jar", "/app.jar"]
	 */

}
