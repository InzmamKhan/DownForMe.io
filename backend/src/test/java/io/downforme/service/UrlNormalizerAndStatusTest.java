package io.downforme.service;

import io.downforme.exception.InvalidUrlException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UrlNormalizerAndStatusTest {

    private final UrlNormalizer normalizer = new UrlNormalizer(false);

    @Test
    void normalizesSchemeHostAndTrailingSlash() {
        var result = normalizer.normalizeAndValidate("  Example.COM/  ");
        assertEquals("https://example.com", result.urlString());
    }

    @Test
    void preservesPathAndQuery() {
        var result = normalizer.normalizeAndValidate("https://EXAMPLE.com/status/page/?ref=1");
        assertEquals("https://example.com/status/page?ref=1", result.urlString());
    }

    @Test
    void blocksSqlInjectionPatterns() {
        assertThrows(InvalidUrlException.class, () -> normalizer.normalizeAndValidate("https://example.com; DROP TABLE url_dictionary"));
    }

    @Test
    void validatesUpAndDownStatusCodes() {
        assertTrue(SiteCheckService.isUpStatus(200));
        assertTrue(SiteCheckService.isUpStatus(204));
        assertTrue(SiteCheckService.isUpStatus(301));
        assertTrue(SiteCheckService.isUpStatus(302));
        assertTrue(SiteCheckService.isUpStatus(401));
        assertTrue(SiteCheckService.isUpStatus(403));
        assertTrue(SiteCheckService.isUpStatus(429));

        assertFalse(SiteCheckService.isUpStatus(404));
        assertFalse(SiteCheckService.isUpStatus(405));
        assertFalse(SiteCheckService.isUpStatus(500));
        assertFalse(SiteCheckService.isUpStatus(503));
    }
}
