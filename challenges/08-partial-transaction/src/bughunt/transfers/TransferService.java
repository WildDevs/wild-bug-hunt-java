package bughunt.transfers;

public final class TransferService {
    public record Transfer(String source, String target, int amount) {
    }

    public Transfer transfer(AccountStore store, String sourceId, String targetId, int amount) {
        int source = store.balance(sourceId);
        int target = store.balance(targetId);

        try {
            store.setBalance(sourceId, source - amount);

            if (amount > 1000) {
                throw new IllegalArgumentException("transfer limit exceeded");
            }

            store.setBalance(targetId, target + amount);
            return new Transfer(sourceId, targetId, amount);
        } catch (RuntimeException error) {
            store.setBalance(sourceId, source);
            store.setBalance(targetId, target);
            throw error;
        }
    }
}
