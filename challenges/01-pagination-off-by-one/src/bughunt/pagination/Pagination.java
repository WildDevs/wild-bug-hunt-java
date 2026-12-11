package bughunt.pagination;

import java.util.List;

public final class Pagination {
    private Pagination() {
    }

    public static <T> List<T> paginate(List<T> items, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, pageSize);
        int start = (safePage - 1) * safeSize;
        int end = Math.min(start + safeSize - 1, items.size());

        if (start >= items.size()) {
            return List.of();
        }

        return items.subList(start, end);
    }
}
