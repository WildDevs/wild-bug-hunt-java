package bughunt.transfers;

import bughunt.TestSupport;

import java.util.Map;

public final class TransferServiceTest {
    private TransferServiceTest() {
    }

    public static void main(String[] args) {
        validTransferUpdatesBothAccounts();
        rejectedTransferDoesNotKeepDebit();
        unrelatedAccountIsUntouched();
        TestSupport.finish();
    }

    private static void validTransferUpdatesBothAccounts() {
        AccountStore store = new AccountStore(Map.of("alice", 100, "bob", 20));

        new TransferService().transfer(store, "alice", "bob", 30);

        TestSupport.equal(70, store.balance("alice"), "the source is debited");
        TestSupport.equal(50, store.balance("bob"), "the target is credited");
    }

    private static void rejectedTransferDoesNotKeepDebit() {
        AccountStore store = new AccountStore(Map.of("alice", 100, "bob", 20));

        TestSupport.throwsException(IllegalArgumentException.class,
                () -> new TransferService().transfer(store, "alice", "bob", 1500),
                "the limit rejects the transfer");

        TestSupport.equal(100, store.balance("alice"), "the rejected debit is rolled back");
        TestSupport.equal(20, store.balance("bob"), "the target is unchanged");
    }

    private static void unrelatedAccountIsUntouched() {
        AccountStore store = new AccountStore(Map.of("alice", 100, "bob", 20, "carol", 5));

        TestSupport.throwsException(IllegalArgumentException.class,
                () -> new TransferService().transfer(store, "alice", "bob", 5000),
                "the limit rejects the transfer");

        TestSupport.equal(5, store.balance("carol"), "an unrelated account is untouched");
    }
}
