import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Observable;
import java.util.Observer;

// Lab2: Logging component (Modification A)
public class OutputLogger implements Observer {

    private PrintWriter writer;

    public OutputLogger(String logFileName) {
        // Subscribe to SHOW event so we can log everything that goes to screen.
        EventBus.subscribeTo(EventBus.EV_SHOW, this);

        try {
            // Append mode = true
            this.writer = new PrintWriter(new FileWriter(logFileName, true));
        } catch (IOException e) {
            // If logger fails, we don't want to crash the whole system.
            this.writer = null;
            System.err.println("Logger failed to open file: " + logFileName);
        }
    }

    @Override
    public void update(Observable event, Object param) {
        if (writer == null) return;

        String msg = (String) param;
        writer.println(LocalDateTime.now() + " | " + msg); // Simple timestamped log
        writer.flush(); // Make sure it's written immediately
    }
}
