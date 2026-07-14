"use client";

import { useEffect, useState, useCallback } from "react";
import { Layout } from "@/components/Layout";
import { TimeDisplay } from "@/components/TimeDisplay";
import { ClockButton } from "@/components/ClockButton";
import { useAuth } from "@/lib/auth";
import { apiFetch } from "@/lib/api-client";

interface TimeRecordResponse {
  id: number;
  date: string;
  clockIn: string;
  clockOut: string | null;
  comment: string | null;
}

interface TodayAttendanceResponse {
  records: TimeRecordResponse[];
  canClockIn: boolean;
  canClockOut: boolean;
}

interface SubordinateToday {
  id: number;
  name: string;
  department: string;
  clockIn: string | null;
  clockOut: string | null;
  status: string;
}

interface SubordinatesTodayResponse {
  subordinates: SubordinateToday[];
}

export default function DashboardPage() {
  const { user } = useAuth();
  const [todayData, setTodayData] = useState<TodayAttendanceResponse | null>(
    null
  );
  const [subordinates, setSubordinates] =
    useState<SubordinatesTodayResponse | null>(null);

  const fetchToday = useCallback(async () => {
    try {
      const data = await apiFetch<TodayAttendanceResponse>("/attendance/today");
      setTodayData(data);
    } catch {
      // ignore on unauthenticated
    }
  }, []);

  useEffect(() => {
    if (!user) return;
    let cancelled = false;
    (async () => {
      const todayResult = await apiFetch<TodayAttendanceResponse>("/attendance/today").catch(() => null);
      if (!cancelled && todayResult) setTodayData(todayResult);
      if (user.isManager || user.role === "ADMIN") {
        const subResult = await apiFetch<SubordinatesTodayResponse>("/manager/subordinates/today").catch(() => null);
        if (!cancelled && subResult) setSubordinates(subResult);
      }
    })();
    return () => { cancelled = true; };
  }, [user]);

  const handleClockIn = async (comment?: string) => {
    await apiFetch<TimeRecordResponse>("/attendance/clock-in", {
      method: "POST",
      body: JSON.stringify({ comment: comment || null }),
    });
    await fetchToday();
  };

  const handleClockOut = async (comment?: string) => {
    await apiFetch<TimeRecordResponse>("/attendance/clock-out", {
      method: "POST",
      body: JSON.stringify({ comment: comment || null }),
    });
    await fetchToday();
  };

  const statusLabel = (status: string) => {
    const labels: Record<string, string> = {
      WORKING: "勤務中",
      NOT_CLOCKED_IN: "未出勤",
      LEFT: "退勤済",
    };
    return labels[status] || status;
  };

  return (
    <Layout>
      <div className="space-y-6">
        <h2 className="text-xl font-bold text-gray-800">ダッシュボード</h2>

        {/* 時刻 + 打刻セクション */}
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between mb-4">
            <TimeDisplay />
            <span className="text-sm text-gray-500">
              {new Date().toLocaleDateString("ja-JP", {
                year: "numeric",
                month: "long",
                day: "numeric",
                weekday: "long",
              })}
            </span>
          </div>
          {todayData && (
            <ClockButton
              canClockIn={todayData.canClockIn}
              canClockOut={todayData.canClockOut}
              onClockIn={handleClockIn}
              onClockOut={handleClockOut}
            />
          )}
        </div>

        {/* 本日の打刻記録 */}
        {todayData && todayData.records.length > 0 && (
          <div className="bg-white p-6 rounded-lg shadow">
            <h3 className="text-lg font-semibold text-gray-700 mb-3">
              本日の打刻記録
            </h3>
            <div className="space-y-2">
              {todayData.records.map((record) => (
                <div
                  key={record.id}
                  className="flex items-center gap-4 py-2 border-b border-gray-100 last:border-0"
                >
                  <span className="text-sm font-medium text-blue-600">
                    {new Date(record.clockIn).toLocaleTimeString("ja-JP", {
                      hour: "2-digit",
                      minute: "2-digit",
                    })}
                  </span>
                  <span className="text-gray-400">→</span>
                  <span className="text-sm font-medium text-red-600">
                    {record.clockOut
                      ? new Date(record.clockOut).toLocaleTimeString("ja-JP", {
                          hour: "2-digit",
                          minute: "2-digit",
                        })
                      : "勤務中"}
                  </span>
                  {record.comment && (
                    <span className="text-xs text-gray-500">
                      {record.comment}
                    </span>
                  )}
                </div>
              ))}
            </div>
          </div>
        )}

        {/* 部下の出勤状況（上長のみ） */}
        {subordinates && subordinates.subordinates.length > 0 && (
          <div className="bg-white p-6 rounded-lg shadow">
            <h3 className="text-lg font-semibold text-gray-700 mb-3">
              部下の出勤状況
            </h3>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-4 py-2 text-left text-xs font-medium text-gray-500">
                      氏名
                    </th>
                    <th className="px-4 py-2 text-left text-xs font-medium text-gray-500">
                      部署
                    </th>
                    <th className="px-4 py-2 text-left text-xs font-medium text-gray-500">
                      出勤
                    </th>
                    <th className="px-4 py-2 text-left text-xs font-medium text-gray-500">
                      退勤
                    </th>
                    <th className="px-4 py-2 text-left text-xs font-medium text-gray-500">
                      状態
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {subordinates.subordinates.map((sub) => (
                    <tr key={sub.id} className="hover:bg-gray-50">
                      <td className="px-4 py-2 text-sm">{sub.name}</td>
                      <td className="px-4 py-2 text-sm text-gray-600">
                        {sub.department}
                      </td>
                      <td className="px-4 py-2 text-sm">
                        {sub.clockIn || "-"}
                      </td>
                      <td className="px-4 py-2 text-sm">
                        {sub.clockOut || "-"}
                      </td>
                      <td className="px-4 py-2 text-sm">
                        <span
                          className={`inline-flex px-2 py-1 text-xs font-medium rounded-full ${
                            sub.status === "WORKING"
                              ? "bg-green-100 text-green-800"
                              : sub.status === "LEFT"
                                ? "bg-gray-100 text-gray-600"
                                : "bg-yellow-100 text-yellow-800"
                          }`}
                        >
                          {statusLabel(sub.status)}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>
    </Layout>
  );
}
