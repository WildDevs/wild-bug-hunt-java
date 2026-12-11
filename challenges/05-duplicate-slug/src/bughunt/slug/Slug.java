package bughunt.slug;

import java.util.Locale;

public final class Slug {
    private Slug() {
    }

    public static String slugify(String value) {
        return value.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-zA-Z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
