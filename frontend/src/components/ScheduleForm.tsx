"use client";
import { useState } from "react";
import type { Vehicle } from "@/lib/api-client";

interface Props {
  vehicles: Vehicle[];
  onSubmit: (vehicleId: number, targetCharge: number) => Promise<void>;
  onClose: () => void;
  loading: boolean;
}

export function ScheduleForm({ vehicles, onSubmit, onClose, loading }: Props) {
  const [vehicleId, setVehicleId] = useState(vehicles[0]?.id ?? 0);
  const [targetCharge, setTargetCharge] = useState(80);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    await onSubmit(vehicleId, targetCharge);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm">
      <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl">
        <h2 className="mb-4 text-lg font-semibold text-gray-900">Request Charge Schedule</h2>
        <p className="mb-5 text-sm text-gray-500">
          The optimizer will pick the cheapest upcoming rate window.
        </p>
        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <label className="flex flex-col gap-1">
            <span className="text-sm font-medium text-gray-700">Vehicle</span>
            <select
              value={vehicleId}
              onChange={(e) => setVehicleId(Number(e.target.value))}
              className="rounded-lg border border-gray-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              {vehicles.map((v) => (
                <option key={v.id} value={v.id}>
                  {v.name} ({v.model})
                </option>
              ))}
            </select>
          </label>

          <label className="flex flex-col gap-1">
            <span className="text-sm font-medium text-gray-700">
              Target charge: <strong>{targetCharge}%</strong>
            </span>
            <input
              type="range"
              min={10}
              max={100}
              step={5}
              value={targetCharge}
              onChange={(e) => setTargetCharge(Number(e.target.value))}
              className="accent-blue-600"
            />
            <div className="flex justify-between text-xs text-gray-400">
              <span>10%</span><span>100%</span>
            </div>
          </label>

          <div className="flex gap-3 pt-2">
            <button
              type="submit"
              disabled={loading}
              className="flex-1 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50 transition-colors"
            >
              {loading ? "Requesting…" : "Request Schedule"}
            </button>
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg border border-gray-200 px-4 py-2 text-sm text-gray-500 hover:bg-gray-50 transition-colors"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
