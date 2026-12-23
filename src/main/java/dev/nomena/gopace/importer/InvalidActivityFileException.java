package dev.nomena.gopace.importer;

public class InvalidActivityFileException extends RuntimeException {
    public InvalidActivityFileException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidActivityFileException(String message) {
        super(message);
    }
}
