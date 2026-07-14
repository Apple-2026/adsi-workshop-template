"use client";

import { useState } from "react";

type RequestType = "ATTENDANCE_CORRECTION" | "LEAVE" | "LEAVE_MODIFICATION";
type LeaveType = "FULL_DAY" | "AM_HALF" | "PM_HALF";

interface RequestFormData {
  type: RequestType;
  targetDate: string;
  correctedClockIn: string | null;
  correctedClockOut: string | null;
  leaveType: LeaveType | null;
  reason: string | null;
  originalRequestId: number | null;
}

interface RequestFormProps {
  onSubmit: (data: RequestFormData) => Promise<void>;
  remainingDays?: number;
}

export function RequestForm({ onSubmit, remainingDays }: RequestFormProps) {
  const [type, setType] = useState<RequestType>("ATTENDANCE_CORRECTION");
  const [targetDate, setTargetDate] = useState("");
  const [correctedClockIn, setCorrectedClockIn] = useState("");
  const [correctedClockOut, setCorrectedClockOut] = useState("");
  const [leaveType, setLeaveType] = useState<LeaveType>("FULL_DAY");
  const [reason, setReason] = useState("");
  const [originalRequestId, setOriginalRequestId] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);

    try {
      await onSubmit({
        type,
        targetDate,
        correctedClockIn: type === "ATTENDANCE_CORRECTION" ? correctedClockIn || null : null,
        correctedClockOut: type === "ATTENDANCE_CORRECTION" ? correctedClockOut || null : null,
        leaveType: type !== "ATTENDANCE_CORRECTION" ? leaveType : null,
        reason: reason || null,
        originalRequestId: type === "LEAVE_MODIFICATION" && originalRequestId
          ? Number(originalRequestId) : null,
      });
    } catch (err) {
      setError(err instanceof Error ? err.message : "エラーが発生しました");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-6 max-w-lg">
      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
          {error}
        </div>
      )}

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">申請種別</label>
        <select
          value={type}
          onChange={(e) => setType(e.target.value as RequestType)}
          className="w-full border border-gray-300 rounded-md px-3 py-2"
        >
          <option value="ATTENDANCE_CORRECTION">勤怠修正</option>
          <option value="LEAVE">休暇申請</option>
          <option value="LEAVE_MODIFICATION">休暇修正/キャンセル</option>
        </select>
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">対象日</label>
        <input
          type="date"
          value={targetDate}
          onChange={(e) => setTargetDate(e.target.value)}
          required
          className="w-full border border-gray-300 rounded-md px-3 py-2"
        />
      </div>

      {type === "ATTENDANCE_CORRECTION" && (
        <>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">修正出勤時刻</label>
              <input
                type="time"
                value={correctedClockIn}
                onChange={(e) => setCorrectedClockIn(e.target.value)}
                className="w-full border border-gray-300 rounded-md px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">修正退勤時刻</label>
              <input
                type="time"
                value={correctedClockOut}
                onChange={(e) => setCorrectedClockOut(e.target.value)}
                className="w-full border border-gray-300 rounded-md px-3 py-2"
              />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              修正理由 <span className="text-red-500">*</span>
            </label>
            <textarea
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              required
              rows={3}
              className="w-full border border-gray-300 rounded-md px-3 py-2"
              placeholder="修正理由を入力してください"
            />
          </div>
        </>
      )}

      {(type === "LEAVE" || type === "LEAVE_MODIFICATION") && (
        <>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">休暇種別</label>
            <select
              value={leaveType}
              onChange={(e) => setLeaveType(e.target.value as LeaveType)}
              className="w-full border border-gray-300 rounded-md px-3 py-2"
            >
              <option value="FULL_DAY">全日休</option>
              <option value="AM_HALF">午前半休</option>
              <option value="PM_HALF">午後半休</option>
            </select>
          </div>
          {remainingDays !== undefined && (
            <p className="text-sm text-gray-600">
              有休残日数: <span className="font-semibold">{remainingDays}</span> 日
            </p>
          )}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">理由</label>
            <textarea
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              rows={3}
              className="w-full border border-gray-300 rounded-md px-3 py-2"
              placeholder="理由（任意）"
            />
          </div>
        </>
      )}

      {type === "LEAVE_MODIFICATION" && (
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            元申請ID <span className="text-red-500">*</span>
          </label>
          <input
            type="number"
            value={originalRequestId}
            onChange={(e) => setOriginalRequestId(e.target.value)}
            required
            className="w-full border border-gray-300 rounded-md px-3 py-2"
            placeholder="修正/キャンセル対象の申請ID"
          />
        </div>
      )}

      <button
        type="submit"
        disabled={submitting}
        className="w-full bg-blue-600 text-white py-2 px-4 rounded-md hover:bg-blue-700 disabled:opacity-50"
      >
        {submitting ? "送信中..." : "申請する"}
      </button>
    </form>
  );
}
