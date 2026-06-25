"use client";
import { useEffect, useState, useCallback } from "react";
import { useRouter } from "next/navigation";
import { api, Vehicle, Schedule, UtilityRate } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-context";
import { VehicleCard } from "@/components/VehicleCard";
import { RateChart } from "@/components/RateChart";
import { ScheduleForm } from "@/components/ScheduleForm";
import { StatusBadge } from "@/components/StatusBadge";

export default function DashboardPage() {
  const router = useRouter();
  const { token, username, logout } = useAuth();

  const [vehicles, setVehicles] = useState<Vehicle[]>([]);
  const [schedules, setSchedules] = useState<Schedule[]>([]);
  const [rates, setRates] = useState<UtilityRate[]>([]);
  const [showScheduleForm, setShowScheduleForm] = useState(false);
  const [scheduleLoading, setScheduleLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // New vehicle form
  const [showVehicleForm, setShowVehicleForm] = useState(false);
  const [newVehicle, setNewVehicle] = useState({
    name: "", model: "", batteryCapacityKwh: 60,
    currentChargePercent: 30, targetChargePercent: 80, maxCostCap: 5,
  });

  const load = useCallback(async () => {
    if (!token) { router.push("/"); return; }
    try {
      const [v, s, r] = await Promise.all([
        api.getVehicles(token),
        api.getSchedules(token),
        api.getRates(),
      ]);
      setVehicles(v);
      setSchedules(s);
      setRates(r);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Load error");
    }
  }, [token, router]);

  useEffect(() => { load(); }, [load]);

  const handleRequestSchedule = async (vehicleId: number, targetCharge: number) => {
    if (!token) return;
    setScheduleLoading(true);
    try {
      await api.requestSchedule(token, { vehicleId, targetChargePercent: targetCharge });
      setShowScheduleForm(false);
      await load();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Schedule error");
    } finally {
      setScheduleLoading(false);
    }
  };

  const handleAddVehicle = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!token) return;
    try {
      await api.createVehicle(token, newVehicle);
      setShowVehicleForm(false);
      setNewVehicle({ name: "", model: "", batteryCapacityKwh: 60, currentChargePercent: 30, targetChargePercent: 80, maxCostCap: 5 });
      await load();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Add vehicle error");
    }
  };

  const handleDeleteVehicle = async (vehicleId: number) => {
    if (!token) return;
    await api.deleteVehicle(token, vehicleId);
    await load();
  };

  const handleCancelSchedule = async (scheduleId: number) => {
    if (!token) return;
    await api.cancelSchedule(token, scheduleId);
    await load();
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="border-b border-gray-200 bg-white px-6 py-4">
        <div className="mx-auto flex max-w-5xl items-center justify-between">
          <div className="flex items-center gap-2">
            <span className="text-2xl">⚡</span>
            <span className="text-lg font-semibold text-gray-900">EV Charge Scheduler</span>
          </div>
          <div className="flex items-center gap-4">
            <span className="text-sm text-gray-500">Hi, <strong>{username}</strong></span>
            <button
              onClick={() => { logout(); router.push("/"); }}
              className="text-sm text-gray-400 hover:text-gray-600"
            >
              Sign out
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-5xl space-y-8 px-6 py-8">
        {error && (
          <div className="rounded-lg bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-600">
            {error}
            <button onClick={() => setError(null)} className="ml-2 font-medium">✕</button>
          </div>
        )}

        {/* Rate Chart */}
        {rates.length > 0 && <RateChart rates={rates} />}

        {/* Vehicles */}
        <section>
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-base font-semibold text-gray-900">
              My Vehicles ({vehicles.length})
            </h2>
            <div className="flex gap-2">
              <button
                onClick={() => setShowVehicleForm(true)}
                className="rounded-lg border border-gray-200 px-3 py-1.5 text-sm text-gray-600 hover:bg-gray-50"
              >
                + Add Vehicle
              </button>
              {vehicles.length > 0 && (
                <button
                  onClick={() => setShowScheduleForm(true)}
                  className="rounded-lg bg-blue-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-blue-700"
                >
                  + Schedule Charge
                </button>
              )}
            </div>
          </div>

          {vehicles.length === 0 ? (
            <div className="rounded-2xl border-2 border-dashed border-gray-200 py-12 text-center text-sm text-gray-400">
              No vehicles yet — add one to get started
            </div>
          ) : (
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {vehicles.map((v) => (
                <VehicleCard
                  key={v.id}
                  vehicle={v}
                  onRequestSchedule={() => setShowScheduleForm(true)}
                  onDelete={handleDeleteVehicle}
                />
              ))}
            </div>
          )}
        </section>

        {/* Add Vehicle Form */}
        {showVehicleForm && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl">
              <h2 className="mb-4 text-lg font-semibold">Add Vehicle</h2>
              <form onSubmit={handleAddVehicle} className="flex flex-col gap-3">
                {[
                  { key: "name", label: "Name", type: "text" },
                  { key: "model", label: "Model", type: "text" },
                ].map(({ key, label, type }) => (
                  <input
                    key={key}
                    type={type}
                    placeholder={label}
                    value={newVehicle[key as keyof typeof newVehicle]}
                    onChange={(e) => setNewVehicle({ ...newVehicle, [key]: e.target.value })}
                    required
                    className="rounded-lg border border-gray-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                ))}
                {[
                  { key: "batteryCapacityKwh", label: "Battery (kWh)" },
                  { key: "currentChargePercent", label: "Current charge %" },
                  { key: "targetChargePercent", label: "Target charge %" },
                  { key: "maxCostCap", label: "Max cost ($)" },
                ].map(({ key, label }) => (
                  <label key={key} className="flex items-center justify-between text-sm">
                    <span className="text-gray-600">{label}</span>
                    <input
                      type="number"
                      value={newVehicle[key as keyof typeof newVehicle]}
                      onChange={(e) => setNewVehicle({ ...newVehicle, [key]: Number(e.target.value) })}
                      className="w-24 rounded-lg border border-gray-200 px-2 py-1 text-sm text-right focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                  </label>
                ))}
                <div className="flex gap-2 pt-2">
                  <button type="submit" className="flex-1 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700">
                    Add
                  </button>
                  <button type="button" onClick={() => setShowVehicleForm(false)} className="rounded-lg border border-gray-200 px-4 py-2 text-sm text-gray-500">
                    Cancel
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        {/* Schedule Form Modal */}
        {showScheduleForm && (
          <ScheduleForm
            vehicles={vehicles}
            onSubmit={handleRequestSchedule}
            onClose={() => setShowScheduleForm(false)}
            loading={scheduleLoading}
          />
        )}

        {/* Schedules Table */}
        <section>
          <h2 className="mb-4 text-base font-semibold text-gray-900">
            Charging Schedules ({schedules.length})
          </h2>
          {schedules.length === 0 ? (
            <div className="rounded-2xl border-2 border-dashed border-gray-200 py-8 text-center text-sm text-gray-400">
              No schedules yet — request a charge from a vehicle card
            </div>
          ) : (
            <div className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm">
              <table className="w-full text-sm">
                <thead className="border-b border-gray-100 bg-gray-50">
                  <tr>
                    {["Vehicle", "Start", "End", "Target", "Est. Cost", "Status", ""].map((h) => (
                      <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500">{h}</th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {schedules.map((s) => (
                    <tr key={s.id} className="border-t border-gray-50 hover:bg-gray-50">
                      <td className="px-4 py-3 font-medium text-gray-900">{s.vehicleName}</td>
                      <td className="px-4 py-3 text-gray-500">{new Date(s.scheduledStart).toLocaleString()}</td>
                      <td className="px-4 py-3 text-gray-500">{new Date(s.scheduledEnd).toLocaleString()}</td>
                      <td className="px-4 py-3">{s.targetChargePercent}%</td>
                      <td className="px-4 py-3">${s.estimatedCostUsd.toFixed(2)}</td>
                      <td className="px-4 py-3"><StatusBadge status={s.status} /></td>
                      <td className="px-4 py-3">
                        {s.status === "PENDING" && (
                          <button
                            onClick={() => handleCancelSchedule(s.id)}
                            className="text-xs text-red-400 hover:text-red-600"
                          >
                            Cancel
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}
