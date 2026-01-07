import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clock class responsible for maintaining and displaying the current time and date.
 * Uses two threads:
 *  - TimeUpdater: updates the internal time value in the background.
 *  - TimeDisplay: prints the current time and date to the console.
 */
public class Clock {

    // Shared current time value
    private volatile LocalDateTime currentDateTime;

    // Formatter for output: "HH:mm:ss dd-MM-yyyy"
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy");

    // Control flag to allow graceful shutdown
    private volatile boolean running = true;

    public Clock() {
        this.currentDateTime = LocalDateTime.now();
    }

    /**
     * Starts the clock by launching the updater and display threads.
     */
    public void start() {
        Thread updaterThread = new Thread(new TimeUpdater(), "Time-Updater-Thread");
        Thread displayThread = new Thread(new TimeDisplay(), "Clock-Display-Thread");

        // Set thread priorities: display has higher priority than updater
        updaterThread.setPriority(Thread.NORM_PRIORITY);         // e.g., 5
        displayThread.setPriority(Thread.NORM_PRIORITY + 2);     // e.g., 7

        updaterThread.start();
        displayThread.start();
    }

    /**
     * Stops the clock threads gracefully.
     */
    public void stop() {
        running = false;
    }

    /**
     * Runnable that periodically updates the currentDateTime value.
     */
    private class TimeUpdater implements Runnable {
        @Override
        public void run() {
            while (running) {
                currentDateTime = LocalDateTime.now();
                try {
                    // Update more frequently than we print, for good precision
                    Thread.sleep(200); // 200 ms
                } catch (InterruptedException e) {
                    // Restore interrupted status and exit loop
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * Runnable that periodically prints the current time and date.
     */
    private class TimeDisplay implements Runnable {
        @Override
        public void run() {
            while (running) {
                LocalDateTime snapshot = currentDateTime;
                String formatted = FORMATTER.format(snapshot);
                System.out.println("[" + Thread.currentThread().getName() + "] " + formatted);
                try {
                    // Print once per second
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * Simple driver class with the main method to run the clock.
     */
    public static class SimpleClockApp {
        public static void main(String[] args) {
            Clock clock = new Clock();
            clock.start();

            // Let the clock run for a while; you can terminate manually (Ctrl+C)
            try {
                Thread.sleep(30_000); // run for 30 seconds for demo/screenshot
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Stop the clock threads gracefully
            clock.stop();
            System.out.println("Clock stopped.");
        }
    }
}
