package com.tpwalke2.plausiblyvanilla.machines.core.tuning;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;

/**
 * Parses one tuning JSON file into a {@link TuningSet}. A tuning file is an object of numbers,
 * optionally nested; keys become {@code <name>.<path>}. Bad content is logged and skipped so a
 * typo in a datapack never breaks {@code /reload}.
 */
public final class TuningCodec {
    private TuningCodec() {}

    public static TuningSet parse(String name, String json, Logger log) {
        JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) {
                log.warn("Tuning file '{}' is not a JSON object; ignoring it", name);
                return TuningSet.EMPTY;
            }
            root = parsed.getAsJsonObject();
        } catch (RuntimeException e) {
            log.warn("Tuning file '{}' is not valid JSON; ignoring it: {}", name, e.getMessage());
            return TuningSet.EMPTY;
        }
        Map<String, Double> out = new HashMap<>();
        flatten(name, root, name, out, log);
        return TuningSet.of(out);
    }

    private static void flatten(String file, JsonObject object, String prefix, Map<String, Double> out, Logger log) {
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            String key = prefix + "." + entry.getKey();
            JsonElement value = entry.getValue();
            if (value.isJsonObject()) {
                flatten(file, value.getAsJsonObject(), key, out, log);
            } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
                out.put(key, value.getAsDouble());
            } else {
                log.warn("Tuning '{}' in '{}' is not a number; ignoring it", key, file);
            }
        }
    }
}
