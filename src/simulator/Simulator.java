package simulator;

import aircraft.Flyable;
import exceptions.InvalidScenarioException;
import exceptions.SimulationOutputException;
import exceptions.UnknownWeatherException;
import tower.WeatherTower;

public class Simulator {
    private static final String OUTPUT_FILE = "simulation.txt";

    public static void main(String[] args) {
        if (args.length != 1) {
            fail("Usage: java simulator.Simulator <scenario_file>");
        }
        try {
            Scenario scenario = ScenarioParser.parse(args[0]);
            run(scenario);
        } catch (InvalidScenarioException | SimulationOutputException | UnknownWeatherException e) {
            fail("Error: " + e.getMessage());
        }
    }

    private static void run(Scenario p_scenario) {
        SimulationLogger logger = SimulationLogger.getInstance();
        logger.open(OUTPUT_FILE);
        try {
            WeatherTower tower = new WeatherTower();
            for (Flyable aircraft : p_scenario.aircraft()) {
                aircraft.registerTower(tower);
            }
            for (int i = 0; i < p_scenario.cycles(); i++) {
                tower.changeWeather();
            }
        } finally {
            logger.close();
        }
    }

    private static void fail(String p_message) {
        System.out.println(p_message);
        System.exit(1);
    }
}
