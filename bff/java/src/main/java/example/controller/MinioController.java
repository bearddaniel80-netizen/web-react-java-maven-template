package example.controller;

import example.service.FastapiClient;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * BFF controller for object-storage (MinIO) related routes, delegating to the
 * upstream FastAPI service.
 *
 * <p>Browser clients call this controller only; it validates the request at the
 * edge and forwards it upstream through {@link FastapiClient}. It holds no state
 * and is thread-safe.
 *
 * @see FastapiClient
 */
@Slf4j
@RestController
public class MinioController {

    /** Upstream FastAPI client used for all proxied calls. */
    private final FastapiClient fastapi;

    /**
     * Creates the controller.
     *
     * @param fastapi client for the upstream FastAPI service; must not be {@code null}
     */
    public MinioController(FastapiClient fastapi) {
        log.trace("Enter:");
        log.debug("FastApiClient: {}", fastapi);
        this.fastapi = fastapi;
        log.trace("Exit:");
    }

    /**
     * Accepts a multipart file upload and forwards it to the upstream
     * {@code /api/uploads} endpoint.
     *
     * <p>The request is rejected before any upstream call if the {@code file}
     * part is missing or empty. When the client supplies no filename or content
     * type, the defaults {@code "upload"} and {@code "application/octet-stream"}
     * are used respectively.
     *
     * @param file        the uploaded file (multipart part {@code "file"}); required
     *                    in practice, though declared optional so that a missing
     *                    part yields a 400 rather than a framework-level error
     * @param description optional free-text description (form field
     *                    {@code "description"}), forwarded upstream only when present
     * @return the upstream response, with its original status code and body
     * @throws ResponseStatusException with {@link HttpStatus#BAD_REQUEST} if the
     *         file is absent or empty
     * @throws ResponseStatusException with {@link HttpStatus#INTERNAL_SERVER_ERROR}
     *         if the upstream call fails for any reason; the original exception
     *         is preserved as the cause
     */
    @PostMapping("/api/uploads")
    public ResponseEntity<Object> upload(
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "description", required = false) String description
    ) {
        log.trace("Enter:");
        log.trace("Endpoint: {}", "/api/uploads");
        log.debug("File: {}", file);
        log.debug("Description: {}", description);

        if (file == null || file.isEmpty()) {
            log.error("File either null or empty");
            log.trace("Exit with error:");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No file uploaded");
        }

        Map<String, Object> fields = description == null
                ? Map.of()
                : Map.of("description", description);

        log.debug("Fields: {}", fields);

        try {
            log.debug("Filename: {}", file.getOriginalFilename());
            log.debug("Content Type: {}", file.getContentType());
            log.trace("Exit:");
            return fastapi.uploadMetadata(
                    "/api/uploads",
                    file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename(),
                    file.getContentType() == null ? "application/octet-stream" : file.getContentType(),
                    fields
            );
        } catch (Exception e) {
            log.error("Upload failed");
            log.trace("Exit with error:");
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Upload failed", e);
        }
    }
}
