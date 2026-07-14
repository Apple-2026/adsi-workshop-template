"use client";

import { useState, useEffect, useCallback } from "react";
import { Layout } from "@/components/Layout";
import { apiFetch, ApiClientError } from "@/lib/api-client";

interface DepartmentInfo {
  id: number;
  name: string;
  isPrimary: boolean;
}

interface Employee {
  id: number;
  name: string;
  email: string;
  role: "EMPLOYEE" | "MANAGER" | "ADMIN";
  isManager: boolean;
  active: boolean;
  departments: DepartmentInfo[];
}

interface Department {
  id: number;
  name: string;
}

export default function EmployeesPage() {
  const [employees, setEmployees] = useState<Employee[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [error, setError] = useState("");

  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    role: "EMPLOYEE" as "EMPLOYEE" | "MANAGER" | "ADMIN",
    isManager: false,
    departments: [] as { departmentId: number; isPrimary: boolean }[],
  });

  const fetchEmployees = useCallback(async () => {
    try {
      const data = await apiFetch<Employee[]>("/admin/employees?includeInactive=true");
      setEmployees(data);
    } catch {
      setEmployees([]);
    }
  }, []);

  const fetchDepartments = useCallback(async () => {
    try {
      const data = await apiFetch<Department[]>("/admin/departments");
      setDepartments(data);
    } catch {
      setDepartments([]);
    }
  }, []);

  useEffect(() => {
    fetchEmployees();
    fetchDepartments();
  }, [fetchEmployees, fetchDepartments]);

  function openCreate() {
    setEditingId(null);
    setForm({ name: "", email: "", password: "", role: "EMPLOYEE", isManager: false, departments: [] });
    setError("");
    setShowModal(true);
  }

  function openEdit(emp: Employee) {
    setEditingId(emp.id);
    setForm({
      name: emp.name,
      email: emp.email,
      password: "",
      role: emp.role,
      isManager: emp.isManager,
      departments: emp.departments.map((d) => ({ departmentId: d.id, isPrimary: d.isPrimary })),
    });
    setError("");
    setShowModal(true);
  }

  async function handleSubmit() {
    setError("");
    try {
      if (editingId) {
        await apiFetch(`/admin/employees/${editingId}`, {
          method: "PUT",
          body: JSON.stringify({
            name: form.name,
            email: form.email,
            role: form.role,
            isManager: form.isManager,
            departments: form.departments,
          }),
        });
      } else {
        await apiFetch("/admin/employees", {
          method: "POST",
          body: JSON.stringify(form),
        });
      }
      setShowModal(false);
      fetchEmployees();
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.body.message);
      }
    }
  }

  async function handleDeactivate(id: number) {
    if (!confirm("この社員を退職処理しますか？")) return;
    await apiFetch(`/admin/employees/${id}`, { method: "DELETE" });
    fetchEmployees();
  }

  return (
    <Layout>
      <div className="space-y-4">
        <div className="flex justify-between items-center">
          <h2 className="text-xl font-bold text-gray-800">社員管理</h2>
          <button
            onClick={openCreate}
            className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 text-sm"
          >
            + 社員登録
          </button>
        </div>

        <table className="w-full bg-white rounded shadow text-sm">
          <thead className="bg-gray-50 border-b">
            <tr>
              <th className="px-4 py-3 text-left">氏名</th>
              <th className="px-4 py-3 text-left">メール</th>
              <th className="px-4 py-3 text-left">部署</th>
              <th className="px-4 py-3 text-left">ロール</th>
              <th className="px-4 py-3 text-left">状態</th>
              <th className="px-4 py-3 text-left">操作</th>
            </tr>
          </thead>
          <tbody>
            {employees.map((emp) => (
              <tr key={emp.id} className="border-b last:border-0">
                <td className="px-4 py-3">{emp.name}</td>
                <td className="px-4 py-3">{emp.email}</td>
                <td className="px-4 py-3">
                  {emp.departments.find((d) => d.isPrimary)?.name || "-"}
                </td>
                <td className="px-4 py-3">{emp.role}</td>
                <td className="px-4 py-3">
                  <span className={`px-2 py-1 rounded text-xs ${emp.active ? "bg-green-100 text-green-800" : "bg-red-100 text-red-800"}`}>
                    {emp.active ? "在籍" : "退職"}
                  </span>
                </td>
                <td className="px-4 py-3 space-x-2">
                  <button onClick={() => openEdit(emp)} className="text-blue-600 hover:underline">編集</button>
                  {emp.active && (
                    <button onClick={() => handleDeactivate(emp.id)} className="text-red-600 hover:underline">退職</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-4">
            <h3 className="text-lg font-bold">{editingId ? "社員編集" : "社員登録"}</h3>

            <div>
              <label className="block text-sm font-medium mb-1">氏名</label>
              <input
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                className="w-full px-3 py-2 border rounded"
              />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">メールアドレス</label>
              <input
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                className="w-full px-3 py-2 border rounded"
              />
            </div>
            {!editingId && (
              <div>
                <label className="block text-sm font-medium mb-1">パスワード</label>
                <input
                  type="password"
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })}
                  className="w-full px-3 py-2 border rounded"
                />
              </div>
            )}
            <div>
              <label className="block text-sm font-medium mb-1">ロール</label>
              <select
                value={form.role}
                onChange={(e) => setForm({ ...form, role: e.target.value as "EMPLOYEE" | "MANAGER" | "ADMIN" })}
                className="w-full px-3 py-2 border rounded"
              >
                <option value="EMPLOYEE">一般社員</option>
                <option value="MANAGER">上長</option>
                <option value="ADMIN">管理者</option>
              </select>
            </div>
            <div className="flex items-center gap-2">
              <input
                type="checkbox"
                id="isManager"
                checked={form.isManager}
                onChange={(e) => setForm({ ...form, isManager: e.target.checked })}
              />
              <label htmlFor="isManager" className="text-sm">上長として設定する</label>
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">所属部署</label>
              {departments.map((dept) => {
                const assigned = form.departments.find((d) => d.departmentId === dept.id);
                return (
                  <div key={dept.id} className="flex items-center gap-2 mb-1">
                    <input
                      type="checkbox"
                      checked={!!assigned}
                      onChange={(e) => {
                        if (e.target.checked) {
                          setForm({
                            ...form,
                            departments: [...form.departments, { departmentId: dept.id, isPrimary: form.departments.length === 0 }],
                          });
                        } else {
                          setForm({
                            ...form,
                            departments: form.departments.filter((d) => d.departmentId !== dept.id),
                          });
                        }
                      }}
                    />
                    <span className="text-sm">{dept.name}</span>
                    {assigned && (
                      <label className="text-xs text-gray-500 flex items-center gap-1">
                        <input
                          type="radio"
                          name="primaryDept"
                          checked={assigned.isPrimary}
                          onChange={() => {
                            setForm({
                              ...form,
                              departments: form.departments.map((d) => ({
                                ...d,
                                isPrimary: d.departmentId === dept.id,
                              })),
                            });
                          }}
                        />
                        主務
                      </label>
                    )}
                  </div>
                );
              })}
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
