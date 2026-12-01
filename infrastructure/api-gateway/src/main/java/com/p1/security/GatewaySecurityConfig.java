package com.p1.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
public class GatewaySecurityConfig {
	@Bean
	SecurityFilterChain gatewaySecurity(HttpSecurity http, JwtGatewayFilter jwt) throws Exception {
		return http.csrf(csrf -> csrf.disable()).cors(cors -> {
		}).sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(a -> a.anyRequest().permitAll())
				.addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class).build();
	}
}
