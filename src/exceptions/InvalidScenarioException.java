package exceptions;

// Base class of every problem found in the scenario file.
// Checked: the caller must decide what to do with invalid input.
public class InvalidScenarioException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidScenarioException(String p_message) {
        super(p_message);
    }

    public InvalidScenarioException(int p_lineNumber, String p_message) {
        super("line " + p_lineNumber + ": " + p_message);
    }
}
