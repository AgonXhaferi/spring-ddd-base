package io.github.agonxhaferi.springddd.exceptions;

/**
 * Indicates that an entity was not found.
 */
public class NotFoundException extends ExceptionBase {

    public static final String DEFAULT_MESSAGE = "Not found";

    public NotFoundException() {
        super(DEFAULT_MESSAGE);
    }

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String getCode() {
        return ExceptionCodes.NOT_FOUND;
    }
}
