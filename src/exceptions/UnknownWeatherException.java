package exceptions;

// An aircraft received a weather it does not know how to handle.
// Unchecked: it can only happen through a programming error, and it is thrown
// from updateConditions(), whose signature (from the UML) declares no exceptions.
public class UnknownWeatherException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public UnknownWeatherException(String p_weather) {
        super("unknown weather '" + p_weather + "'");
    }
}
