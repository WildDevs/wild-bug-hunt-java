package bughunt.documents;

import java.util.Map;

public final class DocumentService {
    public record User(String id, String role) {
    }

    public DocumentStore.Document update(User user, String documentId, String content, DocumentStore store) {
        DocumentStore.Document document = store.get(documentId);
        DocumentStore.Document updated = new DocumentStore.Document(
                document.id(), document.ownerId(), content);
        store.save(updated);

        if (!"admin".equals(user.role()) && !user.id().equals(document.ownerId())) {
            throw new SecurityException("forbidden");
        }

        return updated;
    }
}
