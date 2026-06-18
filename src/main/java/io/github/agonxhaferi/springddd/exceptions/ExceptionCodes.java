package io.github.agonxhaferi.springddd.exceptions;

/**
 * Stable string codes for custom exceptions.
 *
 * <p>Port of {@code exception.codes.ts}. A {@code code} string is preferred over
 * {@code instanceof} checks because once an exception crosses a process boundary
 * (microservice, queue, RPC) its type is lost but the code survives. Keeping the
 * codes in one place makes them easy to share with a receiving side.</p>
 */
public final class ExceptionCodes {

    private ExceptionCodes() {
    }

    public static final String ARGUMENT_INVALID = "GENERIC.ARGUMENT_INVALID";
    public static final String ARGUMENT_OUT_OF_RANGE = "GENERIC.ARGUMENT_OUT_OF_RANGE";
    public static final String ARGUMENT_NOT_PROVIDED = "GENERIC.ARGUMENT_NOT_PROVIDED";
    public static final String NOT_FOUND = "GENERIC.NOT_FOUND";
    public static final String CONFLICT = "GENERIC.CONFLICT";
    public static final String INTERNAL_SERVER_ERROR = "GENERIC.INTERNAL_SERVER_ERROR";
}
