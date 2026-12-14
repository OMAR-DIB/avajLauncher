package tower;

import aircraft.Coordinates;
import weather.WeatherProvider;

public class WeatherTower extends Tower {

    public String getWeather(Coordinates p_coordinates) {
        return WeatherProvider.getInstance().getCurrentWeather(p_coordinates);
    }

    public void changeWeather() {
        WeatherProvider.getInstance().changeWeather();
        conditionChanged();
    }
}
