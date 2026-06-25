import type { Schedule } from "@/lib/api-client";

const STATUS_STYLES: Record<Schedule["status"], string> = {
  PENDING: "bg-yellow-100 text-yellow-700",
  OPTIMIZING: "bg-blue-100 text-blue-700",
  CONFIRMED: "bg-green-100 text-green-700",
  ACTIVE: "bg-emerald-100 text-emerald-700",
  COMPLETED: "bg-gray-100 text-gray-600",
  CANCELLED: "bg-red-100 text-red-500",
};

interface Props {
  status: Schedule["status"];
}

export function StatusBadge({ status }: Props) {
  return (
    <span className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${STATUS_STYLES[status]}`}>
      {status}
    </span>
  );
}
