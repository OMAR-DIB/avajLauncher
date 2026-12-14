package aircraft;

public class Coordinates {
    public static final int MIN_HEIGHT = 0;
    public static final int MAX_HEIGHT = 100;

    private int longitude;
    private int latitude;
    private int height;

    // Package-private (~ in the UML): only classes of the aircraft package can create coordinates.
    Coordinates(int p_longitude, int p_latitude, int p_height) {
        this.longitude = p_longitude;
        this.latitude = p_latitude;
        // Height always stays in the 0-100 range: above 100 it remains at 100.
        this.height = Math.max(MIN_HEIGHT, Math.min(MAX_HEIGHT, p_height));
    }

    public int getLongitude() {
        return longitude;
    }

    public int getLatitude() {
        return latitude;
    }

    public int getHeight() {
        return height;
    }
}
