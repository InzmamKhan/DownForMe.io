import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { cleanAndValidateUrl } from '../utils/urlCleaner.js';

export default function HomePage() {
  const navigate = useNavigate();
  const [inputUrl, setInputUrl] = useState('');
  const [error, setError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  function handleSubmit(event) {
    event.preventDefault();
    if (isSubmitting) return;

    setError('');
    const result = cleanAndValidateUrl(inputUrl);
    if (!result.valid) {
      setError(result.error);
      return;
    }

    setIsSubmitting(true);
    navigate(`/result?url=${encodeURIComponent(result.url)}`);
  }

  return (
    <main className="page home-page">
      <div className="media hero-banner" aria-hidden="true" />
      <h1 className="hero-title rgb-text">DownForMe.io</h1>
      <p className="hero-subtitle">
        Check whether any website is currently UP or DOWN from our server and inspect its 7-day outage report history.
      </p>

      <form className="search-form" onSubmit={handleSubmit} noValidate>
        <input
          type="text"
          className="url-input"
          value={inputUrl}
          onChange={(e) => {
            setInputUrl(e.target.value);
            if (error) setError('');
          }}
          placeholder="https://example.com"
          aria-label="Website URL"
          autoComplete="url"
          spellCheck="false"
          disabled={isSubmitting}
        />
        <button
          type="submit"
          className="button"
          disabled={isSubmitting}
        >
          {isSubmitting ? 'Checking...' : 'Check'}
        </button>
      </form>

      {error && (
        <div className="banner" role="alert">
          {error}
        </div>
      )}

      <p className="hint-text">
        Requests are sent from the server (HEAD, HEAD, GET, GET) with 3s timeout and 3s retry intervals.
      </p>
    </main>
  );
}
