package aircraft;

import simulator.SimulationLogger;

// Abstract because it does not implement Flyable.updateConditions(): only the
// concrete aircraft types know how they react to the weather.
public abstract class Aircraft extends Flyable {
    protected long id;
    protected String name;
    protected Coordinates coordinates;

    protected Aircraft(long p_id, String p_name, Coordinates p_coordinate) {
        this.id = p_id;
        this.name = p_name;
        this.coordinates = p_coordinate;
    }

    // Moves the aircraft. Height is clamped to 0-100 by Coordinates;
    // longitude and latitude never overflow past Integer.MAX_VALUE.
    protected void move(int p_longitudeDelta, int p_latitudeDelta, int p_heightDelta) {
        coordinates = new Coordinates(
                saturatedAdd(coordinates.getLongitude(), p_longitudeDelta),
                saturatedAdd(coordinates.getLatitude(), p_latitudeDelta),
                coordinates.getHeight() + p_heightDelta);
    }

    protected void say(String p_message) {
        SimulationLogger.getInstance().log(this + ": " + p_message);
    }

    // When the aircraft reaches height 0 it lands and leaves the tower.
    protected void landIfOnGround() {
        if (coordinates.getHeight() <= Coordinates.MIN_HEIGHT) {
            SimulationLogger.getInstance().log(this + " landing.");
            weatherTower.unregister(this);
        }
    }

    private static int saturatedAdd(int p_value, int p_delta) {
        return (int) Math.min(Integer.MAX_VALUE, (long) p_value + p_delta);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "#" + name + "(" + id + ")";
    }
}
