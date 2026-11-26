package com.cwm.studentmanagement.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

	@GetMapping("/")
	public String home(Authentication authentication) {
		if (isAuthenticated(authentication)) {
			return hasRole(authentication, "ROLE_STUDENT")
					? "redirect:/student/dashboard"
					: "redirect:/dashboard";
		}
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String login(Authentication authentication) {
		if (isAuthenticated(authentication)) {
			return hasRole(authentication, "ROLE_STUDENT")
					? "redirect:/student/dashboard"
					: "redirect:/dashboard";
		}
		return "login";
	}

	private boolean isAuthenticated(Authentication authentication) {
		return authentication != null
				&& authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken);
	}

	private boolean hasRole(Authentication authentication, String role) {
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> role.equals(authority.getAuthority()));
	}

}
