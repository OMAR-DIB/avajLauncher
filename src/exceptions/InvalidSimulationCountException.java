package exceptions;

// The first line is not a positive integer.
public class InvalidSimulationCountException extends InvalidScenarioException {
    private static final long serialVersionUID = 1L;

    public InvalidSimulationCountException(int p_lineNumber, String p_value) {
        super(p_lineNumber, "number of simulations must be a positive integer, got '" + p_value + "'");
    }
}
