package bughunt;

import java.util.Objects;

/**
 * Minimal test harness. The track deliberately has no external dependencies, so
 * each test class uses this instead of JUnit.
 */
public final class TestSupport {
    private static int passed;
    private static int failed;

    private TestSupport() {
    }

    public static void equal(Object expected, Object actual, String label) {
        if (Objects.equals(expected, actual)) {
            passed++;
            System.out.println("ok   " + label);
        } else {
            failed++;
            System.out.println("FAIL " + label + ": expected " + expected + " but was " + actual);
        }
    }

    public static void check(boolean condition, String label) {
        if (condition) {
            passed++;
            System.out.println("ok   " + label);
        } else {
            failed++;
            System.out.println("FAIL " + label);
        }
    }

    public static void throwsException(Class<? extends Throwable> type, Runnable action, String label) {
        try {
            action.run();
            failed++;
            System.out.println("FAIL " + label + ": expected " + type.getSimpleName());
        } catch (Throwable error) {
            if (type.isInstance(error)) {
                passed++;
                System.out.println("ok   " + label);
            } else {
                failed++;
                System.out.println("FAIL " + label + ": expected " + type.getSimpleName()
                        + " but got " + error.getClass().getSimpleName());
            }
        }
    }

    public static void finish() {
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
