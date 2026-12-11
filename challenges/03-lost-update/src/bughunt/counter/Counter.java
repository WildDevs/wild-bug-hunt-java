package bughunt.counter;

public final class Counter {
    private final CounterStore store;

    public Counter(CounterStore store) {
        this.store = store;
    }

    public void increment() {
        int current = store.read();
        store.write(current + 1);
    }
}
