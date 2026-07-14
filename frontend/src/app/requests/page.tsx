"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { Layout } from "@/components/Layout";
import { StatusBadge } from "@/components/StatusBadge";
import { apiFetch } from "@/lib/api-client";

interface RequestItem {
  id: number;
  type: "ATTENDANCE_CORRECTION" | "LEAVE" | "LEAVE_MODIFICATION";
  status: "PENDING" | "APPROVED" | "REJECTED";
  targetDate: string;
  correctedClockIn: string | null;
  correctedClockOut: string | null;
  leaveType: "FULL_DAY" | "AM_HALF" | "PM_HALF" | null;
  reason: string | null;
  createdAt: string;
}

interface RequestListResponse {
  requests: RequestItem[];
}

const TYPE_LABELS = {
  ATTENDANCE_CORRECTION: "勤怠修正",
  LEAVE: "休暇申請",
  LEAVE_MODIFICATION: "休暇修正/キャンセル",
} as const;

export default function RequestsPage() {
  const [requests, setRequests] = useState<RequestItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState<string>("");

  useEffect(() => {
    let cancelled = false;
    async function load() {
      try {
        const params = filter ? `?status=${filter}` : "";
        const data = await apiFetch<RequestListResponse>(`/requests${params}`);
        if (!cancelled) setRequests(data.requests);
      } catch {
        if (!cancelled) setRequests([]);
      } finally {
        if (!cancelled) setLoading(false);
      }
    }
    load();
    return () => { cancelled = true; };
  }, [filter]);

  return (
    <Layout>
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-xl font-semibold text-gray-800">申請一覧</h2>
          <Link
            href="/requests/new"
            className="bg-blue-600 text-white px-4 py-2 rounded-md text-sm hover:bg-blue-700"
          >
            新規申請
          </Link>
        </div>

        <div className="flex gap-2">
          {["", "PENDING", "APPROVED", "REJECTED"].map((s) => (
            <button
              key={s}
              onClick={() => setFilter(s)}
              className={`px-3 py-1 rounded text-sm ${
                filter === s
                  ? "bg-blue-600 text-white"
                  : "bg-gray-200 text-gray-700 hover:bg-gray-300"
              }`}
            >
              {s === "" ? "すべて" : s === "PENDING" ? "承認待ち" : s === "APPROVED" ? "承認済み" : "差し戻し"}
            </button>
          ))}
        </div>

        {loading ? (
          <p className="text-gray-500">読み込み中...</p>
        ) : requests.length === 0 ? (
          <p className="text-gray-500">申請がありません</p>
        ) : (
          <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">ID</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">種別</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">対象日</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">ステータス</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">申請日</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-200">
                {requests.map((req) => (
                  <tr key={req.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 text-sm text-gray-900">{req.id}</td>
                    <td className="px-4 py-3 text-sm text-gray-900">{TYPE_LABELS[req.type]}</td>
                    <td className="px-4 py-3 text-sm text-gray-900">{req.targetDate}</td>
                    <td className="px-4 py-3"><StatusBadge status={req.status} /></td>
                    <td className="px-4 py-3 text-sm text-gray-500">
                      {new Date(req.createdAt).toLocaleDateString("ja-JP")}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </Layout>
  );
}
