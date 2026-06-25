import type { Vehicle } from "@/lib/api-client";

interface Props {
  vehicle: Vehicle;
  onRequestSchedule: (vehicleId: number) => void;
  onDelete: (vehicleId: number) => void;
}

const CHARGE_COLOR = (pct: number) => {
  if (pct >= 80) return "bg-green-500";
  if (pct >= 40) return "bg-yellow-400";
  return "bg-red-500";
};

export function VehicleCard({ vehicle, onRequestSchedule, onDelete }: Props) {
  return (
    <div className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm flex flex-col gap-3">
      <div className="flex items-start justify-between">
        <div>
          <h2 className="text-lg font-semibold text-gray-900">{vehicle.name}</h2>
          <p className="text-sm text-gray-500">{vehicle.model}</p>
        </div>
        <span className="rounded-full bg-blue-100 px-3 py-1 text-xs font-medium text-blue-700">
          {vehicle.batteryCapacityKwh} kWh
        </span>
      </div>

      {/* Charge bar */}
      <div>
        <div className="mb-1 flex justify-between text-xs text-gray-500">
          <span>Current charge</span>
          <span>{vehicle.currentChargePercent}%</span>
        </div>
        <div className="h-3 w-full overflow-hidden rounded-full bg-gray-100">
          <div
            className={`h-full rounded-full transition-all ${CHARGE_COLOR(vehicle.currentChargePercent)}`}
            style={{ width: `${Math.min(vehicle.currentChargePercent, 100)}%` }}
          />
        </div>
      </div>

      <div className="flex gap-2 text-xs text-gray-600">
        <span>Target: <strong>{vehicle.targetChargePercent}%</strong></span>
        <span>·</span>
        <span>Max cost: <strong>${vehicle.maxCostCap}</strong></span>
      </div>

      <div className="flex gap-2 pt-1">
        <button
          onClick={() => onRequestSchedule(vehicle.id)}
          className="flex-1 rounded-lg bg-blue-600 px-3 py-2 text-sm font-medium text-white hover:bg-blue-700 transition-colors"
        >
          Schedule Charge
        </button>
        <button
          onClick={() => onDelete(vehicle.id)}
          className="rounded-lg border border-gray-200 px-3 py-2 text-sm text-gray-500 hover:bg-gray-50 transition-colors"
        >
          Remove
        </button>
      </div>
    </div>
  );
}
