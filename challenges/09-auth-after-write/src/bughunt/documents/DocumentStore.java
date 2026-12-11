package bughunt.documents;

import java.util.HashMap;
import java.util.Map;

public final class DocumentStore {
    public record Document(String id, String ownerId, String content) {
    }

    private final Map<String, Document> documents = new HashMap<>();

    public DocumentStore(Iterable<Document> initial) {
        for (Document document : initial) {
            documents.put(document.id(), document);
        }
    }

    public Document get(String documentId) {
        Document document = documents.get(documentId);
        if (document == null) {
            throw new IllegalArgumentException("unknown document: " + documentId);
        }
        return document;
    }

    public void save(Document document) {
        documents.put(document.id(), document);
    }
}
