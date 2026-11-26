package com.cwm.studentmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

@Configuration
@EnableWebSecurity
public class SpringConfig {

	private static final String[] PUBLIC_PATH = {
			"/",
			"/login",
			"/css/**",
			"/images/**",
			"/js/**",
			"/error",
			"/favicon.ico"
	};

	@Bean
	@Order(1)
	public SecurityFilterChain studentSecurityFilterChain(HttpSecurity http) throws Exception {
		http
				.securityMatcher("/student/**")
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/student/login").permitAll()
						.anyRequest().hasRole("STUDENT"))
				.formLogin(form -> form
						.loginPage("/student/login")
						.loginProcessingUrl("/student/login")
						.usernameParameter("email")
						.successHandler(studentLoginSuccessHandler())
						.failureUrl("/student/login?error")
						.permitAll())
				.logout(logout -> logout
						.logoutUrl("/student/logout")
						.logoutSuccessUrl("/student/login?logout")
						.invalidateHttpSession(true)
						.clearAuthentication(true)
						.deleteCookies("JSESSIONID")
						.permitAll())
				.exceptionHandling(ex -> ex.accessDeniedHandler(roleAwareAccessDeniedHandler()));

		return http.build();
	}

	@Bean
	@Order(2)
	public SecurityFilterChain adminSecurityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(PUBLIC_PATH).permitAll()
						.anyRequest().hasRole("ADMIN"))
				.formLogin(form -> form
						.loginPage("/login")
						.loginProcessingUrl("/login")
						.successHandler(adminLoginSuccessHandler())
						.permitAll())
				.logout(logout -> logout
						.logoutUrl("/logout")
						.logoutSuccessUrl("/login?logout")
						.invalidateHttpSession(true)
						.clearAuthentication(true)
						.deleteCookies("JSESSIONID")
						.permitAll())
				.exceptionHandling(ex -> ex.accessDeniedHandler(roleAwareAccessDeniedHandler()));

		return http.build();
	}

	@Bean
	public AuthenticationSuccessHandler studentLoginSuccessHandler() {
		return (request, response, authentication) -> {
			if (hasRole(authentication, "ROLE_STUDENT")) {
				response.sendRedirect("/student/dashboard");
				return;
			}
			new SecurityContextLogoutHandler().logout(request, response, authentication);
			response.sendRedirect("/student/login?error");
		};
	}

	@Bean
	public AuthenticationSuccessHandler adminLoginSuccessHandler() {
		return (request, response, authentication) -> {
			if (hasRole(authentication, "ROLE_STUDENT")) {
				response.sendRedirect("/student/dashboard");
				return;
			}
			response.sendRedirect("/dashboard");
		};
	}

	@Bean
	public AccessDeniedHandler roleAwareAccessDeniedHandler() {
		return (request, response, accessDeniedException) -> {
			Authentication auth = org.springframework.security.core.context.SecurityContextHolder
					.getContext().getAuthentication();
			if (hasRole(auth, "ROLE_STUDENT")) {
				response.sendRedirect("/student/dashboard");
				return;
			}
			if (hasRole(auth, "ROLE_ADMIN")) {
				response.sendRedirect("/dashboard");
				return;
			}
			response.sendRedirect("/login");
		};
	}

	private boolean hasRole(Authentication authentication, String role) {
		if (authentication == null) {
			return false;
		}
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> role.equals(authority.getAuthority()));
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
