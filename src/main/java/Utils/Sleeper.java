package Utils;

public class Sleeper {
    /**
     * Pauses the current thread for the given duration in milliseconds.
     *
     * @param millis sleep duration in milliseconds
     */
    public static void sleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
