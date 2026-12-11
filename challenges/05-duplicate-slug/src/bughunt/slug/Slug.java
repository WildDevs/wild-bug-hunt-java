package bughunt.slug;

public final class Slug {
    private Slug() {
    }

    public static String slugify(String value) {
        return value.trim()
                .replaceAll("[^a-zA-Z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
