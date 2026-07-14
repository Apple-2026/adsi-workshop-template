"use client";

import { useState, useEffect, useCallback } from "react";
import { Layout } from "@/components/Layout";
import { apiFetch, ApiClientError } from "@/lib/api-client";

interface Manager {
  id: number;
  name: string;
}

interface Department {
  id: number;
  name: string;
  manager: Manager | null;
  employeeCount: number;
}

interface Employee {
  id: number;
  name: string;
  isManager: boolean;
}

export default function DepartmentsPage() {
  const [departments, setDepartments] = useState<Department[]>([]);
  const [managers, setManagers] = useState<Employee[]>([]);
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [error, setError] = useState("");

  const [form, setForm] = useState({ name: "", managerId: null as number | null });

  const fetchDepartments = useCallback(async () => {
    try {
      const data = await apiFetch<Department[]>("/admin/departments");
      setDepartments(data);
    } catch {
      setDepartments([]);
    }
  }, []);

  const fetchManagers = useCallback(async () => {
    try {
      const data = await apiFetch<Employee[]>("/admin/employees");
      setManagers(data.filter((e) => e.isManager));
    } catch {
      setManagers([]);
    }
  }, []);

  useEffect(() => {
    fetchDepartments();
    fetchManagers();
  }, [fetchDepartments, fetchManagers]);

  function openCreate() {
    setEditingId(null);
    setForm({ name: "", managerId: null });
    setError("");
    setShowModal(true);
  }

  function openEdit(dept: Department) {
    setEditingId(dept.id);
    setForm({ name: dept.name, managerId: dept.manager?.id ?? null });
    setError("");
    setShowModal(true);
  }

  async function handleSubmit() {
    setError("");
    try {
      if (editingId) {
        await apiFetch(`/admin/departments/${editingId}`, {
          method: "PUT",
          body: JSON.stringify(form),
        });
      } else {
        await apiFetch("/admin/departments", {
          method: "POST",
          body: JSON.stringify(form),
        });
      }
      setShowModal(false);
      fetchDepartments();
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.body.message);
      }
    }
  }

  async function handleDelete(id: number) {
    if (!confirm("この部署を削除しますか？")) return;
    try {
      await apiFetch(`/admin/departments/${id}`, { method: "DELETE" });
      fetchDepartments();
    } catch (err) {
      if (err instanceof ApiClientError) {
        alert(err.body.message);
      }
    }
  }

  return (
    <Layout>
      <div className="space-y-4">
        <div className="flex justify-between items-center">
          <h2 className="text-xl font-bold text-gray-800">部署管理</h2>
          <button
            onClick={openCreate}
            className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 text-sm"
          >
            + 部署登録
          </button>
        </div>

        <table className="w-full bg-white rounded shadow text-sm">
          <thead className="bg-gray-50 border-b">
            <tr>
              <th className="px-4 py-3 text-left">部署名</th>
              <th className="px-4 py-3 text-left">上長</th>
              <th className="px-4 py-3 text-left">社員数</th>
              <th className="px-4 py-3 text-left">操作</th>
            </tr>
          </thead>
          <tbody>
            {departments.map((dept) => (
              <tr key={dept.id} className="border-b last:border-0">
                <td className="px-4 py-3">{dept.name}</td>
                <td className="px-4 py-3">{dept.manager?.name || "未設定"}</td>
                <td className="px-4 py-3">{dept.employeeCount}</td>
                <td className="px-4 py-3 space-x-2">
                  <button onClick={() => openEdit(dept)} className="text-blue-600 hover:underline">編集</button>
                  <button onClick={() => handleDelete(dept.id)} className="text-red-600 hover:underline">削除</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-4">
            <h3 className="text-lg font-bold">{editingId ? "部署編集" : "部署登録"}</h3>

            <div>
              <label className="block text-sm font-medium mb-1">部署名</label>
              <input
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                className="w-full px-3 py-2 border rounded"
              />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">上長</label>
              <select
                value={form.managerId ?? ""}
                onChange={(e) => setForm({ ...form, managerId: e.target.value ? Number(e.target.value) : null })}
                className="w-full px-3 py-2 border rounded"
              >
                <option value="">未設定</option>
                {managers.map((m) => (
                  <option key={m.id} value={m.id}>{m.name}</option>
                ))}
              </select>
            </div>

            {error && <p className="text-sm text-red-600">{error}</p>}

            <div className="flex justify-end gap-2">
              <button onClick={() => setShowModal(false)} className="px-4 py-2 border rounded text-sm">
                キャンセル
              </button>
              <button onClick={handleSubmit} className="px-4 py-2 bg-blue-600 text-white rounded text-sm">
                保存
              </button>
            </div>
          </div>
        </div>
      )}
    </Layout>
  );
}
