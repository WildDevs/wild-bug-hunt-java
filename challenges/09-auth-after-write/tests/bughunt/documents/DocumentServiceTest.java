package bughunt.documents;

import bughunt.TestSupport;

import java.util.List;

public final class DocumentServiceTest {
    private DocumentServiceTest() {
    }

    public static void main(String[] args) {
        ownerCanUpdateDocument();
        adminCanUpdateDocument();
        forbiddenUpdateDoesNotChangeDocument();
        TestSupport.finish();
    }

    private static DocumentStore store() {
        return new DocumentStore(List.of(
                new DocumentStore.Document("doc-1", "alice", "original")));
    }

    private static void ownerCanUpdateDocument() {
        DocumentStore store = store();
        DocumentStore.Document updated = new DocumentService().update(
                new DocumentService.User("alice", "member"), "doc-1", "updated", store);

        TestSupport.equal("updated", updated.content(), "the owner sees the update");
        TestSupport.equal("updated", store.get("doc-1").content(), "the store contains the update");
    }

    private static void adminCanUpdateDocument() {
        DocumentStore store = store();
        new DocumentService().update(
                new DocumentService.User("root", "admin"), "doc-1", "moderated", store);

        TestSupport.equal("moderated", store.get("doc-1").content(), "an admin can update the document");
    }

    private static void forbiddenUpdateDoesNotChangeDocument() {
        DocumentStore store = store();

        TestSupport.throwsException(SecurityException.class,
                () -> new DocumentService().update(
                        new DocumentService.User("bob", "member"), "doc-1", "stolen", store),
                "a non-owner is rejected");

        TestSupport.equal("original", store.get("doc-1").content(), "the forbidden edit did not land");
    }
}
