package com.fernandocanabarro.jwt_refresh_token.shared.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    long capacity() default 60;
    long refillTokens() default 60;
    long refillPeriod() default 1;
    TimeUnit refillUnit() default TimeUnit.MINUTES;
}
