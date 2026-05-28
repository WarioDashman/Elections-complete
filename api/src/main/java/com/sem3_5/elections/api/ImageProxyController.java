package com.sem3_5.elections.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * REST controller exposing ImageProxy endpoints.
 * 
 * Proxies external image requests (Wikimedia Commons) to avoid browser-side rate limiting.
 * The browser never touches Wikimedia directly — all requests go through this endpoint.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequestMapping("/image-proxy")
public class ImageProxyController {
    private static final Logger log = LoggerFactory.getLogger(ImageProxyController.class);

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private static final String USER_AGENT =
            "ElectionsApp/1.0 (educational project; contact: student@hva.nl)";

    private static final int MAX_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB

    @GetMapping
    public ResponseEntity<byte[]> proxy(@RequestParam("url") String url) {
        if (!isAllowedHost(url)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == 429) {
                log.warn("Rate limited by Wikimedia for URL: {}", url);
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
            }

            if (response.statusCode() != 200) {
                return ResponseEntity.status(response.statusCode()).build();
            }

            byte[] body = response.body();
            if (body.length > MAX_SIZE_BYTES) {
                return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
            }

            String contentType = response.headers()
                    .firstValue("Content-Type")
                    .orElse("image/jpeg");

            // Only proxy image content types
            if (!contentType.startsWith("image/")) {
                return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).build();
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
                    .body(body);

        } catch (IOException | InterruptedException e) {
            log.warn("Failed to proxy image {}: {}", url, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
    }

    private boolean isAllowedHost(String url) {
        try {
            String host = URI.create(url).getHost();
            return host != null && (
                    host.endsWith("wikimedia.org") ||
                    host.endsWith("wikipedia.org") ||
                    host.endsWith("upload.wikimedia.org")
            );
        } catch (Exception e) {
            return false;
        }
    }
}
