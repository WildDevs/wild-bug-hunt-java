package bughunt.users;

import bughunt.TestSupport;

import java.util.Map;

public final class UsersTest {
    private UsersTest() {
    }

    public static void main(String[] args) {
        missingEmailIsAClientError();
        validUserIsCreated();
        unexpectedErrorStaysAServerError();
        TestSupport.finish();
    }

    private static void missingEmailIsAClientError() {
        Users.Response response = Users.createUser(Map.of());
        TestSupport.equal(400, response.status(), "missing email is a client error");
        TestSupport.equal("email is required", response.body().get("error"), "the message is preserved");
    }

    private static void validUserIsCreated() {
        Users.Response response = Users.createUser(Map.of("email", "ada@example.com"));
        TestSupport.equal(201, response.status(), "a valid user is created");
        TestSupport.equal("ada@example.com", response.body().get("email"), "the email is returned");
    }

    private static void unexpectedErrorStaysAServerError() {
        TestSupport.equal(500, Users.statusForError(new IllegalStateException("database offline")),
                "an unexpected error stays a server error");
        TestSupport.equal(400, Users.statusForError(new Users.ValidationException("bad input")),
                "validation is a client error");
    }
}
