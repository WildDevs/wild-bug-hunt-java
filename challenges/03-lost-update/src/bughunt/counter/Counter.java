package bughunt.counter;

public final class Counter {
    private final CounterStore store;

    public Counter(CounterStore store) {
        this.store = store;
    }

    public void increment() {
        while (true) {
            int current = store.read();
            if (store.compareAndSet(current, current + 1)) {
                return;
            }
        }
    }
}
