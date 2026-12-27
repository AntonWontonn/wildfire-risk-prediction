import RiskZoneCard from './RiskZoneCard';

export default function Sidebar({ riskZones, selectedId, onSelect, collapsed }) {
  const highRiskCount = riskZones.filter(
    (z) =>
      Number.isFinite(z.riskPct) &&
      (z.riskLevel === 'High' || z.riskLevel === 'Extreme')
  ).length;

  const unavailableCount = riskZones.filter(
    (z) => !Number.isFinite(z.riskPct)
  ).length;

  return (
    <aside className={`sidebar${collapsed ? ' collapsed' : ''}`}>
      <div className="sidebar-header">
        <h2>California Risk Zones</h2>
        <p>
          {riskZones.length} tracked &middot; {highRiskCount} high or extreme risk
        </p>

        {unavailableCount > 0 && (
          <p>{unavailableCount} unavailable</p>
        )}
      </div>

      <div className="sidebar-list">
        {riskZones.length === 0 && (
          <div className="empty-state">
            No risk zone data available right now.
          </div>
        )}

        {riskZones
          .slice()
          .sort((a, b) => (b.riskPct ?? -1) - (a.riskPct ?? -1))
          .map((zone) => (
            <RiskZoneCard
              key={zone.id}
              zone={zone}
              selected={zone.id === selectedId}
              onSelect={onSelect}
            />
          ))}
      </div>
    </aside>
  );
}
