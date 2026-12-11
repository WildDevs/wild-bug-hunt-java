package bughunt.counter;

/**
 * A small persistent store with optimistic concurrency.
 */
public interface CounterStore {
    int read();

    void write(int value);

    boolean compareAndSet(int expected, int next);
}
