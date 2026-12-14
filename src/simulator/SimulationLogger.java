package simulator;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import exceptions.SimulationOutputException;

// Singleton that writes every simulation message to the output file.
public final class SimulationLogger {
    private static final SimulationLogger instance = new SimulationLogger();

    private BufferedWriter writer;
    private String path;

    private SimulationLogger() {
    }

    public static SimulationLogger getInstance() {
        return instance;
    }

    public void open(String p_path) {
        close();
        path = p_path;
        try {
            writer = Files.newBufferedWriter(Path.of(p_path));
        } catch (IOException e) {
            throw new SimulationOutputException(p_path, e);
        }
    }

    public void log(String p_message) {
        if (writer == null) {
            throw new IllegalStateException("simulation log is not open");
        }
        try {
            writer.write(p_message);
            writer.write('\n');
        } catch (IOException e) {
            throw new SimulationOutputException(path, e);
        }
    }

    public void close() {
        if (writer == null) {
            return;
        }
        BufferedWriter toClose = writer;
        writer = null;
        try {
            toClose.close();
        } catch (IOException e) {
            throw new SimulationOutputException(path, e);
        }
    }
}
