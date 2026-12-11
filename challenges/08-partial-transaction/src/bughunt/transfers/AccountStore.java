package bughunt.transfers;

import java.util.HashMap;
import java.util.Map;

public final class AccountStore {
    private final Map<String, Integer> accounts = new HashMap<>();

    public AccountStore(Map<String, Integer> initial) {
        accounts.putAll(initial);
    }

    public int balance(String accountId) {
        Integer balance = accounts.get(accountId);
        if (balance == null) {
            throw new IllegalArgumentException("unknown account: " + accountId);
        }
        return balance;
    }

    public void setBalance(String accountId, int balance) {
        accounts.put(accountId, balance);
    }
}
