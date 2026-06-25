const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

type RequestOptions = {
  method?: string;
  body?: unknown;
  token?: string | null;
};

async function request<T>(path: string, opts: RequestOptions = {}): Promise<T> {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
  };
  if (opts.token) {
    headers["Authorization"] = `Bearer ${opts.token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, {
    method: opts.method ?? "GET",
    headers,
    body: opts.body ? JSON.stringify(opts.body) : undefined,
  });

  if (!res.ok) {
    const text = await res.text().catch(() => res.statusText);
    throw new Error(`${res.status}: ${text}`);
  }

  return res.json() as Promise<T>;
}

export const api = {
  register: (data: { username: string; email: string; password: string }) =>
    request<{ token: string; username: string; userId: number }>("/api/auth/register", {
      method: "POST",
      body: data,
    }),

  login: (data: { username: string; password: string }) =>
    request<{ token: string; username: string; userId: number }>("/api/auth/login", {
      method: "POST",
      body: data,
    }),

  getVehicles: (token: string) =>
    request<Vehicle[]>("/api/vehicles", { token }),

  createVehicle: (token: string, data: CreateVehicleRequest) =>
    request<Vehicle>("/api/vehicles", { method: "POST", body: data, token }),

  deleteVehicle: (token: string, id: number) =>
    request<void>(`/api/vehicles/${id}`, { method: "DELETE", token }),

  getRates: () =>
    request<UtilityRate[]>("/api/rates"),

  getSchedules: (token: string) =>
    request<Schedule[]>("/api/schedules", { token }),

  getSchedulesByVehicle: (token: string, vehicleId: number) =>
    request<Schedule[]>(`/api/schedules/vehicle/${vehicleId}`, { token }),

  requestSchedule: (token: string, data: { vehicleId: number; targetChargePercent: number }) =>
    request<Schedule>("/api/schedules", { method: "POST", body: data, token }),

  cancelSchedule: (token: string, id: number) =>
    request<Schedule>(`/api/schedules/${id}`, { method: "DELETE", token }),
};

// ─── Types ────────────────────────────────────────────────────────────────────

export interface Vehicle {
  id: number;
  name: string;
  model: string;
  batteryCapacityKwh: number;
  currentChargePercent: number;
  targetChargePercent: number;
  maxCostCap: number;
}

export interface CreateVehicleRequest {
  name: string;
  model: string;
  batteryCapacityKwh: number;
  currentChargePercent: number;
  targetChargePercent: number;
  maxCostCap: number;
}

export interface UtilityRate {
  id: number;
  label: string;
  windowStart: string; // "HH:MM:SS"
  windowEnd: string;
  ratePerKwh: number;
}

export interface Schedule {
  id: number;
  vehicleId: number;
  vehicleName: string;
  scheduledStart: string;
  scheduledEnd: string;
  estimatedCostUsd: number;
  targetChargePercent: number;
  status: "PENDING" | "OPTIMIZING" | "CONFIRMED" | "ACTIVE" | "COMPLETED" | "CANCELLED";
  optimizerNote: string;
}
