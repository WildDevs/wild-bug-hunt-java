package bughunt.days;

import bughunt.TestSupport;

import java.time.Instant;
import java.util.List;

public final class DaysTest {
    private DaysTest() {
    }

    public static void main(String[] args) {
        localMidnightBelongsToTheNextLocalDay();
        localTimeIsNotUtcTime();
        groupsUseTheRequestedZone();
        TestSupport.finish();
    }

    private static void localMidnightBelongsToTheNextLocalDay() {
        Instant instant = Instant.parse("2026-01-01T23:30:00Z");
        TestSupport.equal("2026-01-02", Days.dayKey(instant, "Europe/Berlin"),
                "23:30 UTC is already the next day in Berlin");
    }

    private static void localTimeIsNotUtcTime() {
        Instant instant = Instant.parse("2026-01-01T10:00:00Z");
        TestSupport.equal("2026-01-01", Days.dayKey(instant, "Europe/Berlin"),
                "a normal local time stays on the same day");
    }

    private static void groupsUseTheRequestedZone() {
        List<Instant> instants = List.of(
                Instant.parse("2026-01-01T10:00:00Z"),
                Instant.parse("2026-01-01T23:30:00Z"),
                Instant.parse("2026-01-02T00:30:00Z"));

        var grouped = Days.groupByDay(instants, "Europe/Berlin");

        TestSupport.equal(2, grouped.size(), "two local days are produced");
        TestSupport.equal(1, grouped.get("2026-01-01").size(), "the first local day has one instant");
        TestSupport.equal(2, grouped.get("2026-01-02").size(), "both late instants share the next local day");
    }
}
