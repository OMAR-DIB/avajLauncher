package weather;

import aircraft.Coordinates;

// Singleton: one weather source for the whole simulation.
public class WeatherProvider {
    private static final WeatherProvider instance = new WeatherProvider();

    private String[] weather = { "RAIN", "FOG", "SUN", "SNOW" };
    // Advances on every weather change, so a point does not keep the same weather forever.
    private int cycle = 0;

    private WeatherProvider() {
    }

    public static WeatherProvider getInstance() {
        return instance;
    }

    // Every 3D point has its own weather: the result depends on longitude,
    // latitude and height (plus the current cycle).
    public String getCurrentWeather(Coordinates p_coordinates) {
        long hash = 31L * p_coordinates.getLongitude()
                + 17L * p_coordinates.getLatitude()
                + 7L * p_coordinates.getHeight()
                + 13L * cycle;
        hash ^= hash >>> 16;
        hash *= 0x45d9f3bL;
        hash ^= hash >>> 16;
        return weather[Math.floorMod(hash, weather.length)];
    }

    public void changeWeather() {
        cycle++;
    }
}
