package com.sem3_5.elections.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.net.Inet4Address;
import java.net.UnknownHostException;
import java.util.Map;
import java.util.Set;

//@EnableWebMvc  -- has a side effect of changing JSON LocalDate format, also impacts cors on unmapped paths
/**
 * Central application configuration providing CORS, JWT settings, and a BCrypt password encoder bean.
 */
@Configuration
public class APIConfig implements WebMvcConfigurer {
    public static final String IP_FORWARDED_FOR = "X-Forwarded-For";

    // path prefixes protected per HTTP method
    private static final Map<String, Set<String>> SECURED_METHOD_PATHS = Map.of(
        "GET",    Set.of("/accounts", "/authentication/me", "/notifications", "/users/me"),
        "POST",   Set.of("/accounts/me", "/forums", "/replies", "/parties", "/notifications", "/users"),
        "PUT",    Set.of("/accounts/me", "/forums", "/replies"),
        "PATCH",  Set.of("/accounts/me"),
        "DELETE", Set.of("/accounts", "/forums", "/replies", "/parties", "/users")
    );

    // a variable reboot signature can be used as an additional security layer in authentication tokens.
    private static final double REBOOT_CODE = 63.0427; // Math.random();

    // The deployed frontend URL (used in CORS + email links)
    @Value("${elections.web.url:http://localhost:5173}")
    private String webUrl;

    // JWT configuration that can be adjusted from application.properties
    @Value("${elections.api.jwt.issuer:private company}")
    private String issuer;

    @Value("${elections.api.jwt.passphrase:this-default-passphrase-is-only-a-fallback-and-must-be-overridden}")
    private String passphrase;

    @Value("${elections.api.jwt.expiration:1200}")
    private int tokenDurationOfValidity;

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns(
                        "http://localhost:*",
                        getHostIPAddressPattern(),
                        "http://*.hva.nl:*",
                        "https://*.hva.nl",
                        webUrl               // production frontend (e.g. https://elections-web.onrender.com)
                )
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE")
                .allowedHeaders(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, IP_FORWARDED_FOR)
                .exposedHeaders(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, IP_FORWARDED_FOR)
                .allowCredentials(true)
        ;
    }

    private String getHostIPAddressPattern() {
        try {
            return "http://" + Inet4Address.getLocalHost().getHostAddress() + ":*";
        } catch (UnknownHostException ignored) {
        }
        return "http://192.168.*.*:*";
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    public Map<String, Set<String>> getSecuredMethodPaths() {
        return SECURED_METHOD_PATHS;
    }

    public String getIssuer() {
        // include a reboot sequence nr in the issuer signature
        //  such that authentication tokens can be revoked after a reboot.
        return String.format("%s-%f", this.issuer, REBOOT_CODE);
    }

    public String getPassphrase() {
        return passphrase;
    }

    public int getTokenDurationOfValidity() {
        return tokenDurationOfValidity;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public void setPassphrase(String passphrase) {
        this.passphrase = passphrase;
    }

    public void setTokenDurationOfValidity(int tokenDurationOfValidity) {
        this.tokenDurationOfValidity = tokenDurationOfValidity;
    }
}
