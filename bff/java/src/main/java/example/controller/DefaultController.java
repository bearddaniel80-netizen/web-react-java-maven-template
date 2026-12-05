package example.controller;

import example.service.FastapiClient;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Backend-for-frontend (BFF) controller exposing static, read-only routes that
 * are forwarded to the upstream FastAPI service.
 *
 * <p>This controller performs no business logic or payload transformation. It
 * exists so that browser clients talk only to the BFF, keeping the FastAPI
 * service off the public network and centralizing cross-cutting concerns
 * (logging, auth, CORS) in one place.
 *
 * <p>Upstream responses, including non-2xx status codes and bodies, are passed
 * through as received. Connectivity failures and timeouts are the
 * responsibility of {@link FastapiClient} and are surfaced as the exceptions
 * it documents.
 *
 * <p>This class is stateless and thread-safe.
 *
 * @see FastapiClient
 */
@Slf4j
@RestController
public class DefaultController {

    /** Upstream FastAPI client used for all proxied calls. */
    private final FastapiClient fastapi;

    /**
     * Creates the controller.
     *
     * @param fastapi client for the upstream FastAPI service; must not be {@code null}
     */
    public DefaultController(FastapiClient fastapi) {
        log.trace("Enter:");
        log.debug("FastApiClient: {}", fastapi);
        this.fastapi = fastapi;
        log.trace("Exit:");
    }

    /**
     * Liveness/readiness probe that reflects the health of the upstream FastAPI
     * service rather than just this BFF.
     *
     * <p>Intended for container orchestration and load balancer checks, so the
     * result reports {@code UP} only when the upstream dependency is reachable.
     *
     * @return the upstream {@code /health} response, with its original status
     *         code and body
     */
    @GetMapping("/health")
    public ResponseEntity<Object> health() {
        log.trace("Enter:");
        log.trace("Endpoint: {}", "/health");
        log.trace("Exit:");
        return fastapi.get("/health");
    }

    /**
     * Retrieves the primary data set from the upstream FastAPI service.
     *
     * @return the upstream {@code /api/data} response, with its original status
     *         code and body
     */
    @GetMapping("/api/data")
    public ResponseEntity<Object> data() {
        log.trace("Enter:");
        log.trace("Endpoint: {}", "/api/data");
        log.trace("Exit:");
        return fastapi.get("/api/data");
    }
}