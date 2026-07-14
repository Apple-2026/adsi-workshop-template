"use client";

import { useEffect, useState } from "react";
import { Layout } from "@/components/Layout";
import { ApprovalCard } from "@/components/ApprovalCard";
import { apiFetch } from "@/lib/api-client";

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

interface ApprovalListResponse {
  requests: ApprovalRequest[];
}

export default function ApprovalsPage() {
  const [requests, setRequests] = useState<ApprovalRequest[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    async function load() {
      try {
        const data = await apiFetch<ApprovalListResponse>("/approvals/pending");
        if (!cancelled) setRequests(data.requests);
      } catch {
        if (!cancelled) setRequests([]);
      } finally {
        if (!cancelled) setLoading(false);
      }
    }
    load();
    return () => { cancelled = true; };
  }, []);

  const handleApprove = async (id: number) => {
    await apiFetch(`/approvals/${id}/approve`, { method: "POST" });
    setRequests((prev) => prev.filter((r) => r.id !== id));
  };

  const handleReject = async (id: number) => {
    await apiFetch(`/approvals/${id}/reject`, { method: "POST" });
    setRequests((prev) => prev.filter((r) => r.id !== id));
  };

  return (
    <Layout>
      <div className="space-y-4">
        <h2 className="text-xl font-semibold text-gray-800">承認待ち一覧</h2>

        {loading ? (
          <p className="text-gray-500">読み込み中...</p>
        ) : requests.length === 0 ? (
          <p className="text-gray-500">未処理の申請はありません</p>
        ) : (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {requests.map((req) => (
              <ApprovalCard
                key={req.id}
                request={req}
                onApprove={handleApprove}
                onReject={handleReject}
              />
            ))}
          </div>
        )}
      </div>
    </Layout>
  );
}
