package bughunt.orders;

import java.util.Map;

public interface Gateway {
    Receipt charge(Map<String, Object> payload);

    record Receipt(String id) {
    }
}
