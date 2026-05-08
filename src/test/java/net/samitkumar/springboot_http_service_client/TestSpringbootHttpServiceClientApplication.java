package net.samitkumar.springboot_http_service_client;

import org.springframework.boot.SpringApplication;

public class TestSpringbootHttpServiceClientApplication {

	public static void main(String[] args) {
		SpringApplication.from(SpringbootHttpServiceClientApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
