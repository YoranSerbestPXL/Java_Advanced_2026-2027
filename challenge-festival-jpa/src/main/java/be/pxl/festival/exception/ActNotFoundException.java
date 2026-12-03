package be.pxl.festival.exception;

public class ActNotFoundException extends RuntimeException {

    public ActNotFoundException(Long id) {
        super("Act met id " + id + " bestaat niet");
    }
}
