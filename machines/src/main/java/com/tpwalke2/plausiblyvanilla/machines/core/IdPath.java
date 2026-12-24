package com.tpwalke2.plausiblyvanilla.machines.core;

import java.util.regex.Pattern;

/** Validation of registry id paths, so a malformed declaration fails at startup instead of mid-game. */
public final class IdPath {
    private static final Pattern VALID = Pattern.compile("[a-z0-9_.-]+(/[a-z0-9_.-]+)*");

    private IdPath() {}

    /** Returns {@code path} when it is a valid lowercase id path; throws otherwise. */
    public static String require(String path) {
        if (path == null || !VALID.matcher(path).matches()) {
            throw new IllegalArgumentException("Invalid id path: '" + path + "'");
        }
        return path;
    }
}
