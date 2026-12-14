package aircraft;

import exceptions.UnknownWeatherException;

public class JetPlane extends Aircraft {

    public JetPlane(long p_id, String p_name, Coordinates p_coordinate) {
        super(p_id, p_name, p_coordinate);
    }

    @Override
    public void updateConditions() {
        String weather = weatherTower.getWeather(coordinates);
        switch (weather) {
            case "SUN" -> {
                move(0, 10, 2);
                say("Sunglasses on, afterburners on!");
            }
            case "RAIN" -> {
                move(0, 5, 0);
                say("It's raining. Better watch out for lightings.");
            }
            case "FOG" -> {
                move(0, 1, 0);
                say("Fog everywhere. Flying on instruments and prayers.");
            }
            case "SNOW" -> {
                move(0, 0, -7);
                say("OMG! Winter is coming!");
            }
            default -> throw new UnknownWeatherException(weather);
        }
        landIfOnGround();
    }
}
