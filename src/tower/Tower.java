package tower;

import java.util.ArrayList;
import java.util.List;

import simulator.SimulationLogger;
import aircraft.Flyable;

// Observer pattern: the tower is the subject, aircraft are the observers.
public class Tower {
    private List<Flyable> observers = new ArrayList<>();

    public void register(Flyable p_flyable) {
        if (observers.contains(p_flyable)) {
            return;
        }
        observers.add(p_flyable);
        SimulationLogger.getInstance().log("Tower says: " + p_flyable + " registered to weather tower.");
    }

    public void unregister(Flyable p_flyable) {
        if (observers.remove(p_flyable)) {
            SimulationLogger.getInstance().log("Tower says: " + p_flyable + " unregistered from weather tower.");
        }
    }

    protected void conditionChanged() {
        // Iterate over a copy: aircraft may unregister (land) during the loop.
        for (Flyable flyable : new ArrayList<>(observers)) {
            flyable.updateConditions();
        }
    }
}
