"use client";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  Cell,
} from "recharts";
import type { UtilityRate } from "@/lib/api-client";

interface Props {
  rates: UtilityRate[];
}

const COLOR_BY_RATE = (rate: number) => {
  if (rate <= 0.1) return "#22c55e"; // green — off-peak
  if (rate <= 0.18) return "#eab308"; // yellow — mid-peak
  return "#ef4444"; // red — on-peak
};

export function RateChart({ rates }: Props) {
  const data = rates.map((r) => ({
    name: r.label,
    rate: r.ratePerKwh,
    window: `${r.windowStart.slice(0, 5)} – ${r.windowEnd.slice(0, 5)}`,
  }));

  return (
    <div className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm">
      <h3 className="mb-4 text-sm font-semibold text-gray-700">
        Utility Rate Windows ($/kWh)
      </h3>
      <ResponsiveContainer width="100%" height={220}>
        <BarChart data={data} margin={{ top: 5, right: 10, left: -10, bottom: 5 }}>
          <XAxis dataKey="name" tick={{ fontSize: 11 }} />
          <YAxis tick={{ fontSize: 11 }} tickFormatter={(v) => `$${v}`} />
          <Tooltip
            formatter={(value) => [`$${Number(value).toFixed(4)}/kWh`, "Rate"]}
            labelFormatter={(label, payload) =>
              `${label} · ${payload?.[0]?.payload?.window ?? ""}`
            }
          />
          <Bar dataKey="rate" radius={[4, 4, 0, 0]}>
            {data.map((entry, i) => (
              <Cell key={i} fill={COLOR_BY_RATE(entry.rate)} />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
      <p className="mt-2 text-xs text-gray-400">
        Green = off-peak · Yellow = mid-peak · Red = on-peak
      </p>
    </div>
  );
}
