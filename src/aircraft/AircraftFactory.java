package aircraft;

import exceptions.UnknownAircraftTypeException;

// Singleton + Factory: the only place where aircraft are created,
// so it is also the only place that hands out unique ids.
public class AircraftFactory {
    private static final AircraftFactory instance = new AircraftFactory();

    private long nextId = 1;

    private AircraftFactory() {
    }

    public static AircraftFactory getInstance() {
        return instance;
    }

    public Flyable newAircraft(String p_type, String p_name, Coordinates p_coordinates)
            throws UnknownAircraftTypeException {
        Flyable aircraft = switch (p_type) {
            case "Balloon" -> new Balloon(nextId, p_name, p_coordinates);
            case "JetPlane" -> new JetPlane(nextId, p_name, p_coordinates);
            case "Helicopter" -> new Helicopter(nextId, p_name, p_coordinates);
            default -> throw new UnknownAircraftTypeException(p_type);
        };
        nextId++;
        return aircraft;
    }

    // Convenience overload for callers outside this package, which cannot
    // build Coordinates themselves (its constructor is package-private).
    public Flyable newAircraft(String p_type, String p_name, int p_longitude, int p_latitude, int p_height)
            throws UnknownAircraftTypeException {
        return newAircraft(p_type, p_name, new Coordinates(p_longitude, p_latitude, p_height));
    }
}
