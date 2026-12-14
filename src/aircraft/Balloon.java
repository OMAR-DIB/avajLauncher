package aircraft;

import exceptions.UnknownWeatherException;

public class Balloon extends Aircraft {

    public Balloon(long p_id, String p_name, Coordinates p_coordinate) {
        super(p_id, p_name, p_coordinate);
    }

    @Override
    public void updateConditions() {
        String weather = weatherTower.getWeather(coordinates);
        switch (weather) {
            case "SUN" -> {
                move(2, 0, 4);
                say("Let's enjoy the good weather and take some pics.");
            }
            case "RAIN" -> {
                move(0, 0, -5);
                say("Damn you rain! You messed up my balloon.");
            }
            case "FOG" -> {
                move(0, 0, -3);
                say("Who turned off the lights? I can't even see my own basket!");
            }
            case "SNOW" -> {
                move(0, 0, -15);
                say("It's snowing. We're gonna crash.");
            }
            default -> throw new UnknownWeatherException(weather);
        }
        landIfOnGround();
    }
}
