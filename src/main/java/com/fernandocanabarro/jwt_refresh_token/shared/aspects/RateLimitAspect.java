package com.fernandocanabarro.jwt_refresh_token.shared.aspects;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fernandocanabarro.jwt_refresh_token.shared.annotations.RateLimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Profile("!test")
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final ProxyManager<String> proxyManager;
    private final Supplier<BucketConfiguration> defaultBucketConfig;

    @Around("execution(* com.fernandocanabarro..*(..)) && @within(restController)")
    public Object rateLimitEndpoint(ProceedingJoinPoint pjp, RestController restController) throws Throwable {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return pjp.proceed();
        }
        HttpServletRequest request = attrs.getRequest();
        HttpServletResponse response = attrs.getResponse();
        String key = request.getRemoteAddr() + ":" + request.getMethod() + ":" + request.getRequestURI();

        MethodSignature signature = (MethodSignature) pjp.getSignature();
        RateLimit rateLimit = signature.getMethod().getAnnotation(RateLimit.class);
        BucketConfiguration config = (rateLimit != null) ? createCustomConfig(rateLimit) : defaultBucketConfig.get();
        Bucket bucket = proxyManager.builder().build(key, () -> config);
        
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            if (response != null) {
                response.setHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            }
            return pjp.proceed();
        } else {
            this.sendRateLimitExceededResponse(request, response, probe.getNanosToWaitForRefill());
            return null;
        }
    }

    private BucketConfiguration createCustomConfig(RateLimit rateLimit) {
        return BucketConfiguration.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(rateLimit.capacity())
                        .refillIntervally(rateLimit.refillTokens(),
                                Duration.of(rateLimit.refillPeriod(), rateLimit.refillUnit().toChronoUnit()))
                        .build())
                .build();
    }

    private void sendRateLimitExceededResponse(HttpServletRequest request, HttpServletResponse response, long timeLeft)
            throws IOException {
        long secondsToWait = TimeUnit.NANOSECONDS.toSeconds(timeLeft);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("X-Rate-Limit-Retry-After-Seconds",
                String.valueOf(secondsToWait));
        response.setStatus(429);
        String errorResponse = """
            {
                "timestamp": "%s",
                "status": 429,
                "error": "Too Many Requests",
                "message": "Rate limit exceeded. Try again in %d seconds.",
                "path": "%s"
            }
        """.formatted(Instant.now().toString(), secondsToWait, request.getRequestURI());
            
        response.getWriter().write(errorResponse);
    }
}
