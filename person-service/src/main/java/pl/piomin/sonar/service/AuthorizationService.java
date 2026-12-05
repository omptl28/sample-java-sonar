package pl.piomin.sonar.service;

import org.springframework.stereotype.Service;
import pl.piomin.sonar.exception.AuthenticationException;
import pl.piomin.sonar.model.User;
import pl.piomin.sonar.model.UserType;
import pl.piomin.sonar.model.data.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.logging.Logger;

/**
 * The class performing authentication and authorization
 * @author minkowp
 *
 */
@Service
public class AuthorizationService {

    private static final Logger LOGGER = Logger.getLogger(AuthorizationService.class.getName());
    private static final String BASIC_PREFIX = "Basic ";
    private static final String MALFORMED_HEADER = "Malformed Authorization header";

    private final UserRepository repository;

    public AuthorizationService(UserRepository repository) {
        this.repository = repository;
    }

    /**
     * Main authentication method
     *
     * @param authHeader
     * @return
     * @throws AuthenticationException
     */
    public boolean authorize(String authHeader) throws AuthenticationException {
        if (authHeader == null || authHeader.isBlank()) {
            throw new AuthenticationException("Missing Authorization header");
        }
        final String encoded = authHeader.startsWith(BASIC_PREFIX)
                ? authHeader.substring(BASIC_PREFIX.length())
                : authHeader;
        final String header;
        try {
            header = new String(Base64.getDecoder().decode(encoded.trim()), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new AuthenticationException(MALFORMED_HEADER, e);
        }
        final int separator = header.indexOf(':');
        if (separator < 0) {
            throw new AuthenticationException(MALFORMED_HEADER);
        }
        final String username = header.substring(0, separator);
        final String password = header.substring(separator + 1);
        // Only the user name is logged; the original code wrote "user:password" to the log.
        LOGGER.info(() -> "authorize: " + username);
        User user = repository.findByUsername(username);
        if (user == null || !MessageDigest.isEqual(
                user.getPassword().getBytes(StandardCharsets.UTF_8),
                password.getBytes(StandardCharsets.UTF_8))) {
            throw new AuthenticationException("User not authenticated");
        }
        if (user.getType() == UserType.GUEST) {
            throw new AuthenticationException("User not allowed to call this method");
        }
        LOGGER.info("User is allowed to call this method");
        return true;
    }

}
