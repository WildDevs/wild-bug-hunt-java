package bughunt.orders;

import java.util.Map;

public final class PaymentService {
    public record Order(String id, int amount, String idempotencyKey) {
    }

    public Gateway.Receipt submit(Order order, Gateway gateway, int retries) {
        RuntimeException lastError = null;
        int attempts = Math.max(1, retries);

        for (int attempt = 0; attempt < attempts; attempt++) {
            try {
                return gateway.charge(Map.of(
                        "amount", order.amount(),
                        "idempotency_key", order.idempotencyKey()));
            } catch (GatewayTimeout error) {
                lastError = error;
            }
        }

        if (lastError != null) {
            throw lastError;
        }
        throw new IllegalStateException("order failed without an error");
    }
}
