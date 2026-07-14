"use client";

import { useState } from "react";

interface ClockButtonProps {
  canClockIn: boolean;
  canClockOut: boolean;
  onClockIn: (comment?: string) => Promise<void>;
  onClockOut: (comment?: string) => Promise<void>;
}

export function ClockButton({
  canClockIn,
  canClockOut,
  onClockIn,
  onClockOut,
}: ClockButtonProps) {
  const [comment, setComment] = useState("");
  const [loading, setLoading] = useState(false);

  const handleClockIn = async () => {
    setLoading(true);
    try {
      await onClockIn(comment || undefined);
      setComment("");
    } finally {
      setLoading(false);
    }
  };

  const handleClockOut = async () => {
    setLoading(true);
    try {
      await onClockOut(comment || undefined);
      setComment("");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-3">
      <div className="flex gap-3">
        <button
          onClick={handleClockIn}
          disabled={!canClockIn || loading}
          className="px-6 py-3 bg-blue-600 text-white rounded-lg font-medium
            hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed
            transition-colors"
        >
          出勤
        </button>
        <button
          onClick={handleClockOut}
          disabled={!canClockOut || loading}
          className="px-6 py-3 bg-red-600 text-white rounded-lg font-medium
            hover:bg-red-700 disabled:bg-gray-300 disabled:cursor-not-allowed
            transition-colors"
        >
          退勤
        </button>
      </div>
      <input
        type="text"
        value={comment}
        onChange={(e) => setComment(e.target.value)}
        placeholder="コメント（任意）"
        maxLength={500}
        className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm
          focus:outline-none focus:ring-2 focus:ring-blue-500"
      />
    </div>
  );
}
