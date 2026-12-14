# Avaj Launcher: defense guide

> This folder is **not** part of the submission. Keep it beside the repo and bring it to the defense.

## 1. Run it

Put the scenario file in the **project root** (next to `src/`), then from the root:

```sh
find * -name "*.java" > sources.txt     # the subject's commands
javac @sources.txt

java -cp src simulator.Simulator scenario.txt
cat -e simulation.txt
```

- `-cp src` tells `java` that the compiled classes are inside `src/`.
- `simulation.txt` is created in the folder you run `java` from (the root).
- The scenario can also live somewhere else: `java -cp src simulator.Simulator path/to/file.txt`.

Run every example at once (compiles, runs all, cleans up):

```sh
sh scenarios/run_tests.sh
```

Clean up before committing:

```sh
find . -name "*.class" -delete
rm -f sources.txt simulation.txt
```

## 2. The examples

| `valid/` | What it shows |
|---|---|
| `subject.txt` | the scenario given with the subject |
| `simple.txt` | one aircraft of each type |
| `quick_landing.txt` | low aircraft: landing + unregister messages |
| `height_above_100.txt` | heights 768 / 150 clamped to 100 |
| `start_on_ground.txt` | height 0 at start |
| `blank_lines_and_spaces.txt` | blank lines, tabs, extra spaces are tolerated |
| `huge_coordinates.txt` | near `Integer.MAX_VALUE`: no overflow to negative |
| `same_names_unique_ids.txt` | same name 3 times, ids are still 1, 2, 3 |
| `many_aircraft.txt` | 30 aircraft, 50 cycles |

| `invalid/` | Exception thrown |
|---|---|
| `empty_file`, `only_blank_lines` | `ScenarioFileException` |
| `count_zero`, `count_negative`, `count_text`, `count_decimal`, `count_overflow`, `count_two_numbers`, `count_missing` | `InvalidSimulationCountException` |
| `no_aircraft` | `InvalidScenarioException` |
| `missing_field`, `extra_field`, `error_on_middle_line` | `InvalidAircraftFormatException` |
| `unknown_type`, `lowercase_type` | `UnknownAircraftTypeException` |
| `negative_*`, `text_coordinate`, `decimal_coordinate`, `overflow_coordinate` | `InvalidCoordinatesException` |
| missing file / directory as argument | `ScenarioFileException` |

For every invalid input the program prints `Error: ...` to **standard output**, exits with code 1
and does **not** create `simulation.txt`.

## 3. The story

Frankfurt Airport has bottlenecks on its runways because the weather keeps changing.
They want a **simulator**: a scenario file lists some aircraft, the weather changes N times,
and each aircraft reacts (moves, climbs, descends). At height 0 it **lands**. Everything is
written to `simulation.txt`.

The "chief architect" gave a **UML class diagram** and three **design patterns**:
**Observer**, **Singleton**, **Factory**. The exercise is turning the UML into Java exactly,
without changing the class hierarchy or the access modifiers.

## 4. The code

```
src/
├── simulator/   Simulator (main), ScenarioParser, Scenario, SimulationLogger
├── aircraft/    Flyable, Aircraft, Balloon, JetPlane, Helicopter, AircraftFactory, Coordinates
├── tower/       Tower, WeatherTower
├── weather/     WeatherProvider
└── exceptions/  custom exceptions (bonus)
```

### What happens when you run it

1. `Simulator.main` checks there is exactly one argument.
2. `ScenarioParser` reads and validates every line. Each aircraft line goes to
   `AircraftFactory.newAircraft(...)`, which builds a `Balloon`, `JetPlane` or `Helicopter`
   with the next unique id. **On any error an exception is thrown, `main` prints it and
   stops**, before `simulation.txt` is even created.
3. `simulation.txt` is opened. Each aircraft calls `registerTower(tower)`: it remembers the
   tower and adds itself to the tower's list → `Tower says: Balloon#B1(1) registered to weather tower.`
4. N times: `tower.changeWeather()` advances the weather, then `conditionChanged()` calls
   `updateConditions()` on every registered aircraft.
5. `updateConditions()`: ask the tower for the weather at my coordinates → move → log my
   message → if height is 0: `... landing.` + `unregister` (no more updates for me).

### Design patterns

| Pattern | Where | Why |
|---|---|---|
| **Observer** | `Tower` (subject) and `Flyable` (observers) | The tower notifies everyone in its list without knowing their type. Aircraft join with `register` and leave with `unregister`. |
| **Singleton** | `WeatherProvider`, `AircraftFactory`, `SimulationLogger` | Private constructor + `getInstance()`. There is one weather source, and one factory, which keeps ids unique. |
| **Factory** | `AircraftFactory.newAircraft(type, name, coords)` | The caller passes a string. The factory picks the class. A new aircraft type only touches the factory. |

### Weather

`WeatherProvider.getCurrentWeather(coords)` hashes longitude, latitude, height **and the
cycle number** and picks `RAIN / FOG / SUN / SNOW` with `hash % 4`. Every 3D point has its own
weather, and it changes from cycle to cycle. With coordinates alone, a JetPlane in SUN
(+10 lat, +2 h → +12, which is 0 mod 4) would get SUN forever.

### Movement (from the subject)

| | SUN | RAIN | FOG | SNOW |
|---|---|---|---|---|
| **JetPlane** | lat +10, h +2 | lat +5 | lat +1 | h −7 |
| **Helicopter** | lon +10, h +2 | lon +5 | lon +1 | h −12 |
| **Balloon** | lon +2, h +4 | h −5 | h −3 | h −15 |

Height stays between 0 and 100. At 0 the aircraft lands.

### UML questions you may get

- **`Coordinates` constructor is package-private (`~`)**, so only the `aircraft` package can
  create coordinates. The parser uses the extra overload
  `AircraftFactory.newAircraft(type, name, lon, lat, height)`.
- **`Tower.conditionChanged()` is `protected` (`#`)**: only `WeatherTower.changeWeather()` triggers it.
- **`Flyable` is an abstract class**, not an interface: the UML gives it a protected field and a concrete method.
- **`Aircraft` is `abstract`**: it doesn't implement `updateConditions()`, and Java won't
  allow a concrete class with an unimplemented abstract method. Its constructor is `protected` anyway.
- **The tower loops over a copy of its list**: a landing aircraft removes itself during
  the loop, and removing from the list being iterated would throw `ConcurrentModificationException`.

## 5. Bonus: custom exceptions (`src/exceptions/`)

```
Exception
└── InvalidScenarioException            (checked) base for every bad-input problem, adds "line N: "
    ├── ScenarioFileException            missing / unreadable / directory / empty file
    ├── InvalidSimulationCountException  line 1 is not a positive integer
    ├── InvalidAircraftFormatException   wrong number of fields on an aircraft line
    ├── InvalidCoordinatesException      negative, non-numeric or too-large number
    └── UnknownAircraftTypeException     thrown by AircraftFactory

RuntimeException
├── SimulationOutputException            simulation.txt cannot be created / written
└── UnknownWeatherException              aircraft received a weather it can't handle
```

- **Why checked for input errors?** Bad input is expected. The compiler forces the code to
  handle it (`throws InvalidScenarioException` all the way up to `main`).
- **Why unchecked for the other two?** They can happen inside `updateConditions()`, whose
  UML signature declares no exceptions, and they don't come from bad input.
- **One `catch` in `main`** handles everything: it prints `Error: <message>` to stdout and exits with 1.
- The factory throws `UnknownAircraftTypeException(type)`. The parser catches it and
  rethrows it with the line number, so the user knows exactly where the error is.
