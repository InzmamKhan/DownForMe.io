export function GraphSkeleton() {
  return (
    <div aria-busy="true" aria-label="Loading past reports graph">
      <div className="skeleton skeleton-graph" />
    </div>
  );
}

export function StatusSkeleton() {
  return (
    <div className="status-panel" aria-busy="true" aria-label="Checking website status">
      <div className="status-copy">
        <div className="skeleton skeleton-line short" />
        <div className="skeleton skeleton-line medium" />
        <div className="skeleton skeleton-line" />
      </div>
      <div className="skeleton skeleton-button" />
    </div>
  );
}
