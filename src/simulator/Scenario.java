package simulator;

import java.util.List;

import aircraft.Flyable;

// A validated scenario: how many weather changes to run, and the aircraft taking part.
record Scenario(int cycles, List<Flyable> aircraft) {
}
