"use client";

import { useEffect, useState } from "react";
import { Layout } from "@/components/Layout";
import { AttendanceTable } from "@/components/AttendanceTable";
import { MonthPicker } from "@/components/MonthPicker";
import { apiFetch, withBasePath } from "@/lib/api-client";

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

function formatMinutes(minutes: number): string {
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return `${h}:${String(m).padStart(2, "0")}`;
}

export default function HistoryPage() {
  const [yearMonth, setYearMonth] = useState(getCurrentYearMonth());
  const [data, setData] = useState<MonthlyHistoryResponse | null>(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const result = await apiFetch<MonthlyHistoryResponse>(
          `/attendance/history?yearMonth=${yearMonth}`
        );
        if (!cancelled) setData(result);
      } catch {
        // ignore
      }
    })();
    return () => { cancelled = true; };
  }, [yearMonth]);

  const handleExport = () => {
    const url = withBasePath(
      `/api/attendance/history/export?yearMonth=${yearMonth}`
    );
    window.open(url, "_blank");
  };

  return (
    <Layout>
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h2 className="text-xl font-bold text-gray-800">勤怠履歴</h2>
          <button
            onClick={handleExport}
            className="px-4 py-2 bg-green-600 text-white text-sm rounded-lg
              hover:bg-green-700 transition-colors"
          >
            CSV エクスポート
          </button>
        </div>

        <MonthPicker value={yearMonth} onChange={setYearMonth} />

        {data && (
          <>
            {/* サマリー */}
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
              <SummaryCard
                label="出勤日数"
                value={`${data.summary.workingDays} 日`}
              />
              <SummaryCard
                label="総勤務時間"
                value={formatMinutes(data.summary.totalWorkingMinutes)}
              />
              <SummaryCard
                label="残業時間"
                value={formatMinutes(data.summary.overtimeMinutes)}
              />
              <SummaryCard
                label="欠勤日数"
                value={`${data.summary.absentDays} 日`}
              />
            </div>

            {/* テーブル */}
            <AttendanceTable records={data.records} />
          </>
        )}
      </div>
    </Layout>
  );
}

function SummaryCard({ label, value }: { label: string; value: string }) {
  return (
    <div className="bg-white p-4 rounded-lg shadow">
      <p className="text-sm text-gray-500">{label}</p>
      <p className="text-xl font-bold text-gray-800">{value}</p>
    </div>
  );
}
