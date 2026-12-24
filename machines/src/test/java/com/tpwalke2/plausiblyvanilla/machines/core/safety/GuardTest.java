package com.tpwalke2.plausiblyvanilla.machines.core.safety;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.slf4j.helpers.NOPLogger;

class GuardTest {
    @Test
    void runContinuesPastAThrowingHook() {
        AtomicBoolean after = new AtomicBoolean();
        Guard.run(NOPLogger.NOP_LOGGER, "bad hook", () -> {
            throw new IllegalStateException("boom");
        });
        Guard.run(NOPLogger.NOP_LOGGER, "good hook", () -> after.set(true));
        assertTrue(after.get());
    }

    @Test
    void runExecutesTheHookWhenItSucceeds() {
        AtomicBoolean ran = new AtomicBoolean();
        Guard.run(NOPLogger.NOP_LOGGER, "hook", () -> ran.set(true));
        assertTrue(ran.get());
    }

    @Test
    void callReturnsFallbackWhenHookThrows() {
        int result = Guard.call(NOPLogger.NOP_LOGGER, "bad", () -> {
            throw new RuntimeException("boom");
        }, 7);
        assertEquals(7, result);
    }

    @Test
    void callReturnsValueWhenHookSucceeds() {
        assertEquals(3, Guard.call(NOPLogger.NOP_LOGGER, "ok", () -> 3, 7));
    }

    @Test
    void logsTheHookNameAndException() {
        var messages = new java.util.ArrayList<String>();
        var logger = new org.slf4j.helpers.AbstractLogger() {
            @Override protected String getFullyQualifiedCallerName() { return null; }
            @Override protected void handleNormalizedLoggingCall(org.slf4j.event.Level level, org.slf4j.Marker marker, String msg, Object[] args, Throwable t) {
                messages.add(level + " " + org.slf4j.helpers.MessageFormatter.arrayFormat(msg, args).getMessage() + " " + t);
            }
            @Override public boolean isTraceEnabled() { return true; }
            @Override public boolean isTraceEnabled(org.slf4j.Marker m) { return true; }
            @Override public boolean isDebugEnabled() { return true; }
            @Override public boolean isDebugEnabled(org.slf4j.Marker m) { return true; }
            @Override public boolean isInfoEnabled() { return true; }
            @Override public boolean isInfoEnabled(org.slf4j.Marker m) { return true; }
            @Override public boolean isWarnEnabled() { return true; }
            @Override public boolean isWarnEnabled(org.slf4j.Marker m) { return true; }
            @Override public boolean isErrorEnabled() { return true; }
            @Override public boolean isErrorEnabled(org.slf4j.Marker m) { return true; }
            @Override public String getName() { return "t"; }
        };
        Guard.run(logger, "my hook", () -> { throw new IllegalStateException("boom"); });
        assertEquals(1, messages.size());
        assertTrue(messages.get(0).startsWith("ERROR"));
        assertTrue(messages.get(0).contains("my hook"));
        assertTrue(messages.get(0).contains("boom"));
    }

    @Test
    void doesNotSwallowVmErrors() {
        assertThrows(OutOfMemoryError.class, () -> Guard.run(NOPLogger.NOP_LOGGER, "oom", () -> {
            throw new OutOfMemoryError();
        }));
    }
}
