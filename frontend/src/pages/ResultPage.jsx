import { useCallback, useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  checkWebsite,
  fetchReportGraph,
  submitManualReport,
  submitSystemReport,
} from '../api/client.js';
import ReportGraph from '../components/ReportGraph.jsx';
import { GraphSkeleton, StatusSkeleton } from '../components/Skeletons.jsx';
import { cleanAndValidateUrl } from '../utils/urlCleaner.js';

export default function ResultPage() {
  const [searchParams] = useSearchParams();
  const rawParam = searchParams.get('url') || '';
  const validation = cleanAndValidateUrl(rawParam);
  const targetUrl = validation.valid ? validation.url : '';

  const [graphLoading, setGraphLoading] = useState(true);
  const [graphData, setGraphData] = useState(null);
  const [graphNoData, setGraphNoData] = useState(false);
  const [graphError, setGraphError] = useState('');

  const [checkLoading, setCheckLoading] = useState(true);
  const [checkResult, setCheckResult] = useState(null);
  const [checkError, setCheckError] = useState('');

  const [reportSubmitting, setReportSubmitting] = useState(false);
  const [reportSubmitted, setReportSubmitted] = useState(false);
  const [reportMessage, setReportMessage] = useState('');
  const [reportError, setReportError] = useState('');

  const loadGraph = useCallback(async (urlToLoad) => {
    setGraphLoading(true);
    setGraphError('');
    setGraphNoData(false);
    try {
      const data = await fetchReportGraph(urlToLoad);
      setGraphData(data);
    } catch (err) {
      if (err.code === 'NO_PREVIOUS_DATA' || err.status === 404) {
        setGraphNoData(true);
        setGraphData(null);
      } else {
        setGraphError(err.message || 'Failed to load past report history.');
      }
    } finally {
      setGraphLoading(false);
    }
  }, []);

  const loadStatusCheck = useCallback(async (urlToCheck) => {
    setCheckLoading(true);
    setCheckError('');
    setCheckResult(null);
    setReportSubmitted(false);
    setReportMessage('');
    setReportError('');
    try {
      const result = await checkWebsite(urlToCheck);
      setCheckResult(result);
    } catch (err) {
      setCheckError(err.message || 'Failed to check website status.');
    } finally {
      setCheckLoading(false);
    }
  }, []);

  useEffect(() => {
    if (!validation.valid) {
      setGraphLoading(false);
      setCheckLoading(false);
      return;
    }

    loadGraph(targetUrl);
    loadStatusCheck(targetUrl);
  }, [validation.valid, targetUrl, loadGraph, loadStatusCheck]);

  async function handleReportClick() {
    if (!checkResult || reportSubmitting || reportSubmitted) return;

    setReportSubmitting(true);
    setReportError('');
    setReportMessage('');

    try {
      const isDown = checkResult.status === 'DOWN';
      const response = isDown
        ? await submitSystemReport(targetUrl)
        : await submitManualReport(targetUrl);

      setReportSubmitted(true);
      setReportMessage(response.message || 'Report recorded.');
      // Refresh the 7-day graph to reflect the newly saved entry
      loadGraph(targetUrl);
    } catch (err) {
      setReportError(err.message || 'Failed to save your report. Please try again.');
      setReportSubmitting(false);
    }
  }

  return (
    <main className="page">
      <div className="result-shell">
        <header className="topbar">
          <Link to="/" className="rgb-text brand-link">
            DownForMe.io
          </Link>
          <Link to="/" className="button button-secondary">
            Check Another URL
          </Link>
        </header>

        <div className="media vhs-strip" aria-hidden="true" />

        {!validation.valid ? (
          <div className="banner banner-full" role="alert">
            {validation.error} Return to the homepage to enter a valid URL.
          </div>
        ) : (
          <>
            <section className="target-bar" aria-label="Checked URL">
              <span className="target-label">Target URL</span>
              <span className="target-url">{targetUrl}</span>
            </section>

            {/* Graph Phase */}
            <section className="panel" aria-label="7-Day Report History Graph">
              <div className="panel-header">
                <h2 className="panel-title">Past 7 Days Report History</h2>
                <div className="legend-row">
                  <span className="legend-item">
                    <span className="legend-swatch swatch-manual" aria-hidden="true" />
                    ManualReport
                  </span>
                  <span className="legend-item">
                    <span className="legend-swatch swatch-system" aria-hidden="true" />
                    SystemReport
                  </span>
                </div>
              </div>

              {graphLoading ? (
                <GraphSkeleton />
              ) : graphError ? (
                <div className="banner banner-full" role="alert">
                  {graphError}
                </div>
              ) : (
                <ReportGraph graphData={graphData} noData={graphNoData} />
              )}
            </section>

            {/* Response Phase */}
            <section className="panel" aria-label="Live Check Result">
              <div className="panel-header">
                <h2 className="panel-title">Current Server Check</h2>
              </div>

              {checkLoading ? (
                <StatusSkeleton />
              ) : checkError ? (
                <div className="banner banner-full" role="alert">
                  {checkError}
                </div>
              ) : checkResult ? (
                <div className="status-panel">
                  <div className="status-copy">
                    <span
                      className={`status-badge ${
                        checkResult.status === 'UP' ? 'status-up' : 'status-down'
                      }`}
                    >
                      {checkResult.status === 'UP' ? 'WORKING (UP)' : 'NOT WORKING (DOWN)'}
                    </span>
                    <p className="status-meta">{checkResult.message}</p>
                    <p className="status-meta">
                      Method: {checkResult.lastMethod} · Attempts: {checkResult.attempts}/4
                      {checkResult.statusCode != null ? ` · HTTP ${checkResult.statusCode}` : ''}
                    </p>
                  </div>

                  <div className="status-actions">
                    <button
                      type="button"
                      className={`button ${
                        checkResult.status === 'DOWN' ? 'button-report' : 'button-force'
                      }`}
                      onClick={handleReportClick}
                      disabled={reportSubmitting || reportSubmitted}
                    >
                      {reportSubmitted
                        ? 'Reported'
                        : reportSubmitting
                          ? 'Submitting...'
                          : checkResult.status === 'DOWN'
                            ? 'Report'
                            : 'Force Report Anyway'}
                    </button>

                    {reportMessage && (
                      <p className="report-feedback" role="status">
                        {reportMessage}
                      </p>
                    )}
                    {reportError && (
                      <div className="banner banner-full" role="alert">
                        {reportError}
                      </div>
                    )}
                  </div>
                </div>
              ) : null}
            </section>
          </>
        )}
      </div>
    </main>
  );
}
