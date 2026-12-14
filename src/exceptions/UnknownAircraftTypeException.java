package exceptions;

// The factory was asked for an aircraft type it does not know.
public class UnknownAircraftTypeException extends InvalidScenarioException {
    private static final long serialVersionUID = 1L;

    private static final String EXPECTED = " (expected Balloon, JetPlane or Helicopter)";

    public UnknownAircraftTypeException(String p_type) {
        super("unknown aircraft type '" + p_type + "'" + EXPECTED);
    }

    public UnknownAircraftTypeException(int p_lineNumber, String p_type) {
        super(p_lineNumber, "unknown aircraft type '" + p_type + "'" + EXPECTED);
    }
}
