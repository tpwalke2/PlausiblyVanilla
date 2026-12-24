package com.tpwalke2.plausiblyvanilla.machines.core.safety;

import java.util.function.Supplier;
import org.slf4j.Logger;

/**
 * The one catch-log-continue wrapper. Every adapter hook, event handler and mixin delegate runs
 * through it so a mod bug is logged instead of crashing the server (Architecture Charter).
 * Startup registration is the exception: it fails fast and does not use this.
 */
public final class Guard {
    private Guard() {}

    /** Runs {@code hook}; logs and swallows anything it throws except fatal JVM errors. */
    public static void run(Logger log, String what, Runnable hook) {
        try {
            hook.run();
        } catch (Throwable t) {
            handle(log, what, t);
        }
    }

    /** Like {@link #run}, returning {@code fallback} when the hook throws. */
    public static <T> T call(Logger log, String what, Supplier<T> hook, T fallback) {
        try {
            return hook.get();
        } catch (Throwable t) {
            handle(log, what, t);
            return fallback;
        }
    }

    private static void handle(Logger log, String what, Throwable t) {
        if (t instanceof VirtualMachineError fatal) {
            throw fatal;
        }
        log.error("{} failed; continuing without it: {}", what, t.toString(), t);
    }
}
