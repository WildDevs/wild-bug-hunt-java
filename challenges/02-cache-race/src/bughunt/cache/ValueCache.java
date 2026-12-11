package bughunt.cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public final class ValueCache {
    private final Function<String, CompletableFuture<Object>> loader;
    private final Map<String, Object> values = new HashMap<>();
    private int loads;

    public ValueCache(Function<String, CompletableFuture<Object>> loader) {
        this.loader = loader;
    }

    public CompletableFuture<Object> get(String key) {
        if (values.containsKey(key)) {
            return CompletableFuture.completedFuture(values.get(key));
        }

        loads++;
        return loader.apply(key).thenApply(value -> {
            values.put(key, value);
            return value;
        });
    }

    public int loads() {
        return loads;
    }
}
