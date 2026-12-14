package exceptions;

// An aircraft line does not have the form TYPE NAME LONGITUDE LATITUDE HEIGHT.
public class InvalidAircraftFormatException extends InvalidScenarioException {
    private static final long serialVersionUID = 1L;

    public InvalidAircraftFormatException(int p_lineNumber, int p_fieldCount, String p_line) {
        super(p_lineNumber, "expected 'TYPE NAME LONGITUDE LATITUDE HEIGHT' but got "
                + p_fieldCount + " field(s): '" + p_line + "'");
    }
}
