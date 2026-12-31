package org.polling.pollingapp.security;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final JwtAuthFilter jwtAuthFilter;

	// Comma-separated list of allowed origins; override via CORS_ALLOWED_ORIGINS
	// env var
	@Value("${cors.allowed-origins:http://localhost:4200}")
	private String allowedOrigins;

	public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
		this.jwtAuthFilter = jwtAuthFilter;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.cors(cors -> cors.configurationSource(corsConfigurationSource())).csrf(csrf -> csrf.disable()) // Disable
																											// CSRF
																											// since we
																											// use JWT
																											// tokens
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						// Health checks (ALB)
						.requestMatchers("/actuator/health", "/actuator/info").permitAll()
						// Public endpoints - no authentication required
						.requestMatchers("/api/auth/**").permitAll()
						// Protected endpoints - authentication required
						.requestMatchers(HttpMethod.GET, "/api/polls/saved", "/api/polls/my").authenticated()
						.requestMatchers(HttpMethod.POST, "/api/polls/vote").authenticated()
						.requestMatchers(HttpMethod.POST, "/api/polls").authenticated()
						.requestMatchers(HttpMethod.PUT, "/api/polls/**").authenticated()
						.requestMatchers(HttpMethod.DELETE, "/api/polls/**").authenticated()
						.requestMatchers("/api/users/**").authenticated()
						// Public poll reads must follow the protected personal-poll rules
						.requestMatchers(HttpMethod.GET, "/api/polls/**").permitAll()
						// Everything else requires authentication
						.anyRequest().authenticated())
				// Add our JWT filter before the default Spring Security authentication filter
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("*"));
		config.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}
}
