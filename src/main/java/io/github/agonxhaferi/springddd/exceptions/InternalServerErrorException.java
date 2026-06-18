package io.github.agonxhaferi.springddd.exceptions;

/**
 * Indicates an internal server error that doesn't fall under any other error.
 */
public class InternalServerErrorException extends ExceptionBase {

    public static final String DEFAULT_MESSAGE = "Internal server error";

    public InternalServerErrorException() {
        super(DEFAULT_MESSAGE);
    }

    public InternalServerErrorException(String message) {
        super(message);
    }

    public InternalServerErrorException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String getCode() {
        return ExceptionCodes.INTERNAL_SERVER_ERROR;
    }
}
