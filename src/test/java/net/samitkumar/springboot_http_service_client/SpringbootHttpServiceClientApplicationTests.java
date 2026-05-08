package net.samitkumar.springboot_http_service_client;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class SpringbootHttpServiceClientApplicationTests {

	@Test
	void contextLoads() {
	}

}
