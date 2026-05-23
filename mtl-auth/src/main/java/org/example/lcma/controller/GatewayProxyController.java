package org.example.lcma.controller;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.example.lcma.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestOperations;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
public class GatewayProxyController {

    private static final Logger log = LoggerFactory.getLogger(GatewayProxyController.class);

    @Autowired
    @Qualifier("loadBalancedRestTemplate")
    private RestOperations loadBalancedRestTemplate;

    @Autowired
    @Qualifier("localRestTemplate")
    private RestOperations localRestTemplate;

    @Autowired
    private JwtTokenProvider tokenProvider;

    private static final Map<String, String> PATH_TO_SERVICE = new HashMap<>();

    static {
        PATH_TO_SERVICE.put("/portal/", "MTL-PORTAL-SERVICE");
        PATH_TO_SERVICE.put("/api/v1/annuity/", "MTL-ANNUITY-SERVICE");
        PATH_TO_SERVICE.put("/api/v1/fpayable/", "MTL-FINANCE-PAYABLE-SERVICE");
        PATH_TO_SERVICE.put("/api/v1/freceivable/", "MTL-FINANCE-RECEIVABLE-SERVICE");
        PATH_TO_SERVICE.put("/api/v1/insurance/", "MTL-INSURANCE-SERVICE");
        PATH_TO_SERVICE.put("/api/v1/pension/", "MTL-PENSION-SERVICE");
        PATH_TO_SERVICE.put("/api/v1/reciprocal/", "MTL-RECIPROCAL-SERVICE");
        PATH_TO_SERVICE.put("/api/v1/reporting/", "MTL-REPORTING-SERVICE");
    }

