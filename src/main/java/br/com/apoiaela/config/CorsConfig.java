package br.com.apoiaela.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

	private final List<String> allowedOrigins;

	public CorsConfig(
			@Value("${CORS_ALLOWED_ORIGINS:http://localhost:5173}") String configuredOrigins
	) {
		this.allowedOrigins = Arrays.stream(configuredOrigins.split(","))
			.map(String::trim)
			.filter(origin -> !origin.isEmpty())
			.toList();

		if (this.allowedOrigins.isEmpty()
				|| this.allowedOrigins.stream().anyMatch(origin -> origin.contains("*"))) {
			throw new IllegalArgumentException(
					"CORS_ALLOWED_ORIGINS must contain explicit origins; wildcard origins are not allowed"
			);
		}
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
			.allowedOrigins(allowedOrigins.toArray(String[]::new))
			.allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
			.allowedHeaders("Authorization", "Content-Type", "Accept", "X-CSRF-TOKEN")
			.allowCredentials(true)
			.maxAge(3600);
	}

}
