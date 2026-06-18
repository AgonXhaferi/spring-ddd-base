package io.github.agonxhaferi.springddd.exceptions;

/**
 * Indicates that an incorrect argument was provided to a method/constructor.
 */
public class ArgumentInvalidException extends ExceptionBase {

    public ArgumentInvalidException(String message) {
        super(message);
    }

    public ArgumentInvalidException(String message, Throwable cause) {
        super(message, cause);
    }

    public ArgumentInvalidException(String message, Throwable cause, Object metadata) {
        super(message, cause, metadata);
    }

    @Override
    public String getCode() {
        return ExceptionCodes.ARGUMENT_INVALID;
    }
}
