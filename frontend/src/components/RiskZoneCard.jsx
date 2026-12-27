import RiskBadge from './RiskBadge';
import { RISK_LEVEL_HEX } from '../constants';

function timeAgo(isoString) {
  if (!isoString) return 'N/A';

  // Open-Meteo returns UTC timestamps without a timezone suffix.
  const timestamp = new Date(`${isoString}Z`).getTime();

  if (!Number.isFinite(timestamp)) return 'N/A';

  const diffMs = Math.max(0, Date.now() - timestamp);
  const mins = Math.round(diffMs / 60000);

  if (mins < 60) return `${mins}m ago`;

  const hours = Math.round(mins / 60);

  if (hours < 24) return `${hours}h ago`;

  return `${Math.round(hours / 24)}d ago`;
}

export default function RiskZoneCard({ zone, selected, onSelect }) {
  return (
    <div
      className={`risk-card${selected ? ' selected' : ''}`}
      onClick={() => onSelect(zone.id)}
      role="button"
      tabIndex={0}
    >
      <div className="risk-card-top">
        <div
          className="risk-pct"
          style={{
            color: RISK_LEVEL_HEX[zone.riskLevel] || '#808080',
          }}
          title="Fosberg Fire Weather Index (0–100)"
        >
          {zone.riskPct ?? 'N/A'}
        </div>

        <div style={{ flex: 1 }}>
          <h3>{zone.name}</h3>
          <p className="county">{zone.county}</p>
        </div>

        <RiskBadge level={zone.riskLevel} />
      </div>

      <div className="risk-meta">
        <span>
          {zone.tempF == null ? 'N/A' : `${zone.tempF}°F`}
        </span>

        <span>
          {zone.humidityPct == null
            ? 'N/A humidity'
            : `${zone.humidityPct}% humidity`}
        </span>

        <span>
          {zone.windMph == null
            ? 'N/A wind'
            : `${zone.windMph} mph wind`}
        </span>

        <span>{timeAgo(zone.lastUpdate)}</span>
      </div>

      <p className="summary">{zone.summary}</p>
    </div>
  );
}
