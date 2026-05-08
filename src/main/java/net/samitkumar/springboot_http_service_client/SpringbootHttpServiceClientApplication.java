package net.samitkumar.springboot_http_service_client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.registry.ImportHttpServices;

import java.time.Instant;
import java.util.List;

@SpringBootApplication
@EnableResilientMethods
@EnableCaching
@Slf4j
public class SpringbootHttpServiceClientApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringbootHttpServiceClientApplication.class, args);
	}

	@Bean
	RestClientHttpServiceGroupConfigurer groupConfigurer() {
		return groups -> {

			groups.filterByName("json-placeholder").forEachClient((_, builder) ->
					builder
							.defaultHeaders(httpHeaders -> httpHeaders.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE))
							.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
							.baseUrl("https://jsonplaceholder.typicode.com")
							//.baseUrl("http://localhost:8080/a")
							.defaultStatusHandler(httpStatusCode -> httpStatusCode.is4xxClientError() || httpStatusCode.is5xxServerError(), (request, response) -> {
								throw new DownstreamException();
							})
							.requestInterceptor((request, body, execution) -> {
								log.info("json-placeholder: {} {}", request.getMethod(), request.getURI());
								return execution.execute(request, body);
							})
			);

			groups.filterByName("github").forEachClient((_, builder) ->
					builder.baseUrl("https://api.github.com"));
		};
	}
}

@ResponseStatus(value = HttpStatus.BAD_GATEWAY, reason = "Downstream service error")
class DownstreamException extends RuntimeException {}

@ImportHttpServices(group = "json-placeholder", types = {JsonPlaceholderClient.class})
@Controller
@ResponseBody
@RequiredArgsConstructor
class WebController {
	final JsonPlaceholderClient jsonPlaceholderClient;

	@GetMapping("/")
	List<User> index() {
		return jsonPlaceholderClient.getUsers();
	}

	@GetMapping("/{id}")
	ResponseEntity<User> get(@PathVariable String id) {
		return ResponseEntity.ok(jsonPlaceholderClient.getUser(id));
	}
}

//@HttpExchange(url = "https://jsonplaceholder.typicode.com") // This is not needed, If you want to use RestClientHttpServiceGroupConfigurer for more control!
interface JsonPlaceholderClient {

	@Cacheable("users")
	@Retryable(maxRetries = 3, maxDelay = 2000)
	@GetExchange("/users")
	List<User> getUsers();

	@Cacheable(value = "users", key = "#id", unless = "#result == null")
	@GetExchange("/users/{id}")
	User getUser(@PathVariable String id);
}

record User(Integer id, String name, String username, String email, Instant timestamp) {

	User {
		timestamp = Instant.now();
	}
}