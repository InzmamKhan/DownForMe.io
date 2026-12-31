package io.downforme.service;

import io.downforme.exception.InvalidUrlException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class UrlNormalizer {

    private static final int MAX_URL_LENGTH = 2048;
    private static final Pattern HAS_SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*://");
    private static final Pattern SQL_INJECTION_GUARD = Pattern.compile(
            "(?i)(;|--|\\/\\*|\\*\\/|\\bunion\\b\\s+\\bselect\\b|\\bdrop\\b\\s+\\btable\\b|\\bdelete\\b\\s+\\bfrom\\b|\\binsert\\b\\s+\\binto\\b|\\bor\\b\\s+1\\s*=\\s*1)"
    );

    private final boolean allowPrivateIps;

    public UrlNormalizer(@Value("${app.checker.allow-private-ips:false}") boolean allowPrivateIps) {
        this.allowPrivateIps = allowPrivateIps;
    }

    public NormalizedUrl normalizeAndValidate(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new InvalidUrlException("Please enter a valid URL.");
        }

        String trimmed = rawUrl.trim();
        if (trimmed.length() > MAX_URL_LENGTH) {
            throw new InvalidUrlException("URL must be 2048 characters or fewer.");
        }

        if (trimmed.chars().anyMatch(ch -> ch < 32 || ch == 127 || ch == ' ')) {
            throw new InvalidUrlException("URL contains invalid whitespace or control characters.");
        }

        if (SQL_INJECTION_GUARD.matcher(trimmed).find()) {
            throw new InvalidUrlException("URL contains disallowed characters or patterns.");
        }

        String candidate = HAS_SCHEME.matcher(trimmed).find() ? trimmed : "https://" + trimmed;

        URI parsed;
        try {
            parsed = new URI(candidate);
        } catch (URISyntaxException ex) {
            throw new InvalidUrlException("URL syntax is invalid. Example: https://example.com");
        }

        String scheme = parsed.getScheme() == null ? "" : parsed.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) {
            throw new InvalidUrlException("Only http:// and https:// URLs are supported.");
        }

        String host = parsed.getHost();
        if (host == null || host.isBlank()) {
            throw new InvalidUrlException("URL must include a valid hostname.");
        }
        host = host.toLowerCase(Locale.ROOT);

        if (parsed.getUserInfo() != null) {
            throw new InvalidUrlException("URLs containing embedded credentials are not allowed.");
        }

        int port = parsed.getPort();
        if (port == 0 || port < -1 || port > 65535) {
            throw new InvalidUrlException("URL contains an invalid port.");
        }

        // Normalize path: strip trailing slash(es)
        String rawPath = parsed.getRawPath();
        String path = (rawPath == null) ? "" : rawPath.replaceAll("/+$", "");

        String query = parsed.getRawQuery();
        StringBuilder normalized = new StringBuilder();
        normalized.append(scheme).append("://").append(host);
        if (port != -1 && !((scheme.equals("http") && port == 80) || (scheme.equals("https") && port == 443))) {
            normalized.append(':').append(port);
        }
        normalized.append(path);
        if (query != null && !query.isEmpty()) {
            normalized.append('?').append(query);
        }

        URI finalUri;
        try {
            finalUri = new URI(normalized.toString());
        } catch (URISyntaxException ex) {
            throw new InvalidUrlException("Normalized URL is invalid.");
        }

        return new NormalizedUrl(normalized.toString(), finalUri, host);
    }

    public void assertSafeTarget(URI uri) {
        if (allowPrivateIps) {
            return;
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new InvalidUrlException("URL must include a valid hostname.");
        }

        String lowerHost = host.toLowerCase(Locale.ROOT);
        if (lowerHost.equals("localhost") || lowerHost.endsWith(".localhost") || lowerHost.endsWith(".local")) {
            throw new InvalidUrlException("Checking localhost or internal network addresses is not allowed.");
        }

        InetAddress[] addresses;
        try {
            addresses = InetAddress.getAllByName(host);
        } catch (UnknownHostException ex) {
            // Let SiteCheckService handle DNS lookup failures as DOWN rather than 400
            return;
        }

        for (InetAddress address : addresses) {
            if (isBlockedAddress(address)) {
                throw new InvalidUrlException("Checking private, loopback, or internal IP addresses is not allowed.");
            }
        }
    }

    private boolean isBlockedAddress(InetAddress address) {
        if (address.isAnyLocalAddress()
                || address.isLoopbackAddress()
                || address.isLinkLocalAddress()
                || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return true;
        }

        byte[] bytes = address.getAddress();
        if (bytes.length == 4) {
            int first = bytes[0] & 0xFF;
            int second = bytes[1] & 0xFF;
            // 100.64.0.0/10 (Carrier-grade NAT), 0.0.0.0/8, 169.254.0.0/16 (Metadata)
            if (first == 0) return true;
            if (first == 100 && second >= 64 && second <= 127) return true;
            if (first == 169 && second == 254) return true;
        } else if (address instanceof Inet6Address) {
            // Block IPv6 unique local addresses fc00::/7
            int first = bytes[0] & 0xFF;
            if ((first & 0xFE) == 0xFC) return true;
        }
        return false;
    }

    public record NormalizedUrl(String urlString, URI uri, String host) {
    }
}
