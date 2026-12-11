package bughunt.days;

import java.time.Instant;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Days {
    private Days() {
    }

    public static String dayKey(Instant instant, String timeZone) {
        return instant.atZone(ZoneId.of(timeZone)).toLocalDate().toString();
    }

    public static Map<String, List<Instant>> groupByDay(List<Instant> instants, String timeZone) {
        Map<String, List<Instant>> grouped = new LinkedHashMap<>();
        for (Instant instant : instants) {
            grouped.computeIfAbsent(dayKey(instant, timeZone), key -> new java.util.ArrayList<>()).add(instant);
        }
        return grouped;
    }
}
