"use client";

interface MonthPickerProps {
  value: string;
  onChange: (yearMonth: string) => void;
}

export function MonthPicker({ value, onChange }: MonthPickerProps) {
  const handlePrev = () => {
    const [year, month] = value.split("-").map(Number);
    const date = new Date(year, month - 2, 1);
    onChange(formatYearMonth(date));
  };

  const handleNext = () => {
    const [year, month] = value.split("-").map(Number);
    const date = new Date(year, month, 1);
    onChange(formatYearMonth(date));
  };

  return (
    <div className="flex items-center gap-3">
      <button
        onClick={handlePrev}
        className="px-3 py-1 text-sm border border-gray-300 rounded hover:bg-gray-100"
      >
        &lt;
      </button>
      <span className="text-lg font-medium text-gray-800">{value}</span>
      <button
        onClick={handleNext}
        className="px-3 py-1 text-sm border border-gray-300 rounded hover:bg-gray-100"
      >
        &gt;
      </button>
    </div>
  );
}

function formatYearMonth(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  return `${y}-${m}`;
}
