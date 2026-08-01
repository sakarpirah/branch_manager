// Small helpers shared across pages.

export function formatCurrency(value) {
  const n = Number(value || 0);
  return n.toLocaleString('en-US', {
    style: 'currency',
    currency: 'USD',
    maximumFractionDigits: 0,
  });
}

export function formatCompact(value) {
  const n = Number(value || 0);
  if (n >= 1_000_000) return `$${(n / 1_000_000).toFixed(1)}M`;
  if (n >= 1_000) return `$${(n / 1_000).toFixed(0)}K`;
  return `$${n}`;
}

export function initials(name = '') {
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((s) => s[0]?.toUpperCase())
    .join('');
}

/**
 * The charts in the Figma designs show a 12-month trend, but the backend only
 * tracks cumulative totals. As the Claude prompt instructs, we synthesize a
 * plausible time-series anchored to the live total for visual purposes only.
 */
export function syntheticTrend(total, points = 12) {
  const labels = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
  const result = [];
  // Gentle upward ramp ending at the real total.
  for (let i = 0; i < points; i++) {
    const factor = 0.45 + (0.55 * i) / (points - 1);
    result.push({
      label: labels[i % 12],
      value: Math.round((total || 0) * factor),
    });
  }
  return result;
}
