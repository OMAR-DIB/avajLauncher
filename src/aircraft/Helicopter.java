package aircraft;

import exceptions.UnknownWeatherException;

public class Helicopter extends Aircraft {

    public Helicopter(long p_id, String p_name, Coordinates p_coordinate) {
        super(p_id, p_name, p_coordinate);
    }

    @Override
    public void updateConditions() {
        String weather = weatherTower.getWeather(coordinates);
        switch (weather) {
            case "SUN" -> {
                move(10, 0, 2);
                say("This is hot.");
            }
            case "RAIN" -> {
                move(5, 0, 0);
                say("Free car wash for my rotor blades!");
            }
            case "FOG" -> {
                move(1, 0, 0);
                say("Can't see a thing. Hope that's a cloud and not a mountain.");
            }
            case "SNOW" -> {
                move(0, 0, -12);
                say("My rotor is going to freeze!");
            }
            default -> throw new UnknownWeatherException(weather);
        }
        landIfOnGround();
    }
}
