package dev.nomena.gopace.importer;

public class UnsupportedFileTypeException extends RuntimeException{
    public UnsupportedFileTypeException(String message) {
        super(message);
    }
}
