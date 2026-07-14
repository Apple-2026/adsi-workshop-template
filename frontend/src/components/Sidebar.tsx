"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useAuth } from "@/lib/auth";

interface MenuItem {
  href: string;
  label: string;
}

export function Sidebar() {
  const { user } = useAuth();
  const pathname = usePathname();

  const commonMenu: MenuItem[] = [
    { href: "/", label: "ダッシュボード" },
    { href: "/history", label: "勤怠履歴" },
    { href: "/requests", label: "修正申請" },
  ];

  const managerMenu: MenuItem[] = [
    { href: "/manager/approvals", label: "承認" },
    { href: "/manager/subordinates", label: "部下勤怠一覧" },
  ];

  const adminMenu: MenuItem[] = [
    { href: "/admin/employees", label: "社員管理" },
    { href: "/admin/departments", label: "部署管理" },
    { href: "/admin/monthly-summary", label: "月次集計" },
  ];

  const showManagerMenu = user?.isManager || user?.role === "ADMIN";
  const showAdminMenu = user?.role === "ADMIN";

  return (
    <aside className="w-60 bg-gray-800 text-white min-h-screen p-4">
      <nav className="space-y-6">
        <MenuSection title="メニュー" items={commonMenu} currentPath={pathname} />
        {showManagerMenu && (
          <MenuSection title="上長メニュー" items={managerMenu} currentPath={pathname} />
        )}
        {showAdminMenu && (
          <MenuSection title="管理" items={adminMenu} currentPath={pathname} />
        )}
      </nav>
    </aside>
  );
}

function MenuSection({
  title,
  items,
  currentPath,
}: {
  title: string;
  items: MenuItem[];
  currentPath: string;
}) {
  return (
    <div>
      <h3 className="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">
        {title}
      </h3>
      <ul className="space-y-1">
        {items.map((item) => {
          const isActive = currentPath === item.href ||
            (item.href !== "/" && currentPath.startsWith(item.href));
          return (
            <li key={item.href}>
              <Link
                href={item.href}
                className={`block px-3 py-2 rounded text-sm ${
                  isActive
                    ? "bg-gray-700 text-white font-medium"
                    : "text-gray-300 hover:bg-gray-700 hover:text-white"
                }`}
              >
                {item.label}
              </Link>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
