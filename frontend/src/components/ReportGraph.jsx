import {
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';

export default function ReportGraph({ graphData, noData }) {
  if (noData) {
    return (
      <div className="no-data-box" role="status">
        <p className="no-data-title rgb-text">No Previous Data</p>
        <p className="no-data-sub">
          This URL has not been reported yet. Submit a report below to start tracking its 7-day history.
        </p>
      </div>
    );
  }

  const xLabels = Array.isArray(graphData?.x) ? graphData.x : [];
  const manualValues = Array.isArray(graphData?.manualy) ? graphData.manualy : [];
  const systemValues = Array.isArray(graphData?.autoy) ? graphData.autoy : [];

  const chartData = xLabels.map((dateLabel, idx) => ({
    date: dateLabel,
    manual: Number(manualValues[idx] ?? 0),
    system: Number(systemValues[idx] ?? 0),
  }));

  return (
    <div className="graph-box">
      <ResponsiveContainer width="100%" height="100%">
        <LineChart data={chartData} margin={{ top: 10, right: 20, left: 0, bottom: 5 }}>
          <CartesianGrid stroke="rgba(255,255,255,0.12)" strokeDasharray="3 3" />
          <XAxis
            dataKey="date"
            stroke="#9CA3AF"
            tick={{ fill: '#9CA3AF', fontSize: 12 }}
          />
          <YAxis
            allowDecimals={false}
            stroke="#9CA3AF"
            tick={{ fill: '#9CA3AF', fontSize: 12 }}
          />
          <Tooltip
            contentStyle={{
              backgroundColor: '#0A0A0A',
              border: '1px solid rgba(255,255,255,0.35)',
              color: '#F9FAFB',
              borderRadius: 0,
            }}
            labelStyle={{ color: '#00FFFF', fontWeight: 700 }}
          />
          <Line
            type="monotone"
            dataKey="manual"
            name="ManualReport"
            stroke="#FF00FF"
            strokeWidth={2.5}
            dot={{ r: 4, fill: '#FF00FF', stroke: '#0A0A0A', strokeWidth: 1.5 }}
            activeDot={{ r: 6, fill: '#FF00FF' }}
          />
          <Line
            type="monotone"
            dataKey="system"
            name="SystemReport"
            stroke="#00FFFF"
            strokeWidth={2.5}
            dot={{ r: 4, fill: '#00FFFF', stroke: '#0A0A0A', strokeWidth: 1.5 }}
            activeDot={{ r: 6, fill: '#00FFFF' }}
          />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
