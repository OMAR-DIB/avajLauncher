package simulator;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import aircraft.AircraftFactory;
import aircraft.Flyable;
import exceptions.InvalidAircraftFormatException;
import exceptions.InvalidCoordinatesException;
import exceptions.InvalidScenarioException;
import exceptions.InvalidSimulationCountException;
import exceptions.ScenarioFileException;
import exceptions.UnknownAircraftTypeException;

// Reads and validates the scenario file.
// Any invalid input throws a subclass of InvalidScenarioException.
final class ScenarioParser {
    private static final Pattern UNSIGNED_INTEGER = Pattern.compile("\\d+");
    private static final int FIELDS_PER_AIRCRAFT = 5;

    private ScenarioParser() {
    }

    static Scenario parse(String p_filename) throws InvalidScenarioException {
        List<String> lines = readLines(p_filename);
        Integer cycles = null;
        List<Flyable> aircraft = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            int lineNumber = i + 1;
            if (line.isEmpty()) {
                continue;
            }
            if (cycles == null) {
                cycles = parseCycles(line, lineNumber);
            } else {
                aircraft.add(parseAircraft(line, lineNumber));
            }
        }

        if (cycles == null) {
            throw new ScenarioFileException("scenario file is empty");
        }
        if (aircraft.isEmpty()) {
            throw new InvalidScenarioException("scenario file contains no aircraft");
        }
        return new Scenario(cycles, aircraft);
    }

    private static List<String> readLines(String p_filename) throws ScenarioFileException {
        try {
            Path path = Path.of(p_filename);
            if (Files.isDirectory(path)) {
                throw new ScenarioFileException(p_filename + " is a directory, not a scenario file");
            }
            return Files.readAllLines(path);
        } catch (InvalidPathException e) {
            throw new ScenarioFileException("invalid file name '" + p_filename + "'");
        } catch (NoSuchFileException e) {
            throw new ScenarioFileException("file not found: " + p_filename);
        } catch (CharacterCodingException e) {
            throw new ScenarioFileException(p_filename + " is not a valid text file");
        } catch (IOException e) {
            throw new ScenarioFileException("cannot read " + p_filename + ": " + e.getMessage());
        }
    }

    private static int parseCycles(String p_line, int p_lineNumber) throws InvalidSimulationCountException {
        if (!UNSIGNED_INTEGER.matcher(p_line).matches()) {
            throw new InvalidSimulationCountException(p_lineNumber, p_line);
        }
        try {
            int cycles = Integer.parseInt(p_line);
            if (cycles == 0) {
                throw new InvalidSimulationCountException(p_lineNumber, p_line);
            }
            return cycles;
        } catch (NumberFormatException e) {
            throw new InvalidSimulationCountException(p_lineNumber, p_line);
        }
    }

    private static Flyable parseAircraft(String p_line, int p_lineNumber) throws InvalidScenarioException {
        String[] fields = p_line.split("\\s+");
        if (fields.length != FIELDS_PER_AIRCRAFT) {
            throw new InvalidAircraftFormatException(p_lineNumber, fields.length, p_line);
        }
        String type = fields[0];
        String name = fields[1];
        int longitude = parseCoordinate(fields[2], "LONGITUDE", p_lineNumber);
        int latitude = parseCoordinate(fields[3], "LATITUDE", p_lineNumber);
        int height = parseCoordinate(fields[4], "HEIGHT", p_lineNumber);

        try {
            return AircraftFactory.getInstance().newAircraft(type, name, longitude, latitude, height);
        } catch (UnknownAircraftTypeException e) {
            // Same error, now with the line number the user needs.
            throw new UnknownAircraftTypeException(p_lineNumber, type);
        }
    }

    private static int parseCoordinate(String p_value, String p_field, int p_lineNumber)
            throws InvalidCoordinatesException {
        if (!UNSIGNED_INTEGER.matcher(p_value).matches()) {
            throw new InvalidCoordinatesException(p_lineNumber, p_field, p_value);
        }
        try {
            return Integer.parseInt(p_value);
        } catch (NumberFormatException e) {
            throw new InvalidCoordinatesException(p_lineNumber, p_field, p_value);
        }
    }
}
