package io.downforme.service;

import io.downforme.dto.CheckResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
public class SiteCheckService {

    private static final Logger log = LoggerFactory.getLogger(SiteCheckService.class);
    private static final List<String> REQUEST_SEQUENCE = List.of("HEAD", "HEAD", "GET", "GET");
    private static final Set<Integer> EXTRA_UP_CODES = Set.of(301, 302, 401, 403, 429);

    private final UrlNormalizer urlNormalizer;
    private final HttpClient httpClient;
    private final int timeoutMs;
    private final long retryIntervalMs;
    private final int maxResponseBytes;

    public SiteCheckService(
            UrlNormalizer urlNormalizer,
            @Value("${app.checker.timeout-ms:3000}") int timeoutMs,
            @Value("${app.checker.retry-interval-ms:3000}") long retryIntervalMs,
            @Value("${app.checker.max-response-bytes:65536}") int maxResponseBytes
    ) {
        this.urlNormalizer = urlNormalizer;
        this.timeoutMs = timeoutMs;
        this.retryIntervalMs = retryIntervalMs;
        this.maxResponseBytes = maxResponseBytes;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public CheckResponse checkSite(String rawUrl) {
        UrlNormalizer.NormalizedUrl normalized = urlNormalizer.normalizeAndValidate(rawUrl);
        urlNormalizer.assertSafeTarget(normalized.uri());

        String lastMethod = REQUEST_SEQUENCE.get(0);
        int attempts = 0;

        for (int i = 0; i < REQUEST_SEQUENCE.size(); i++) {
            String method = REQUEST_SEQUENCE.get(i);
            lastMethod = method;
            attempts = i + 1;

            try {
                int statusCode = executeSingleRequest(normalized.uri(), method);
                boolean up = isUpStatus(statusCode);
                String message = up
                        ? "Site responded with HTTP " + statusCode + " on " + method + " attempt " + attempts + "."
                        : "Site responded with HTTP " + statusCode + " on " + method + " attempt " + attempts + " (considered DOWN).";
                return new CheckResponse(
                        normalized.urlString(),
                        up ? "UP" : "DOWN",
                        statusCode,
                        attempts,
                        method,
                        message,
                        Instant.now()
                );
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return new CheckResponse(
                        normalized.urlString(),
                        "DOWN",
                        null,
                        attempts,
                        method,
                        "Check was interrupted before completion.",
                        Instant.now()
                );
            } catch (IOException ex) {
                log.debug("Attempt {} ({}) failed for {}: {}", attempts, method, normalized.urlString(), ex.getMessage());
                if (i < REQUEST_SEQUENCE.size() - 1) {
                    try {
                        Thread.sleep(retryIntervalMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return new CheckResponse(
                                normalized.urlString(),
                                "DOWN",
                                null,
                                attempts,
                                method,
                                "Check was interrupted while waiting to retry.",
                                Instant.now()
                        );
                    }
                }
            }
        }

        return new CheckResponse(
                normalized.urlString(),
                "DOWN",
                null,
                attempts,
                lastMethod,
                "No HTTP response received after 4 attempts (HEAD, HEAD, GET, GET). Site appears DOWN.",
                Instant.now()
        );
    }

    private int executeSingleRequest(URI uri, String method) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofMillis(timeoutMs))
                .header("User-Agent", "DownForMe.io/1.0 (+https://downforme.io)")
                .header("Accept", "*/*");

        if ("HEAD".equals(method)) {
            builder.method("HEAD", HttpRequest.BodyPublishers.noBody());
            HttpResponse<Void> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.discarding());
            return response.statusCode();
        }

        builder.GET();
        HttpResponse<InputStream> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofInputStream());
        try (InputStream body = response.body()) {
            drainUpToLimit(body, maxResponseBytes);
        }
        return response.statusCode();
    }

    /**
     * Reads at most maxBytes from the response stream so oversized/malicious payloads
     * are never buffered into server memory.
     */
    private void drainUpToLimit(InputStream stream, int maxBytes) throws IOException {
        if (stream == null) {
            return;
        }
        byte[] buffer = new byte[4096];
        int totalRead = 0;
        while (totalRead < maxBytes) {
            int remaining = maxBytes - totalRead;
            int read = stream.read(buffer, 0, Math.min(buffer.length, remaining));
            if (read == -1) {
                break;
            }
            totalRead += read;
        }
    }

    public static boolean isUpStatus(int statusCode) {
        return (statusCode >= 200 && statusCode <= 299) || EXTRA_UP_CODES.contains(statusCode);
    }
}
