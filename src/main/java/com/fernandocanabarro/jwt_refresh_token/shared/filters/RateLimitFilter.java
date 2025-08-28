package com.fernandocanabarro.jwt_refresh_token.shared.filters;

// import io.github.bucket4j.Bucket;
// import io.github.bucket4j.BucketConfiguration;
// import io.github.bucket4j.ConsumptionProbe;
// import io.github.bucket4j.distributed.proxy.ProxyManager;
// import jakarta.servlet.Filter;
// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.ServletRequest;
// import jakarta.servlet.ServletResponse;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import lombok.RequiredArgsConstructor;

// import org.springframework.core.annotation.Order;
// import org.springframework.http.MediaType;
// import org.springframework.stereotype.Component;

// import java.io.IOException;
// import java.time.Instant;
// import java.util.concurrent.TimeUnit;
// import java.util.function.Supplier;

// @Component
// @RequiredArgsConstructor
// @Order(1)
// public class RateLimitFilter implements Filter {

//     private final Supplier<BucketConfiguration> bucketConfiguration;
//     private final ProxyManager<String> proxyManager;

//     @Override
//     public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
//         HttpServletRequest httpRequest = (HttpServletRequest) servletRequest;
//         if (httpRequest.getRequestURI().startsWith("/h2-console")) {
//             filterChain.doFilter(servletRequest, servletResponse);
//             return;
//         }
//         String key = httpRequest.getRemoteAddr();
//         Bucket bucket = proxyManager.builder().build(key, bucketConfiguration);
//         HttpServletResponse httpResponse = (HttpServletResponse) servletResponse;
//         ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
//         if (probe.isConsumed()) {
//             httpResponse.setHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
//             filterChain.doFilter(servletRequest, servletResponse);
//         } 
//         else {
//             sendRateLimitExceededResponse(httpRequest, httpResponse, probe.getNanosToWaitForRefill());
//             return;
//         }
//     }

//     private void sendRateLimitExceededResponse(HttpServletRequest request, HttpServletResponse response, long timeLeft) throws IOException {
//         response.setContentType(MediaType.APPLICATION_JSON_VALUE);
//         response.setHeader("X-Rate-Limit-Retry-After-Seconds", "" + TimeUnit.NANOSECONDS.toSeconds(timeLeft));
//         response.setStatus(429);
//         StringBuilder responseBody = new StringBuilder();
//         responseBody.append("{\n");
//         responseBody.append("\t\"timestamp\": \"").append(Instant.now()).append("\",\n");
//         responseBody.append("\t\"status\": 429,\n");
//         responseBody.append("\t\"error\": \"Too Many Requests\",\n");
//         responseBody.append("\t\"message\": \"Rate limit exceeded\"\n");
//         responseBody.append("\t\"path\": \"").append(request.getRequestURI()).append("\"\n");
//         responseBody.append("}");
//         response.getWriter().write(responseBody.toString());
//     }

// }
