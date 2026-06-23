package clientImport.util;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class Retry {

    private Retry() { }

    public static boolean runWithRetry(String label,
                                       int maxAttempts,
                                       long waitMs,
                                       Callable<Void> action,
                                       Consumer<String> log) {

        if (maxAttempts < 1) throw new IllegalArgumentException("maxAttempts must be >= 1");
        if (waitMs < 0) throw new IllegalArgumentException("waitMs must be >= 0");
        if (action == null) throw new IllegalArgumentException("action is null");

        Consumer<String> logger = (log != null) ? log : (s) -> {};

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                action.call();
                return true;
            } catch (Exception ex) {
                String msg = (ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage());
                logger.accept(label + " failed (attempt " + attempt + "/" + maxAttempts + "): " + msg);

                if (attempt >= maxAttempts) {
                    return false;
                }

                if (waitMs > 0) {
                    logger.accept(label + " retrying in " + (waitMs / 1000) + "s...");
                    try {
                        Thread.sleep(waitMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        logger.accept(label + " interrupted during wait; aborting retries.");
                        return false;
                    }
                }
            }
        }

        return false;
    }
}