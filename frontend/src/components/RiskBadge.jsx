import { RISK_LEVEL_COLORS } from '../constants';

export default function RiskBadge({ level }) {
  const validLevel = Object.hasOwn(RISK_LEVEL_COLORS, level)
    ? level
    : 'Unavailable';

  const color = RISK_LEVEL_COLORS[validLevel];

  return (
    <span className="risk-badge" style={{ background: color }}>
      {validLevel === 'Unavailable'
        ? 'Unavailable'
        : `${validLevel} Risk`}
    </span>
  );
}
