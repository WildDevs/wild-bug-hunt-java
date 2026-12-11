package bughunt.orders;

import bughunt.TestSupport;

import java.util.HashMap;
import java.util.Map;

public final class PaymentServiceTest {
    private PaymentServiceTest() {
    }

    public static void main(String[] args) {
        retryDoesNotChargeTwice();
        successfulPaymentIsReturned();
        exhaustedRetryRethrowsTheError();
        TestSupport.finish();
    }

    private static void retryDoesNotChargeTwice() {
        RetryGateway gateway = new RetryGateway();
        PaymentService service = new PaymentService();

        Gateway.Receipt receipt = service.submit(
                new PaymentService.Order("order-1", 4200, "key-1"), gateway, 2);

        TestSupport.equal("receipt-1", receipt.id(), "the receipt is returned");
        TestSupport.equal(1, gateway.charges(), "only one charge reaches the gateway");
    }

    private static void successfulPaymentIsReturned() {
        Gateway gateway = payload -> new Gateway.Receipt("receipt-2");
        Gateway.Receipt receipt = new PaymentService().submit(
                new PaymentService.Order("order-2", 100, "key-2"), gateway, 2);
        TestSupport.equal("receipt-2", receipt.id(), "a normal payment still works");
    }

    private static void exhaustedRetryRethrowsTheError() {
        Gateway gateway = payload -> {
            throw new GatewayTimeout("TIMEOUT");
        };
        TestSupport.throwsException(GatewayTimeout.class,
                () -> new PaymentService().submit(
                        new PaymentService.Order("order-3", 100, "key-3"), gateway, 2),
                "a repeated timeout is surfaced");
    }

    private static final class RetryGateway implements Gateway {
        private final Map<String, Gateway.Receipt> seen = new HashMap<>();
        private int charges;

        @Override
        public Gateway.Receipt charge(Map<String, Object> payload) {
            Object key = payload.get("idempotency_key");
            if (key == null) {
                charges++;
                throw new GatewayTimeout("TIMEOUT");
            }
            if (!seen.containsKey(key.toString())) {
                charges++;
                seen.put(key.toString(), new Gateway.Receipt("receipt-" + charges));
                throw new GatewayTimeout("TIMEOUT");
            }
            return seen.get(key.toString());
        }

        private int charges() {
            return charges;
        }
    }
}
