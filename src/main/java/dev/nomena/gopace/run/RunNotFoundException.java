package dev.nomena.gopace.run;

public class RunNotFoundException extends RuntimeException {
    public RunNotFoundException(Long id){
        super("Run "+id+" not found");
    }
}
