// California-only map configuration.
export const CALIFORNIA_CENTER = [37.2, -119.4];

export const CALIFORNIA_BOUNDS = [
  [32.4, -124.6],
  [42.1, -113.9],
];

export const DEFAULT_ZOOM = 6;

// Risk-level color coding.
export const RISK_LEVEL_COLORS = {
  Extreme: 'var(--color-extreme)',
  High: 'var(--color-high)',
  Moderate: 'var(--color-moderate)',
  Low: 'var(--color-low)',
  Unavailable: '#808080',
};

export const RISK_LEVEL_HEX = {
  Extreme: '#c53030',
  High: '#e8720d',
  Moderate: '#d9971c',
  Low: '#4c9a63',
  Unavailable: '#808080',
};

// Mirrors the provisional thresholds used server-side.
export function riskLevelFromPct(riskPct) {
  if (!Number.isFinite(riskPct)) return 'Unavailable';

  if (riskPct >= 75) return 'Extreme';
  if (riskPct >= 50) return 'High';
  if (riskPct >= 25) return 'Moderate';

  return 'Low';
}
