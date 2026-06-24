package com.learning.urlshortener.aspect;

import com.learning.urlshortener.util.Constants;

/**
 * Convenience aliases for the SLF4J {@link org.slf4j.MDC} keys, delegating to the central
 * {@link Constants.Mdc} definitions. These are referenced by the {@link LoggingAspect} and
 * by the logging pattern in logback-spring.xml ({@code %X{requestId}}, {@code %X{method}}).
 */
public final class MdcKeys {

    public static final String REQUEST_ID = Constants.Mdc.REQUEST_ID;
    public static final String METHOD = Constants.Mdc.METHOD;

    private MdcKeys() {
    }
}
