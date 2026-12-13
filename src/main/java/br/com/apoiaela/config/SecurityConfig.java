package br.com.apoiaela.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import br.com.apoiaela.accounts.AccountService;

@Configuration
@Import(CorsConfig.class)
public class SecurityConfig {

	@Bean
	public SecurityContextRepository securityContextRepository() {
		return new HttpSessionSecurityContextRepository();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			SecurityContextRepository securityContextRepository,
			UrlBasedCorsConfigurationSource corsConfigurationSource
	) throws Exception {
		http
			.csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository()))
				.cors(cors -> cors.configurationSource(corsConfigurationSource))
			.securityContext(context -> context.securityContextRepository(securityContextRepository))
			.exceptionHandling(errors -> errors
				.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/error", "/api/auth/csrf", "/api/auth/login").permitAll()
				.requestMatchers(HttpMethod.POST, "/api/accounts", "/api/volunteers").permitAll()
                .requestMatchers("/api/volunteers/me", "/api/support-requests/queue", "/api/support-requests/queue/**")
                    .hasRole("VOLUNTEER")
                .requestMatchers("/api/support-requests", "/api/support-requests/**").hasRole("APPLICANT")
				.requestMatchers("/api/accounts/me").authenticated()
				.requestMatchers("/api/auth/logout").authenticated()
				.requestMatchers("/api/offers/mine", "/api/offers/mine/**")
					.hasAnyRole("PROFESSIONAL", "NGO", "COMPANY")
				.requestMatchers("/api/admin/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.GET, "/api/support/**", "/api/offers/**").permitAll()
				.requestMatchers("/api/support/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.POST, "/api/offers/**")
					.hasAnyRole("PROFESSIONAL", "NGO", "COMPANY")
				.requestMatchers(HttpMethod.PUT, "/api/offers/**")
					.hasAnyRole("PROFESSIONAL", "NGO", "COMPANY")
				.requestMatchers(HttpMethod.DELETE, "/api/offers/**")
					.hasAnyRole("PROFESSIONAL", "NGO", "COMPANY")
				.anyRequest().denyAll());
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationProvider accountAuthenticationProvider(
			AccountService accountService,
			PasswordEncoder passwordEncoder
	) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(accountService);
		provider.setPasswordEncoder(passwordEncoder);
		return provider;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationProvider accountAuthenticationProvider) {
		return new ProviderManager(accountAuthenticationProvider);
	}

}
