const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

/**
 * Fetches weather-based fire danger zones from the Java backend.
 */
export async function fetchRiskZones() {
  try {
    const res = await fetch(`${API_BASE}/api/risk-zones`, {
      signal: AbortSignal.timeout(15000),
    });

    if (!res.ok) {
      throw new Error(`API responded with ${res.status}`);
    }

    const data = await res.json();

    return {
      riskZones: data,
      error: null,
    };
  } catch (err) {
    console.warn('Unable to retrieve risk zone data:', err.message);

    return {
      riskZones: [],
      error: 'Fire danger data temporarily unavailable.',
    };
  }
}
