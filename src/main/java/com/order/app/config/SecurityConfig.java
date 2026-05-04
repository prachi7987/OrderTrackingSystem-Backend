package com.order.app.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.order.app.utils.Filter;

@EnableWebSecurity
@Configuration
public class SecurityConfig {
	@Autowired
	private Filter filter;
	  @Bean
	    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
			http
			.cors(cors -> {})
	                .csrf(csrf -> csrf.disable())
	                .authorizeHttpRequests(auth -> auth
	                        .requestMatchers("/api/auth/**").permitAll()
	                        .requestMatchers("/api/products").permitAll()
	                        .requestMatchers("/api/products/**").permitAll()
	                        
	                        .requestMatchers("/api/products/**").hasAnyRole("ADMIN","CUSTOMER")
	                        .requestMatchers("/api/orders/my").hasRole("CUSTOMER")
	                        .requestMatchers("/api/orders").hasAnyRole("ADMIN","CUSTOMER")
	                        .requestMatchers("/api/orders/**").permitAll()
	                        .requestMatchers(
	                                "/v3/api-docs/**",
	                                "/swagger-ui/**",
	                                "/swagger-ui.html",
	                                "/v2/api-docs/**",
	                                "/swagger-resources/**",
	                                "/webjars/**",
	                                "/actuator/**"
	                        ).permitAll()
	                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
	                        .requestMatchers("/uploads/**").permitAll()
	                        .requestMatchers("/ws/**").permitAll()
	                        .requestMatchers("/api/notifications/**").permitAll()
	                        .requestMatchers("/orders/*/invoice").permitAll()
	                        .requestMatchers("/api/revenue/**").permitAll()
	                        .requestMatchers("/api/**").permitAll()
	                        
	                        
	     
	                        
	                        .anyRequest().authenticated()
	                )
	                .sessionManagement(sessionManagement ->
	                        sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
	                )
	                .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class);

	        return http.build();
	    }

	  @Bean
	  public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
	      return config.getAuthenticationManager();
	  }
}
