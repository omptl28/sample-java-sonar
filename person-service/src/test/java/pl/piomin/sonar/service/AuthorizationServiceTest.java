package pl.piomin.sonar.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.piomin.sonar.exception.AuthenticationException;
import pl.piomin.sonar.model.User;
import pl.piomin.sonar.model.UserType;
import pl.piomin.sonar.model.data.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AuthorizationServiceTest {

    private AuthorizationService service;

    private static String basic(String credentials) {
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    @BeforeEach
    void setUp() {
        UserRepository repository = new UserRepository();
        Set<User> users = new HashSet<>();
        users.add(new User(1, "admin", "secret", UserType.ADMIN));
        users.add(new User(2, "guest", "guest", UserType.GUEST));
        repository.setUsers(users);
        service = new AuthorizationService(repository);
    }

    @Test
    void validCredentialsWithBasicPrefixAreAccepted() throws AuthenticationException {
        assertTrue(service.authorize(basic("admin:secret")));
    }

    @Test
    void validCredentialsWithoutPrefixAreAccepted() throws AuthenticationException {
        assertTrue(service.authorize(basic("admin:secret").substring("Basic ".length())));
    }

    @Test
    void wrongPasswordIsRejected() {
        assertThrows(AuthenticationException.class, () -> service.authorize(basic("admin:wrong")));
    }

    @Test
    void unknownUserIsRejected() {
        assertThrows(AuthenticationException.class, () -> service.authorize(basic("nobody:secret")));
    }

    @Test
    void guestIsRejected() {
        assertThrows(AuthenticationException.class, () -> service.authorize(basic("guest:guest")));
    }

    @Test
    void headerWithoutSeparatorIsRejected() {
        assertThrows(AuthenticationException.class, () -> service.authorize(basic("adminsecret")));
    }

    @Test
    void invalidBase64IsRejected() {
        assertThrows(AuthenticationException.class, () -> service.authorize("Basic %%%not-base64%%%"));
    }

    @Test
    void missingHeaderIsRejected() {
        assertThrows(AuthenticationException.class, () -> service.authorize(""));
        assertThrows(AuthenticationException.class, () -> service.authorize(null));
    }
}
