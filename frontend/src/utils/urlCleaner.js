const SQL_INJECTION_PATTERN =
  /(;|--|\/\*|\*\/|\bunion\b\s+\bselect\b|\bdrop\b\s+\btable\b|\bdelete\b\s+\bfrom\b|\binsert\b\s+\binto\b|\bor\b\s+1\s*=\s*1)/i;

const HAS_SCHEME = /^[a-zA-Z][a-zA-Z0-9+.-]*:\/\//;

export function cleanAndValidateUrl(rawInput) {
  if (typeof rawInput !== 'string') {
    return { valid: false, error: 'Please enter a valid website URL.' };
  }

  const trimmed = rawInput.trim();
  if (!trimmed) {
    return { valid: false, error: 'Please enter a website URL before checking.' };
  }

  if (trimmed.length > 2048) {
    return { valid: false, error: 'URL is too long (maximum 2048 characters).' };
  }

  if (/[\s\u0000-\u001F\u007F]/.test(trimmed)) {
    return { valid: false, error: 'URL must not contain spaces or control characters.' };
  }

  if (SQL_INJECTION_PATTERN.test(trimmed)) {
    return { valid: false, error: 'URL contains disallowed characters or patterns.' };
  }

  const candidate = HAS_SCHEME.test(trimmed) ? trimmed : `https://${trimmed}`;

  let parsed;
  try {
    parsed = new URL(candidate);
  } catch {
    return { valid: false, error: 'Invalid URL format. Example: https://example.com' };
  }

  if (parsed.protocol !== 'http:' && parsed.protocol !== 'https:') {
    return { valid: false, error: 'Only http:// and https:// URLs are supported.' };
  }

  if (!parsed.hostname || !parsed.hostname.includes('.') && parsed.hostname !== 'localhost') {
    return { valid: false, error: 'Please enter a complete domain name (for example, example.com).' };
  }

  if (parsed.username || parsed.password) {
    return { valid: false, error: 'URLs with embedded credentials are not allowed.' };
  }

  const scheme = parsed.protocol.toLowerCase();
  const host = parsed.hostname.toLowerCase();
  const port = parsed.port ? `:${parsed.port}` : '';
  const path = parsed.pathname.replace(/\/+$/, '');
  const query = parsed.search || '';

  return {
    valid: true,
    url: `${scheme}//${host}${port}${path}${query}`,
  };
}
