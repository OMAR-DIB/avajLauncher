package exceptions;

// A longitude, latitude or height is negative, not a number, or too large.
public class InvalidCoordinatesException extends InvalidScenarioException {
    private static final long serialVersionUID = 1L;

    public InvalidCoordinatesException(int p_lineNumber, String p_field, String p_value) {
        super(p_lineNumber, p_field + " must be a positive integer that fits in an int, got '" + p_value + "'");
    }
}
