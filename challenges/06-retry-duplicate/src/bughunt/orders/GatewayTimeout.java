package bughunt.orders;

import java.util.Map;

public final class GatewayTimeout extends RuntimeException {
    private final String code;

    public GatewayTimeout(String code) {
        super(code);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
