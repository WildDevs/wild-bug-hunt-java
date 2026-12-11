package bughunt.pagination;

import bughunt.TestSupport;

import java.util.List;

public final class PaginationTest {
    private PaginationTest() {
    }

    public static void main(String[] args) {
        returnsTheRequestedPage();
        returnsAShortLastPage();
        returnsAnEmptyPageAfterTheEnd();
        TestSupport.finish();
    }

    private static void returnsTheRequestedPage() {
        List<Integer> items = List.of(1, 2, 3, 4, 5, 6, 7);
        TestSupport.equal(List.of(4, 5, 6), Pagination.paginate(items, 2, 3), "page two has three items");
    }

    private static void returnsAShortLastPage() {
        List<Integer> items = List.of(1, 2, 3, 4, 5, 6, 7);
        TestSupport.equal(List.of(7), Pagination.paginate(items, 3, 3), "last page is short but complete");
    }

    private static void returnsAnEmptyPageAfterTheEnd() {
        List<Integer> items = List.of(1, 2, 3);
        TestSupport.equal(List.of(), Pagination.paginate(items, 4, 3), "page after the end is empty");
    }
}
