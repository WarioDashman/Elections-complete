package com.sem3_5.elections.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sem3_5.elections.config.APIConfig;

import jakarta.servlet.ServletException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * Servlet filter that validates the JWT cookie on every request and sets the token attribute.
 */
/**
 * Servlet filter that validates the JWT bearer token on every incoming request.
 */
@Component
@RequiredArgsConstructor
public class JWTRequestFilter extends OncePerRequestFilter {

    private final APIConfig apiConfig;

    @Override
    public void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                 @NonNull FilterChain chain) throws IOException, ServletException {

        String servletPath = request.getServletPath();
        String method = request.getMethod();

        if (HttpMethod.OPTIONS.matches(method)) {
            chain.doFilter(request, response);
            return;
        }

        boolean isSecured = this.apiConfig.getSecuredMethodPaths()
                .getOrDefault(method, Set.of())
                .stream().anyMatch(servletPath::startsWith);

        // Always try to decode the JWT cookie if present — even on non-secured paths.
        // This allows controllers to optionally read the current user (e.g. for likedByMe).
        String token = null;
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwt_token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        JWToken jwToken = null;
        if (token != null) {
            try {
                JWToken decoded = JWToken.decode(token, this.apiConfig.getIssuer(), this.apiConfig.getPassphrase());
                String sourceIpAddress = JWToken.getIpAddress(request);
                if (sourceIpAddress != null && sourceIpAddress.equals(decoded.getIpAddress())) {
                    jwToken = decoded;
                    request.setAttribute(JWToken.JWT_ATTRIBUTE_NAME, jwToken);
                }
            } catch (RuntimeException ignored) {
                // Invalid token — fine for non-secured paths, blocked below for secured ones
            }
        }

        if (isSecured && jwToken == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    token == null ? "No token provided. You need to log in first."
                                 : "Invalid or expired token. You need to log in again.");
            return;
        }

        chain.doFilter(request, response);
    }
}
