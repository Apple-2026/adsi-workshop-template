"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { Layout } from "@/components/Layout";
import { RequestForm } from "@/components/RequestForm";
import { apiFetch } from "@/lib/api-client";

interface PaidLeaveBalance {
  fiscalYear: number;
  grantedDays: number;
  usedDays: number;
  remainingDays: number;
}

export default function NewRequestPage() {
  const router = useRouter();
  const [remainingDays, setRemainingDays] = useState<number | undefined>();

  useEffect(() => {
    apiFetch<PaidLeaveBalance>("/paid-leave/balance")
      .then((data) => setRemainingDays(data.remainingDays))
      .catch(() => {});
  }, []);

  const handleSubmit = async (data: {
    type: string;
    targetDate: string;
    correctedClockIn: string | null;
    correctedClockOut: string | null;
    leaveType: string | null;
    reason: string | null;
    originalRequestId: number | null;
  }) => {
    await apiFetch("/requests", {
      method: "POST",
      body: JSON.stringify(data),
    });
    router.push("/requests");
  };

  return (
    <Layout>
      <div className="max-w-2xl">
        <h2 className="text-xl font-semibold text-gray-800 mb-6">修正申請</h2>
        <RequestForm onSubmit={handleSubmit} remainingDays={remainingDays} />
      </div>
    </Layout>
  );
}
