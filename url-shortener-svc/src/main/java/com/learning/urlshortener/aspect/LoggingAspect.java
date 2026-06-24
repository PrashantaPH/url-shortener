package com.learning.urlshortener.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Cross-cutting logging via Spring AOP that enriches every controller/service call with
 * {@link MDC} (Mapped Diagnostic Context) data, so all log lines for a single request share
 * the same {@code requestId} and show the executing {@code method}.
 *
 * <p>Why an aspect? It keeps the logging/correlation concern out of the business code:
 * controllers and services stay clean while every invocation is consistently traced.
 *
 * <p>The first method entered for a request "owns" the {@code requestId} and is responsible
 * for clearing it, ensuring the value does not leak across pooled request threads.
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Pointcut("within(com.learning.urlshortener.controller..*)")
    public void controllerLayer() {
    }

    @Pointcut("within(com.learning.urlshortener.service..*)")
    public void serviceLayer() {
    }

    @Around("controllerLayer() || serviceLayer()")
    public Object logWithMdc(ProceedingJoinPoint joinPoint) throws Throwable {
        boolean requestIdOwner = false;
        if (MDC.get(MdcKeys.REQUEST_ID) == null) {
            MDC.put(MdcKeys.REQUEST_ID, UUID.randomUUID().toString().substring(0, 8));
            requestIdOwner = true;
        }

        String method = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();
        String previousMethod = MDC.get(MdcKeys.METHOD);
        MDC.put(MdcKeys.METHOD, method);

        long startNanos = System.nanoTime();
        try {
            log.debug("--> entering");
            Object result = joinPoint.proceed();
            log.debug("<-- exiting ({} ms)", elapsedMillis(startNanos));
            return result;
        } catch (Throwable ex) {
            log.error("x-- failed ({} ms): {}", elapsedMillis(startNanos), ex.toString());
            throw ex;
        } finally {
            if (previousMethod != null) {
                MDC.put(MdcKeys.METHOD, previousMethod);
            } else {
                MDC.remove(MdcKeys.METHOD);
            }
            if (requestIdOwner) {
                MDC.remove(MdcKeys.REQUEST_ID);
            }
        }
    }

    private static long elapsedMillis(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
