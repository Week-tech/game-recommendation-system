package com.example.push.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {

	public static UserPrincipal getCurrentPrincipal() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getPrincipal() == null) {
			return null;
		}
		if (auth.getPrincipal() instanceof UserPrincipal) {
			return (UserPrincipal) auth.getPrincipal();
		}
		return null;
	}
}

