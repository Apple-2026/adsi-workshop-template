"use client";

import { useEffect, useState } from "react";

export function TimeDisplay() {
  const [time, setTime] = useState<string>("");

  useEffect(() => {
    const update = () => {
      setTime(new Date().toLocaleTimeString("ja-JP", { hour12: false }));
    };
    update();
    const interval = setInterval(update, 1000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="text-4xl font-mono font-bold text-gray-800">{time}</div>
  );
}
