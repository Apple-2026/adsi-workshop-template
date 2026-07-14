"use client";

interface StatusBadgeProps {
  status: "PENDING" | "APPROVED" | "REJECTED";
}

const STATUS_CONFIG = {
  PENDING: { label: "承認待ち", className: "bg-yellow-100 text-yellow-800" },
  APPROVED: { label: "承認済み", className: "bg-green-100 text-green-800" },
  REJECTED: { label: "差し戻し", className: "bg-red-100 text-red-800" },
} as const;

export function StatusBadge({ status }: StatusBadgeProps) {
  const config = STATUS_CONFIG[status];
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${config.className}`}>
      {config.label}
    </span>
  );
}
