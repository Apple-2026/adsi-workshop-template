"use client";

import { StatusBadge } from "./StatusBadge";

interface ApprovalRequest {
  id: number;
  employee: { id: number; name: string };
  type: "ATTENDANCE_CORRECTION" | "LEAVE" | "LEAVE_MODIFICATION";
  status: "PENDING" | "APPROVED" | "REJECTED";
  targetDate: string;
  correctedClockIn: string | null;
  correctedClockOut: string | null;
  leaveType: "FULL_DAY" | "AM_HALF" | "PM_HALF" | null;
  reason: string | null;
  createdAt: string;
}

interface ApprovalCardProps {
  request: ApprovalRequest;
  onApprove: (id: number) => Promise<void>;
  onReject: (id: number) => Promise<void>;
}

const TYPE_LABELS = {
  ATTENDANCE_CORRECTION: "勤怠修正",
  LEAVE: "休暇申請",
  LEAVE_MODIFICATION: "休暇修正/キャンセル",
} as const;

const LEAVE_TYPE_LABELS = {
  FULL_DAY: "全日",
  AM_HALF: "午前半休",
  PM_HALF: "午後半休",
} as const;

export function ApprovalCard({ request, onApprove, onReject }: ApprovalCardProps) {
  return (
    <div className="bg-white border border-gray-200 rounded-lg p-4 shadow-sm">
      <div className="flex items-center justify-between mb-3">
        <div className="flex items-center gap-2">
          <span className="font-medium text-gray-900">{request.employee.name}</span>
          <StatusBadge status={request.status} />
        </div>
        <span className="text-xs text-gray-500">
          {new Date(request.createdAt).toLocaleDateString("ja-JP")}
        </span>
      </div>

      <div className="space-y-1 text-sm text-gray-600 mb-4">
        <p>種別: {TYPE_LABELS[request.type]}</p>
        <p>対象日: {request.targetDate}</p>
        {request.type === "ATTENDANCE_CORRECTION" && (
          <p>
            修正時刻: {request.correctedClockIn || "--:--"} 〜 {request.correctedClockOut || "--:--"}
          </p>
        )}
        {request.leaveType && (
          <p>休暇種別: {LEAVE_TYPE_LABELS[request.leaveType]}</p>
        )}
        {request.reason && <p>理由: {request.reason}</p>}
      </div>

      {request.status === "PENDING" && (
        <div className="flex gap-2">
          <button
            onClick={() => onApprove(request.id)}
            className="flex-1 bg-green-600 text-white py-1.5 px-3 rounded text-sm hover:bg-green-700"
          >
            承認
          </button>
          <button
            onClick={() => onReject(request.id)}
            className="flex-1 bg-red-600 text-white py-1.5 px-3 rounded text-sm hover:bg-red-700"
          >
            差し戻し
          </button>
        </div>
      )}
    </div>
  );
}
