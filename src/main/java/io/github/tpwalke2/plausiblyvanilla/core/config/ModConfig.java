package io.github.tpwalke2.plausiblyvanilla.core.config;

/**
 * The mod config. Only values data cannot carry belong here (Architecture Charter); each field
 * must justify itself.
 *
 * @param verboseLogging global diagnostics switch, read before any datapack loads
 */
public record ModConfig(boolean verboseLogging) {
    public static final int CURRENT_VERSION = 1;

    public static ModConfig defaults() {
        return new ModConfig(false);
    }
}
