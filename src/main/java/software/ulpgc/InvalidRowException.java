package software.ulpgc;

public class InvalidRowException extends RuntimeException {
    public InvalidRowException(int lineNumber, String reason) {
        super("Row " + lineNumber + " is invalid: " + reason);
    }
}