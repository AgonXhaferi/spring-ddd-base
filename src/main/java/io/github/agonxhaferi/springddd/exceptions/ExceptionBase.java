package io.github.agonxhaferi.springddd.exceptions;

/**
 * Base class for custom domain exceptions.
 *
 * <p>Port of {@code exception.base.ts}, kept deliberately framework-agnostic.
 * Each subclass exposes a stable {@link #getCode()} (see {@link ExceptionCodes})
 * which survives crossing a process boundary, where {@code instanceof} would
 * not.</p>
 *
 * <p>Unlike the TypeScript original this carries <b>no</b> correlation id and no
 * {@code toSerialized()} method: in Spring, correlation belongs to the request
 * boundary (read it from SLF4J's {@code MDC} / Micrometer Tracing) and the wire
 * representation of an error is {@code org.springframework.http.ProblemDetail}
 * (RFC 9457), produced by a {@code @RestControllerAdvice}. Map this exception's
 * {@link #getCode()} / {@link #getMessage()} / {@link #getMetadata()} there.</p>
 *
 * <p><b>Be careful</b> not to put sensitive info in {@code metadata}; it tends to
 * end up in logs.</p>
 */
public abstract class ExceptionBase extends RuntimeException {

    private final transient Object metadata;

    protected ExceptionBase(String message) {
        this(message, null, null);
    }

    protected ExceptionBase(String message, Throwable cause) {
        this(message, cause, null);
    }

    protected ExceptionBase(String message, Throwable cause, Object metadata) {
        super(message, cause);
        this.metadata = metadata;
    }

    /** Stable, transport-safe code for this exception type. */
    public abstract String getCode();

    public Object getMetadata() {
        return metadata;
    }
}
