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

@Component
@RequiredArgsConstructor
public class JWTRequestFilter extends OncePerRequestFilter {

    private final APIConfig apiConfig;

    @Override
    public void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                 @NonNull FilterChain chain) throws IOException, ServletException {

        String servletPath = request.getServletPath();

        String method = request.getMethod();

        // OPTIONS requests and non-secured paths pass through without a token check
        boolean isSecured = this.apiConfig.getSecuredMethodPaths()
                .getOrDefault(method, Set.of())
                .stream().anyMatch(servletPath::startsWith);

        if (HttpMethod.OPTIONS.matches(method) || !isSecured) {
            chain.doFilter(request, response);
            return;
        }

        // extract the JWT from the HttpOnly cookie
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

        if (token == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No token provided. You need to log in first.");
            return;
        }

        JWToken jwToken = null;
        try {
            jwToken = JWToken.decode(token, this.apiConfig.getIssuer(), this.apiConfig.getPassphrase());
        } catch (RuntimeException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, e.getMessage() + " You need to log in first.");
            return;
        }

        String sourceIpAddress = JWToken.getIpAddress(request);

        if (sourceIpAddress == null || !sourceIpAddress.equals(jwToken.getIpAddress())) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    "Cannot identify or validate your source IP-Address.");
            return;
        }

        request.setAttribute(JWToken.JWT_ATTRIBUTE_NAME, jwToken);

        chain.doFilter(request, response);
    }
}
