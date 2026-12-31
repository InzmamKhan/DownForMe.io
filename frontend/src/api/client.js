const API_BASE = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/+$/, '');

export class ApiError extends Error {
  constructor(message, { status = 0, code = 'UNKNOWN_ERROR' } = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
  }
}

async function requestJson(path, options = {}) {
  const endpoint = `${API_BASE}${path}`;
  let response;

  try {
    response = await fetch(endpoint, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {}),
      },
    });
  } catch {
    throw new ApiError(
      'Unable to reach the DownForMe.io server. Check that the backend is running and try again.',
      { status: 0, code: 'NETWORK_ERROR' }
    );
  }

  let data = null;
  const contentType = response.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    try {
      data = await response.json();
    } catch {
      data = null;
    }
  }

  if (!response.ok) {
    throw new ApiError(
      data?.message || `Server returned HTTP ${response.status}.`,
      {
        status: response.status,
        code: data?.error || `HTTP_${response.status}`,
      }
    );
  }

  return data;
}

function buildTimestamps() {
  const now = new Date();
  return {
    iso: now.toISOString(),
    date: now.toISOString().slice(0, 10),
  };
}

export function checkWebsite(url) {
  const { iso, date } = buildTimestamps();
  return requestJson('/api/check', {
    method: 'POST',
    body: JSON.stringify({
      url,
      current_timestamp: iso,
      current_date: date,
    }),
  });
}

export function fetchReportGraph(url) {
  const { iso, date } = buildTimestamps();
  return requestJson('/api/graph', {
    method: 'POST',
    body: JSON.stringify({
      url,
      timestamp: iso,
      date,
    }),
  });
}

export function submitSystemReport(url) {
  return requestJson('/api/reports/system', {
    method: 'POST',
    body: JSON.stringify({ url }),
  });
}

export function submitManualReport(url) {
  return requestJson('/api/reports/manual', {
    method: 'POST',
    body: JSON.stringify({ url }),
  });
}
