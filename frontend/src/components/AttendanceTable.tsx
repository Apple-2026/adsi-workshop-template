"use client";

interface DailyRecord {
  date: string;
  clockIn: string | null;
  clockOut: string | null;
  workingMinutes: number | null;
  overtimeMinutes: number | null;
  status: string;
}

interface AttendanceTableProps {
  records: DailyRecord[];
}

function formatMinutes(minutes: number | null): string {
  if (minutes === null || minutes === 0) return "-";
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return `${h}:${String(m).padStart(2, "0")}`;
}

function statusLabel(status: string): string {
  const labels: Record<string, string> = {
    NORMAL: "通常",
    CLOCK_OUT_MISSING: "退勤未打刻",
    LEAVE: "休暇",
    AM_HALF_LEAVE: "午前半休",
    PM_HALF_LEAVE: "午後半休",
    ABSENT: "欠勤",
    HOLIDAY: "休日",
  };
  return labels[status] || status;
}

export function AttendanceTable({ records }: AttendanceTableProps) {
  return (
    <div className="overflow-x-auto">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              日付
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              出勤
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              退勤
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              勤務時間
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              残業
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              ステータス
            </th>
          </tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-200">
          {records.map((record) => (
            <tr key={record.date} className="hover:bg-gray-50">
              <td className="px-4 py-3 text-sm text-gray-900">
                {record.date}
              </td>
              <td className="px-4 py-3 text-sm text-gray-600">
                {record.clockIn || "-"}
              </td>
              <td className="px-4 py-3 text-sm text-gray-600">
                {record.clockOut || "-"}
              </td>
              <td className="px-4 py-3 text-sm text-gray-600">
                {formatMinutes(record.workingMinutes)}
              </td>
              <td className="px-4 py-3 text-sm text-gray-600">
                {formatMinutes(record.overtimeMinutes)}
              </td>
              <td className="px-4 py-3 text-sm">
                <span
                  className={`inline-flex px-2 py-1 text-xs font-medium rounded-full ${
                    record.status === "NORMAL"
                      ? "bg-green-100 text-green-800"
                      : record.status === "CLOCK_OUT_MISSING"
                        ? "bg-yellow-100 text-yellow-800"
                        : record.status === "HOLIDAY"
                          ? "bg-gray-100 text-gray-600"
                          : "bg-blue-100 text-blue-800"
                  }`}
                >
                  {statusLabel(record.status)}
                </span>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
