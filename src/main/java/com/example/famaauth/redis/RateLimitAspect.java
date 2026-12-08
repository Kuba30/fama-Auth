package com.example.famaauth.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RedissonClient redissonClient;

    @Around("@annotation(com.example.famaauth.redis.RateLimit)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // get annotation
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        // build Redis key from IP or email
        String key = buildKey(rateLimit, joinPoint);
        log.debug("Rate limit check key={}", key);

        // get or create rate limiter in Redis
        RRateLimiter limiter = redissonClient.getRateLimiter(key);
        limiter.trySetRate(
                RateType.OVERALL,
                rateLimit.maxAttempts(),
                rateLimit.durationMinutes(),
                RateIntervalUnit.MINUTES
        );

        // check if allowed
        if (!limiter.tryAcquire(1)) {
            log.warn("Rate limit exceeded key={}", key);
            throw new RuntimeException(
                    "Too many attempts. Try again in " +
                            rateLimit.durationMinutes() + " minute(s).");
        }

        return joinPoint.proceed();
    }

    private String buildKey(RateLimit rateLimit, ProceedingJoinPoint joinPoint) {
        String prefix = rateLimit.keyPrefix();

        // try to get IP from request
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder
                            .currentRequestAttributes();
            String ip = attrs.getRequest().getRemoteAddr();
            return prefix + ":" + ip;
        } catch (Exception e) {
            // fallback to method name
            return prefix + ":" + joinPoint.getSignature().getName();
        }
    }
}