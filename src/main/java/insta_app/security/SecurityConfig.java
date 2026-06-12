package insta_app.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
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

import insta_app.jwt.JwtFilter;
import insta_app.jwt.JwtService;
import insta_app.jwt.RefreshFilter;
import insta_app.repo.AccessTokenRepo;
import insta_app.repo.RefreshTokenRepo;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final CustomerUserDetailsService customDetails;
	private final AccessTokenRepo accessTokenRepo;
	private final JwtService jwtService;
	private final RefreshTokenRepo refreshTokenRepo;

	public SecurityConfig(CustomerUserDetailsService customDetails,
			AccessTokenRepo accessTokenRepo,
			JwtService jwtService,
			RefreshTokenRepo refreshTokenRepo) {
		this.customDetails = customDetails;
		this.accessTokenRepo = accessTokenRepo;
		this.jwtService = jwtService;
		this.refreshTokenRepo = refreshTokenRepo;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(12);
	}

	@Bean
	 AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
		auth.setPasswordEncoder(passwordEncoder());
		auth.setUserDetailsService(customDetails);
		return auth;
	}

	@Bean
	 SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.csrf(csrf -> csrf.disable())
				.cors(cors -> cors.configurationSource(corsConfigurationSource())) // enable CORS
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/save", "/verify_email", "/login").permitAll()
						.anyRequest().authenticated()
						)
				.sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.addFilterBefore(jwtFilter(), UsernamePasswordAuthenticationFilter.class)
				.addFilterBefore(refreshFilter(), JwtFilter.class)
				.authenticationProvider(authenticationProvider())
				.build();
	}


	@Bean
	 JwtFilter jwtFilter() {
		return new JwtFilter(accessTokenRepo, refreshTokenRepo, jwtService);
	}

	@Bean
	 RefreshFilter refreshFilter() {
		return new RefreshFilter(jwtService, refreshTokenRepo);
	}

	@Bean
	 AuthenticationManager authenticationManager(AuthenticationConfiguration ac) throws Exception {
		return ac.getAuthenticationManager();
	}


	@Bean
	 CorsConfigurationSource corsConfigurationSource() {
	    CorsConfiguration configuration = new CorsConfiguration();
	    configuration.setAllowedOrigins(List.of("http://127.0.0.1:5501")); // exact frontend origin
	    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
	    configuration.setAllowedHeaders(List.of("*"));
	    configuration.setAllowCredentials(true);

	    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
	    source.registerCorsConfiguration("/**", configuration);
	    return source;
	}

}
