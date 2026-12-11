package bughunt.counter;

import bughunt.TestSupport;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;

public final class CounterTest {
    private CounterTest() {
    }

    public static void main(String[] args) throws Exception {
        twoConcurrentIncrementsBothCount();
        sequentialIncrementsStillWork();
        TestSupport.finish();
    }

    private static void twoConcurrentIncrementsBothCount() throws Exception {
        BarrierStore store = new BarrierStore();
        Counter counter = new Counter(store);
        Runnable increment = counter::increment;

        Thread first = new Thread(increment);
        Thread second = new Thread(increment);
        first.start();
        second.start();
        first.join();
        second.join();

        TestSupport.equal(2, store.read(), "both increments are kept");
    }

    private static void sequentialIncrementsStillWork() {
        MemoryStore store = new MemoryStore(1);
        Counter counter = new Counter(store);
        counter.increment();
        counter.increment();
        TestSupport.equal(3, store.read(), "sequential increments still count");
    }

    private static final class MemoryStore implements CounterStore {
        private int value;

        private MemoryStore(int value) {
            this.value = value;
        }

        @Override
        public int read() {
            return value;
        }

        @Override
        public void write(int next) {
            value = next;
        }

        @Override
        public synchronized boolean compareAndSet(int expected, int next) {
            if (value != expected) {
                return false;
            }
            value = next;
            return true;
        }
    }

    /**
     * Makes the first two reads happen before either write. Later reads do not
     * wait, so a retry after a failed compare-and-set can finish.
     */
    private static final class BarrierStore implements CounterStore {
        private final CyclicBarrier barrier = new CyclicBarrier(2);
        private final AtomicInteger reads = new AtomicInteger();
        private int value;

        private BarrierStore() {
            this(0);
        }

        private BarrierStore(int value) {
            this.value = value;
        }

        @Override
        public int read() {
            int current = value;
            if (reads.incrementAndGet() <= 2) {
                try {
                    barrier.await();
                } catch (Exception error) {
                    throw new RuntimeException(error);
                }
            }
            return current;
        }

        @Override
        public void write(int next) {
            value = next;
        }

        @Override
        public synchronized boolean compareAndSet(int expected, int next) {
            if (value != expected) {
                return false;
            }
            value = next;
            return true;
        }
    }
}
