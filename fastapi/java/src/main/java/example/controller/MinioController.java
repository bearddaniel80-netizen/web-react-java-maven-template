package example.controller;

import example.dto.UploadUrlRequest;
import example.security.Secrets;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Issues short-lived presigned URLs so clients can upload to and download from
 * the configured MinIO bucket directly, without file bytes passing through
 * this service.
 *
 * <p>Typical flow: a caller requests an upload URL, receives a generated
 * {@code object_name} plus a presigned {@code PUT} URL, uploads straight to
 * MinIO, and later requests a presigned {@code GET} URL using the stored
 * {@code object_name}.
 *
 * <p>Presigned URLs embed the host from the {@link MinioClient} endpoint
 * configuration. That host must be reachable by whoever consumes the URL; an
 * internal-only hostname (for example a Compose/Swarm service name) will not
 * resolve from a browser.
 *
 * <p>This class is stateless and thread-safe.
 *
 * @see Secrets
 * @see MinioClient#getPresignedObjectUrl(GetPresignedObjectUrlArgs)
 */
@Slf4j
@RestController
public class MinioController {

    /** Client used to sign URLs against the MinIO endpoint. */
    private final MinioClient minio;

    /** Verifies the internal service-to-service key. */
    private final Secrets secrets;

    /** Target bucket for all generated URLs. */
    private final String bucket;

    /**
     * Creates the controller.
     *
     * @param minio   configured MinIO client; must not be {@code null}
     * @param secrets verifier for the internal API key; must not be {@code null}
     * @param bucket  bucket name, from the {@code minio.bucket} property; the
     *                bucket is assumed to exist and is not checked here
     */
    public MinioController(MinioClient minio, Secrets secrets, @Value("${minio.bucket}") String bucket) {
        log.trace("Enter:");
        log.debug("Minio Client: {}", minio);
        log.debug("API Key Verifier: {}", secrets);
        log.debug("Minio Bucket: {}", bucket);
        this.minio = minio;
        this.secrets = secrets;
        this.bucket = bucket;
        log.trace("Exit:");
    }

    /**
     * Generates a presigned {@code PUT} URL for uploading a single object.
     *
     * <p>The object name is a random UUID plus the extension taken from the
     * requested filename, if any. The original filename is not preserved in
     * storage, so callers that need it must persist it themselves alongside
     * the returned {@code object_name}. The URL is valid for 1 day.
     *
     * <p>Requires a valid internal key. A missing key is treated the same as an
     * invalid one (see {@link Secrets#verifyInternalKey(String)}).
     *
     * @param file request body containing the client's filename; the filename
     *             may be {@code null}, in which case no extension is used
     * @param key  value of the {@code x-internal-key} header; {@code null} if
     *             omitted, in which case verification fails
     * @return a map with {@code object_name} (the generated storage key) and
     *         {@code url} (the presigned upload URL)
     * @throws ResponseStatusException with {@link HttpStatus#INTERNAL_SERVER_ERROR}
     *         if the URL cannot be generated
     * @throws RuntimeException if the internal key is missing or invalid (see
     *         {@link Secrets#verifyInternalKey(String)} for the concrete type)
     */
    @PostMapping("/api/uploads")
    public Map<String, String> createUploadUrl(@RequestBody UploadUrlRequest file,
            @RequestHeader(value = "x-internal-key", required = false) String key) {
        log.trace("Enter:");
        log.trace("Endpoint: {}", "/api/uploads");
        log.debug("File: {}", file);
        log.debug("API Key: ");
        log.debug("API Key Verifier: {}", secrets);
        secrets.verifyInternalKey(key);

        String name = file.getFilename();
        String ext = (name != null && name.contains(".")) ? name.substring(name.lastIndexOf('.')) : "";
        String objectName = UUID.randomUUID() + ext;
        log.debug("Filename: {}", name);
        log.debug("File Extension: {}", ext);
        log.debug("Minio Storage Name: {}", objectName);

        log.trace("Exit:");
        return Map.of("object_name", objectName, "url", presign(Method.PUT, objectName, 1, TimeUnit.DAYS));
    }

    /**
     * Generates a presigned {@code GET} URL for downloading an existing object.
     *
     * <p>The URL is valid for 10 minutes. Existence is not verified: a URL is
     * returned even for an object that does not exist, and the failure appears
     * only when the URL is used.
     *
     * <p>This route performs no authentication, unlike
     * {@link #createUploadUrl}. Access control relies on the caller or an
     * upstream gateway.
     *
     * @param objectName storage key as returned by {@link #createUploadUrl};
     *                   a single leading {@code /} (from the catch-all path
     *                   match) is stripped
     * @return a map with a single {@code url} entry
     * @throws ResponseStatusException with {@link HttpStatus#INTERNAL_SERVER_ERROR}
     *         if the URL cannot be generated
     */
    @GetMapping("/api/downloads/{*objectName}")
    public Map<String, String> createDownloadUrl(@PathVariable String objectName) {
        log.trace("Enter:");
        log.trace("Endpoint: {}", "/api/downloads/{*objectName}");
        log.debug("Minio Storage Name: {}", objectName);

        String name = objectName.startsWith("/") ? objectName.substring(1) : objectName;
        
        log.debug("Filename: {}", name);
        log.trace("Exit:");
        return Map.of("url", presign(Method.GET, name, 10, TimeUnit.MINUTES));
    }

    /**
     * Signs a URL for the given object.
     *
     * @param method HTTP method the URL will permit ({@code GET} or {@code PUT})
     * @param object object key within the configured bucket
     * @param amount validity duration, in {@code unit}s
     * @param unit   unit for {@code amount}
     * @return the presigned URL
     * @throws ResponseStatusException with {@link HttpStatus#INTERNAL_SERVER_ERROR}
     *         if signing fails
     */
    private String presign(Method method, String object, int amount, TimeUnit unit) {
        log.trace("Enter:");
        log.debug("HTTP Request Method: {}", method);
        log.debug("Minio Storage Name: {}", object);
        log.debug("Allowed Time: {}", amount);
        log.debug("Allowed Time Units: {}", unit);

        try {
            log.trace("Exit:");
            return minio.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(method).bucket(bucket).object(object).expiry(amount, unit).build());
        } catch (Exception e) {
            log.error("Upload failed");
            log.trace("Exit with error:");
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}