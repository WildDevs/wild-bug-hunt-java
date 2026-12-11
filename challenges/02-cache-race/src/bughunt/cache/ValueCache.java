package bughunt.cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public final class ValueCache {
    private final Function<String, CompletableFuture<Object>> loader;
    private final Map<String, Object> values = new HashMap<>();
    private final Map<String, CompletableFuture<Object>> pending = new ConcurrentHashMap<>();
    private int loads;

    public ValueCache(Function<String, CompletableFuture<Object>> loader) {
        this.loader = loader;
    }

    public CompletableFuture<Object> get(String key) {
        synchronized (pending) {
            if (values.containsKey(key)) {
                return CompletableFuture.completedFuture(values.get(key));
            }

            CompletableFuture<Object> existing = pending.get(key);
            if (existing != null) {
                return existing;
            }

            loads++;
            CompletableFuture<Object> future = loader.apply(key).thenApply(value -> {
                values.put(key, value);
                return value;
            });
            pending.put(key, future);
            future.whenComplete((value, error) -> pending.remove(key, future));
            return future;
        }
    }

    public int loads() {
        return loads;
    }
}
