package example.controller;

import example.security.Secrets;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Service-level endpoints for the Spring backend: an unauthenticated health
 * probe and an internal-only data route guarded by a shared secret.
 *
 * <p>The {@code /api/data} route is intended for service-to-service calls only
 * (for example, from the BFF) and authenticates callers via the
 * {@value #INTERNAL_KEY_HEADER} header. It must not be exposed directly to
 * browser clients.
 *
 * <p>This class is stateless and thread-safe.
 *
 * @see Secrets
 */
@Slf4j
@RestController
public class DefaultController {

    /** Request header carrying the internal service-to-service key. */
    static final String INTERNAL_KEY_HEADER = "x-internal-key";

    /** Verifies the internal key presented by callers. */
    private final Secrets secrets;

    /**
     * Creates the controller.
     *
     * @param secrets verifier for the internal API key; must not be {@code null}
     */
    public DefaultController(Secrets secrets) {
        log.trace("Enter:");
        this.secrets = secrets;
        log.trace("Exit:");
    }

    /**
     * Liveness probe for container orchestration and load balancers.
     *
     * <p>Unauthenticated by design. It reports only that this process is up
     * and does not check downstream dependencies.
     *
     * @return a map containing {@code status=ok}
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        log.trace("Enter:");
        log.trace("Exit:");
        return Map.of("status", "ok");
    }

    /**
     * Returns a sample payload to authenticated internal callers.
     *
     * <p>The key is validated before any work is done. The header is declared
     * optional at the binding level so that a missing key is handled by
     * {@link Secrets#verifyInternalKey(String)} and produces the same error as
     * an invalid one, instead of a framework-level 400.
     *
     * @param key value of the {@value #INTERNAL_KEY_HEADER} header; may be
     *            {@code null} if the caller omitted it, in which case
     *            verification fails
     * @return a map containing a {@code message} entry
     * @throws RuntimeException if the key is missing or invalid (see
     *         {@link Secrets#verifyInternalKey(String)} for the exact type and
     *         resulting HTTP status, typically 401 or 403)
     */
    @GetMapping("/api/data")
    public Map<String, String> data(
            @RequestHeader(value = INTERNAL_KEY_HEADER, required = false) String key) {
        log.trace("Enter:");
        secrets.verifyInternalKey(key);
        log.trace("Exit:");
        return Map.of("message", "Hello from Spring");
    }
}