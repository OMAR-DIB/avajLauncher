package exceptions;

// The scenario file cannot be used at all: missing, unreadable, a directory, or empty.
public class ScenarioFileException extends InvalidScenarioException {
    private static final long serialVersionUID = 1L;

    public ScenarioFileException(String p_message) {
        super(p_message);
    }
}
