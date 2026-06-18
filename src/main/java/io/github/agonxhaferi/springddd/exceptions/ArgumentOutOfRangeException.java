package io.github.agonxhaferi.springddd.exceptions;

/**
 * Indicates that an argument is out of the allowed range
 * (e.g. incorrect string/array length, number outside min/max).
 */
public class ArgumentOutOfRangeException extends ExceptionBase {

    public ArgumentOutOfRangeException(String message) {
        super(message);
    }

    public ArgumentOutOfRangeException(String message, Throwable cause) {
        super(message, cause);
    }

    public ArgumentOutOfRangeException(String message, Throwable cause, Object metadata) {
        super(message, cause, metadata);
    }

    @Override
    public String getCode() {
        return ExceptionCodes.ARGUMENT_OUT_OF_RANGE;
    }
}
