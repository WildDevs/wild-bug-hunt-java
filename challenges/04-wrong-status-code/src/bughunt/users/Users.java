package bughunt.users;

import java.util.Map;

public final class Users {
    private Users() {
    }

    public record Response(int status, Map<String, Object> body) {
    }

    public static final class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }

    public static int statusForError(Throwable error) {
        if (error instanceof ValidationException) {
            return 400;
        }
        return 500;
    }

    public static Response createUser(Map<String, Object> body) {
        try {
            Object email = body.get("email");
            if (email == null || email.toString().isBlank()) {
                throw new ValidationException("email is required");
            }
            return new Response(201, Map.of("email", email.toString()));
        } catch (RuntimeException error) {
            return new Response(statusForError(error), Map.of("error", error.getMessage()));
        }
    }
}
