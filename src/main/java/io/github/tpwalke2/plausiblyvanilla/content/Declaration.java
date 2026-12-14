package io.github.tpwalke2.plausiblyvanilla.content;

import io.github.tpwalke2.plausiblyvanilla.core.IdPath;
import java.util.function.Function;
import net.minecraft.resources.Identifier;

/**
 * Loader-neutral statement that a thing exists: its id path and how to build it. Content declares;
 * the adapter registers. The factory receives the full id so builders can set their registry key.
 */
public record Declaration<T>(String path, Function<Identifier, T> factory) {
    public Declaration {
        IdPath.require(path);
        if (factory == null) {
            throw new IllegalArgumentException("Declaration '" + path + "' has no factory");
        }
    }
}
