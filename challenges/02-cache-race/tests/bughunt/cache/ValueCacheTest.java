package bughunt.cache;

import bughunt.TestSupport;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

public final class ValueCacheTest {
    private ValueCacheTest() {
    }

    public static void main(String[] args) throws Exception {
        twoConcurrentRequestsShareOneLoad();
        aCompletedValueIsReused();
        TestSupport.finish();
    }

    private static void twoConcurrentRequestsShareOneLoad() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        CompletableFuture<Object> gate = new CompletableFuture<>();
        ValueCache cache = new ValueCache(key -> {
            calls.incrementAndGet();
            return gate.thenApply(ignored -> Map.of("value", 7));
        });

        CompletableFuture<Object> first = cache.get("profile");
        CompletableFuture<Object> second = cache.get("profile");
        gate.complete(null);

        TestSupport.equal(first.get(), second.get(), "both callers receive the same value");
        TestSupport.equal(1, calls.get(), "the loader runs once");
        TestSupport.equal(1, cache.loads(), "the cache counts one load");
    }

    private static void aCompletedValueIsReused() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        ValueCache cache = new ValueCache(key -> {
            calls.incrementAndGet();
            return CompletableFuture.completedFuture(Map.of("value", 1));
        });

        cache.get("profile").get();
        cache.get("profile").get();

        TestSupport.equal(1, calls.get(), "a warm cache does not call the loader again");
    }
}
