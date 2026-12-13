package com.dinilmusick.ultrstarmada.krnljv;

import com.dinilmusick.ultrstarmada.gutjv.GutUtils;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class KernelRegistry {
    public static final String VERSION = "0.1.0";

    private final Map<String, Function<Map<String, Object>, Object>> intents = new ConcurrentHashMap<>();

    public KernelRegistry register(String name, Function<Map<String, Object>, Object> handler) {
        GutUtils.invariant(name != null && !name.isBlank(), "Intent name is required");
        GutUtils.invariant(handler != null, "Intent handler is required");
        intents.put(name, handler);
        return this;
    }

    public Object dispatch(String name, Map<String, Object> payload) {
        Function<Map<String, Object>, Object> handler = intents.get(name);
        if (handler == null) {
            throw new IllegalArgumentException("Unknown intent: " + name);
        }
        return handler.apply(payload != null ? payload : Collections.emptyMap());
    }

    public Set<String> registeredIntents() {
        return Collections.unmodifiableSet(intents.keySet());
    }
}
