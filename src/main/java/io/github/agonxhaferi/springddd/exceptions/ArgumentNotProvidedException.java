package io.github.agonxhaferi.springddd.exceptions;

/**
 * Indicates that an argument was not provided
 * (empty object/array, {@code null}, etc).
 */
public class ArgumentNotProvidedException extends ExceptionBase {

    public ArgumentNotProvidedException(String message) {
        super(message);
    }

    public ArgumentNotProvidedException(String message, Throwable cause) {
        super(message, cause);
    }

    public ArgumentNotProvidedException(String message, Throwable cause, Object metadata) {
        super(message, cause, metadata);
    }

    @Override
    public String getCode() {
        return ExceptionCodes.ARGUMENT_NOT_PROVIDED;
    }
}
