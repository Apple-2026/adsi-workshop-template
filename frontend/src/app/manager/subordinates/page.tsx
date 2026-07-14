"use client";

import { useEffect, useState } from "react";
import { Layout } from "@/components/Layout";
import { AttendanceTable } from "@/components/AttendanceTable";
import { MonthPicker } from "@/components/MonthPicker";
import { apiFetch } from "@/lib/api-client";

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

interface DailyRecord {
  date: string;
  clockIn: string | null;
  clockOut: string | null;
  workingMinutes: number | null;
  overtimeMinutes: number | null;
  status: string;
}

interface MonthlySummaryBrief {
  workingDays: number;
  totalWorkingMinutes: number;
  overtimeMinutes: number;
  absentDays: number;
}

interface MonthlyHistoryResponse {
  yearMonth: string;
  records: DailyRecord[];
  summary: MonthlySummaryBrief;
}

function getCurrentYearMonth(): string {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, "0");
  return `${y}-${m}`;
}

export default function SubordinatesPage() {
  const [subordinates, setSubordinates] =
    useState<SubordinatesTodayResponse | null>(null);
  const [selectedEmployee, setSelectedEmployee] = useState<number | null>(null);
  const [yearMonth, setYearMonth] = useState(getCurrentYearMonth());
  const [history, setHistory] = useState<MonthlyHistoryResponse | null>(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const data = await apiFetch<SubordinatesTodayResponse>(
          "/manager/subordinates/today"
        );
        if (!cancelled) setSubordinates(data);
      } catch {
        // ignore
      }
    })();
    return () => { cancelled = true; };
  }, []);

  useEffect(() => {
    if (!selectedEmployee) return;
    let cancelled = false;
    (async () => {
      try {
        const data = await apiFetch<MonthlyHistoryResponse>(
          `/manager/subordinates/${selectedEmployee}/history?yearMonth=${yearMonth}`
        );
        if (!cancelled) setHistory(data);
      } catch {
        // ignore
      }
    })();
    return () => { cancelled = true; };
  }, [selectedEmployee, yearMonth]);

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
        <h2 className="text-xl font-bold text-gray-800">部下勤怠一覧</h2>

        {/* 本日の出勤状況 */}
        {subordinates && (
          <div className="bg-white p-6 rounded-lg shadow">
            <h3 className="text-lg font-semibold text-gray-700 mb-3">
              本日の出勤状況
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
                    <th className="px-4 py-2 text-left text-xs font-medium text-gray-500">
                      操作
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
                      <td className="px-4 py-2 text-sm">
                        <button
                          onClick={() => setSelectedEmployee(sub.id)}
                          className="text-blue-600 hover:underline text-xs"
                        >
                          履歴
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* 部下の月別勤怠 */}
        {selectedEmployee && (
          <div className="bg-white p-6 rounded-lg shadow">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-700">
                {subordinates?.subordinates.find(
                  (s) => s.id === selectedEmployee
                )?.name || ""}{" "}
                の勤怠履歴
              </h3>
              <button
                onClick={() => {
                  setSelectedEmployee(null);
                  setHistory(null);
                }}
                className="text-sm text-gray-500 hover:text-gray-700"
              >
                閉じる
              </button>
            </div>
            <MonthPicker value={yearMonth} onChange={setYearMonth} />
            {history && (
              <div className="mt-4">
                <AttendanceTable records={history.records} />
              </div>
            )}
          </div>
        )}
      </div>
    </Layout>
  );
}
