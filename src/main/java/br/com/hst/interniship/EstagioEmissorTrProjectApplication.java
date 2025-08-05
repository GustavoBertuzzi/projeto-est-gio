package br.com.hst.interniship;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "br.com.hst.interniship.repository")
@ComponentScan({"br.com.hst.interniship"})
public class EstagioEmissorTrProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(EstagioEmissorTrProjectApplication.class, args);
	}

}
