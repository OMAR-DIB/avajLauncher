package exceptions;

// simulation.txt cannot be created or written.
// Unchecked because it is raised while aircraft log messages from updateConditions().
public class SimulationOutputException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public SimulationOutputException(String p_file, Throwable p_cause) {
        super("cannot write " + p_file + ": " + p_cause.getMessage(), p_cause);
    }
}