    @RequestMapping(value = {
        "/portal/**",
        "/api/v1/annuity/**",
        "/api/v1/fpayable/**",
        "/api/v1/freceivable/**",
        "/api/v1/insurance/**",
        "/api/v1/pension/**",
        "/api/v1/reciprocal/**",
        "/api/v1/reporting/**",
        "/auth/**"
    }, method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> handlePreflight(HttpServletRequest request) {
        // Answer OPTIONS preflight here — never forward to downstream services.
        // Downstream CORS headers reference their own port (e.g. 8092) not the gateway port (8080),
        // which causes the browser to reject the response.
        HttpHeaders headers = buildCorsHeaders(request.getHeader(HttpHeaders.ORIGIN));
        return ResponseEntity.ok().headers(headers).build();
    }

    @RequestMapping(value = {
        "/portal/**",
        "/api/v1/annuity/**",
        "/api/v1/fpayable/**",
        "/api/v1/freceivable/**",
        "/api/v1/insurance/**",
        "/api/v1/pension/**",
        "/api/v1/reciprocal/**",
        "/api/v1/reporting/**",
        "/auth/**"
    })
    public ResponseEntity<byte[]> proxyRequest(
            HttpServletRequest request, 
            @RequestBody(required = false) byte[] body) {
        
        String path = request.getRequestURI();
        String method = request.getMethod();
        log.info("Proxying request: {} {}", method, path);

        // 1. Identify downstream service and resolve path
        String serviceName = null;
        String resolvedPath = path;
        boolean isLocal = false;

        if (path.startsWith("/portal/")) {
            serviceName = "MTL-PORTAL-SERVICE";
            resolvedPath = path.substring("/portal".length()); // strip "/portal" -> leaving e.g. "/v3/api-docs" or "/api/v1/invoices"
        } else if (path.startsWith("/auth/")) {
            isLocal = true;
            resolvedPath = path.substring(5); // strip "/auth" -> leaving e.g. "/api/v1/auth/login"
        } else {
            for (Map.Entry<String, String> entry : PATH_TO_SERVICE.entrySet()) {
                if (path.startsWith(entry.getKey())) {
                    serviceName = entry.getValue();
                    break;
                }
            }
        }

        if (serviceName == null && !isLocal) {
            log.warn("Proxy: Route not found for path {}", path);
            return createErrorResponse(HttpStatus.NOT_FOUND, "Route not found", path);
        }

        // 2. Prepare headers
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            if (!HttpHeaders.HOST.equalsIgnoreCase(name)) {
                headers.addAll(name, Collections.list(request.getHeaders(name)));
            }
        }

        // 3. Enforce JWT authentication for protected routes
        if (!isPublicPath(path)) {
            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Proxy: Unauthorized attempt to reach protected route {}", path);
                return createErrorResponse(HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header", path);
            }

            try {
                String jwt = authHeader.substring(7);
                Claims claims = tokenProvider.getClaims(jwt);
                if (!"ACCESS".equals(claims.get("type"))) {
                    throw new IllegalArgumentException("Not an access token");
                }

                // Inject user headers expected by downstream services
                headers.set("X-User-Id", claims.getSubject());
                headers.set("X-User-Email", String.valueOf(claims.get("email", String.class)));
                
                Object rolesObj = claims.get("roles");
                if (rolesObj instanceof List) {
                    headers.set("X-Roles", String.join(",", (List<String>) rolesObj));
                } else if (rolesObj != null) {
                    headers.set("X-Roles", String.valueOf(rolesObj));
                }

                if (claims.get("tenantId") != null) {
                    headers.set("X-Claim-tenantId", String.valueOf(claims.get("tenantId")));
                }
                if (claims.get("employerId") != null) {
                    headers.set("X-Claim-employerId", String.valueOf(claims.get("employerId")));
                }
            } catch (Exception e) {
                log.error("Proxy: JWT validation failed for route {}. Error: {}", path, e.getMessage());
                return createErrorResponse(HttpStatus.UNAUTHORIZED, "JWT validation failed: " + e.getMessage(), path);
            }
        }

        // 4. Build target URL
        String query = request.getQueryString();
        String targetUrl;
        if (isLocal) {
            targetUrl = "http://localhost:8080" + resolvedPath + (query != null ? "?" + query : "");
        } else {
            targetUrl = "http://" + serviceName + resolvedPath + (query != null ? "?" + query : "");
        }

        // 5. Execute request
        HttpEntity<byte[]> entity = new HttpEntity<>(body, headers);
        RestOperations restTemplateToUse = isLocal ? localRestTemplate : loadBalancedRestTemplate;

        try {
            log.info("Proxy: Forwarding to target URL: {}", targetUrl);
            return restTemplateToUse.exchange(
                    targetUrl,
                    HttpMethod.valueOf(method),
                    entity,
                    byte[].class
            );
        } catch (HttpStatusCodeException ex) {
            log.warn("Proxy: Downstream service returned error code {}. Body: {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            HttpHeaders responseHeaders = new HttpHeaders();
            ex.getResponseHeaders().forEach((key, values) -> {
                // Strip downstream CORS headers — gateway's own CORS filter handles them
                if (!HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN.equalsIgnoreCase(key)
                    && !HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS.equalsIgnoreCase(key)
                    && !HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS.equalsIgnoreCase(key)
                    && !HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS.equalsIgnoreCase(key)
                    && !HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS.equalsIgnoreCase(key)) {
                    responseHeaders.addAll(key, values);
                }
            });
            return new ResponseEntity<>(ex.getResponseBodyAsByteArray(), responseHeaders, ex.getStatusCode());
        } catch (Exception ex) {
            String errMsg = ex.getMessage();
            if (errMsg != null && errMsg.contains("No instances available")) {
                log.error("Proxy: Service '{}' is not available in Eureka for path {}", serviceName, path);
                return createErrorResponse(HttpStatus.SERVICE_UNAVAILABLE,
                        "Service unavailable: '" + serviceName + "' has no running instances. Please start the service and ensure it is registered in Eureka.", path);
            }
            log.error("Proxy: Failed to execute request on {}. Error: {}", targetUrl, ex.getMessage());
            return createErrorResponse(HttpStatus.BAD_GATEWAY, "Gateway Error: " + ex.getMessage(), path);
        }
    }

    private ResponseEntity<byte[]> createErrorResponse(HttpStatus status, String message, String path) {
        String timestamp = java.time.format.DateTimeFormatter.ISO_INSTANT.format(java.time.Instant.now());
        String json = String.format(
            "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
            timestamp,
            status.value(),
            status.getReasonPhrase(),
            message.replace("\"", "\\\""),
            path
        );
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private boolean isPublicPath(String path) {
        if (path.contains("/api/v1/auth/")) {
            return !path.contains("/profile") && !path.contains("/change-password");
        }
        return path.contains("/v3/api-docs") || 
               path.contains("/swagger-ui") || 
               path.contains("/swagger-ui.html") ||
               path.contains("/actuator/") ||
               path.contains("/api/v1/portal/member") ||
               path.contains("/api/v1/reports") ||
               path.contains("/api/v1/invoices");
    }

    private HttpHeaders buildCorsHeaders(String requestOrigin) {
        HttpHeaders headers = new HttpHeaders();
        // Allow the requesting origin (or * if none sent)
        headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                (requestOrigin != null && !requestOrigin.isBlank()) ? requestOrigin : "*");
        headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, PUT, DELETE, OPTIONS, PATCH");
        headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
                "Authorization, Content-Type, X-Requested-With, Accept, Origin, X-User-Id, X-User-Email, X-Roles");
        headers.set(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
                "Authorization, Content-Disposition");
        headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");
        headers.set(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600"); // cache preflight for 1 hour
        return headers;
    }
}
