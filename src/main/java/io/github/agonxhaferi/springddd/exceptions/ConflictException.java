package io.github.agonxhaferi.springddd.exceptions;

/**
 * Indicates conflicting entities (usually in the database).
 */
public class ConflictException extends ExceptionBase {

    public ConflictException(String message) {
        super(message);
    }

    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }

    public ConflictException(String message, Throwable cause, Object metadata) {
        super(message, cause, metadata);
    }

    @Override
    public String getCode() {
        return ExceptionCodes.CONFLICT;
    }
}
