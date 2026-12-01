package com.p1.security;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtGatewayFilter extends OncePerRequestFilter {
	private final SecretKey key;

	public JwtGatewayFilter(@Value("${app.jwt.secret}") String secret) {
		// Auth Service signs with the Base64URL-decoded form of this shared secret.
		byte[] decoded = java.util.Base64.getUrlDecoder().decode(secret);
		this.key = Keys.hmacShaKeyFor(decoded);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getRequestURI();
		return path.equals("/api/auth/register") || path.equals("/api/auth/login") || path.equals("/api/auth/refresh")
				|| path.equals("/actuator/health") || request.getMethod().equals("OPTIONS");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String header = request.getHeader("Authorization");
		final io.jsonwebtoken.Claims claims;
		try {
			if (header == null || !header.startsWith("Bearer "))
				throw new IllegalArgumentException("Missing bearer token");
			claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(header.substring(7)).getPayload();
		} catch (Exception ex) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json");
			response.getWriter().write("{\"error\":\"unauthorized\",\"message\":\"A valid bearer token is required\"}");
			return;
		}
		String subject = claims.getSubject();
		String role = claims.get("role", String.class);
		String path = request.getRequestURI();
		String method = request.getMethod();
		boolean adminOnly = (path.equals("/api/orders") && method.equals("GET"))
				|| (path.matches("/api/orders/\\d+/status") && method.equals("PUT"))
				|| (path.matches("/api/products(?:/\\d+)?") && !method.equals("GET"))
				|| (path.matches("/api/inventory/.*") && !method.equals("GET"))
				|| (path.endsWith("/refund") && path.startsWith("/api/payments/"))
				|| path.startsWith("/api/notifications");
		if (adminOnly && !"ADMIN".equals(role)) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator role required");
			return;
		}
		String requestedUser = null;
		if (path.startsWith("/api/cart/"))
			requestedUser = path.substring("/api/cart/".length()).split("/")[0];
		else if (path.startsWith("/api/users/"))
			requestedUser = path.substring("/api/users/".length()).split("/")[0];
		else if (path.startsWith("/api/orders/mine/"))
			requestedUser = path.substring("/api/orders/mine/".length()).split("/")[0];
		else if (path.equals("/api/orders") && method.equals("POST"))
			requestedUser = request.getParameter("userId");
		if (requestedUser != null && !requestedUser.equalsIgnoreCase(subject) && !"ADMIN".equals(role)) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN, "You may only access your own account data");
			return;
		}
		HttpServletRequest trustedRequest = new HttpServletRequestWrapper(request) {
			@Override
			public String getHeader(String name) {
				if ("X-Authenticated-User".equalsIgnoreCase(name))
					return subject;
				if ("X-Authenticated-Role".equalsIgnoreCase(name))
					return role;
				return super.getHeader(name);
			}

			@Override
			public Enumeration<String> getHeaders(String name) {
				if ("X-Authenticated-User".equalsIgnoreCase(name))
					return Collections.enumeration(List.of(subject));
				if ("X-Authenticated-Role".equalsIgnoreCase(name))
					return Collections.enumeration(List.of(role == null ? "" : role));
				return super.getHeaders(name);
			}

			@Override
			public Enumeration<String> getHeaderNames() {
				List<String> names = new ArrayList<>(Collections.list(super.getHeaderNames()));
				names.removeIf(name -> "X-Authenticated-User".equalsIgnoreCase(name)
						|| "X-Authenticated-Role".equalsIgnoreCase(name));
				names.add("X-Authenticated-User");
				if (role != null)
					names.add("X-Authenticated-Role");
				return Collections.enumeration(names);
			}
		};
		chain.doFilter(trustedRequest, response);
	}
}
