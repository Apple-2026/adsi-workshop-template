# API 設計

> **正式な契約定義**: `docs/design/openapi.yaml`（OpenAPI 3.0.3）
> Frontend はこの YAML からモック生成・型生成が可能。

## 共通仕様

- ベース URL: `/api`
- レスポンス形式: JSON
- 認証: セッションベース（簡易実装）
- エラーレスポンス:

```json
{
  "error": "ERROR_CODE",
  "message": "ユーザー向けメッセージ",
  "details": [{"field": "email", "message": "必須です"}]
}
```

---

## 認証 API

### POST /api/auth/login

ログイン

**Request:**
```json
{
  "email": "tanaka@example.com",
  "password": "password123"
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "田中太郎",
  "email": "tanaka@example.com",
  "role": "EMPLOYEE",
  "isManager": false,
  "primaryDepartment": {
    "id": 1,
    "name": "開発部"
  }
}
```

**Error:** `401 Unauthorized`
```json
{"error": "AUTHENTICATION_FAILED", "message": "メールアドレスまたはパスワードが正しくありません"}
```

### POST /api/auth/logout

ログアウト

**Response:** `204 No Content`

### GET /api/auth/me

現在のログインユーザー情報

**Response:** `200 OK`（login と同じ形式）

---

## 打刻 API

### POST /api/attendance/clock-in

出勤打刻

**Request:**
```json
{
  "comment": "遅刻：電車遅延のため"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "date": "2026-07-14",
  "clockIn": "2026-07-14T09:05:00",
  "clockOut": null,
  "comment": "遅刻：電車遅延のため"
}
```

**Error:** `409 Conflict` — 出勤済み（未退勤レコードあり）の場合はエラー *ではなく*、新規レコード不可。退勤が先。

### POST /api/attendance/clock-out

退勤打刻

**Request:**
```json
{
  "comment": ""
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "date": "2026-07-14",
  "clockIn": "2026-07-14T09:05:00",
  "clockOut": "2026-07-14T18:30:00",
  "comment": "遅刻：電車遅延のため"
}
```

**Error:** `409 Conflict` — 出勤打刻がない

### GET /api/attendance/today

本日の打刻記録一覧

**Response:** `200 OK`
```json
{
  "records": [
    {
      "id": 1,
      "clockIn": "2026-07-14T09:05:00",
      "clockOut": "2026-07-14T12:00:00",
      "comment": ""
    },
    {
      "id": 2,
      "clockIn": "2026-07-14T13:00:00",
      "clockOut": null,
      "comment": ""
    }
  ],
  "canClockIn": false,
  "canClockOut": true
}
```

---

## 勤怠履歴 API

### GET /api/attendance/history?yearMonth=2026-07

月別勤怠一覧

**Response:** `200 OK`
```json
{
  "yearMonth": "2026-07",
  "records": [
    {
      "date": "2026-07-01",
      "clockIn": "09:00",
      "clockOut": "18:30",
      "workingMinutes": 450,
      "overtimeMinutes": 30,
      "status": "NORMAL"
    },
    {
      "date": "2026-07-02",
      "clockIn": "09:00",
      "clockOut": null,
      "workingMinutes": null,
      "overtimeMinutes": null,
      "status": "CLOCK_OUT_MISSING"
    }
  ],
  "summary": {
    "workingDays": 15,
    "totalWorkingMinutes": 6750,
    "overtimeMinutes": 300,
    "absentDays": 1
  }
}
```

### GET /api/attendance/history/export?yearMonth=2026-07

CSV エクスポート

**Response:** `200 OK` (Content-Type: text/csv)

---

## 申請 API

### POST /api/requests

申請作成

**Request (勤怠修正):**
```json
{
  "type": "ATTENDANCE_CORRECTION",
  "targetDate": "2026-07-10",
  "correctedClockIn": "09:00",
  "correctedClockOut": "18:00",
  "reason": "打刻忘れのため"
}
```

**Request (休暇):**
```json
{
  "type": "LEAVE",
  "targetDate": "2026-07-20",
  "leaveType": "FULL_DAY"
}
```

**Request (休暇修正/キャンセル):**
```json
{
  "type": "LEAVE_MODIFICATION",
  "targetDate": "2026-07-21",
  "leaveType": "AM_HALF",
  "originalRequestId": 5,
  "reason": "日程変更のため"
}
```

**Response:** `201 Created`
```json
{
  "id": 10,
  "type": "ATTENDANCE_CORRECTION",
  "status": "PENDING",
  "targetDate": "2026-07-10",
  "createdAt": "2026-07-14T10:30:00"
}
```

**Error:**
- `400 Bad Request` — バリデーションエラー
- `409 Conflict` — 月次確定済みで修正不可 / 有休残日数不足

### GET /api/requests?status=PENDING

自分の申請一覧（フィルタ任意）

**Response:** `200 OK`
```json
{
  "requests": [
    {
      "id": 10,
      "type": "ATTENDANCE_CORRECTION",
      "status": "PENDING",
      "targetDate": "2026-07-10",
      "reason": "打刻忘れのため",
      "createdAt": "2026-07-14T10:30:00"
    }
  ]
}
```

---

## 承認 API（上長）

### GET /api/approvals/pending

未処理申請一覧

**Response:** `200 OK`
```json
{
  "requests": [
    {
      "id": 10,
      "employee": {"id": 3, "name": "鈴木花子"},
      "type": "ATTENDANCE_CORRECTION",
      "targetDate": "2026-07-10",
      "correctedClockIn": "09:00",
      "correctedClockOut": "18:00",
      "reason": "打刻忘れのため",
      "createdAt": "2026-07-14T10:30:00"
    }
  ]
}
```

### POST /api/approvals/{requestId}/approve

承認

**Response:** `200 OK`

### POST /api/approvals/{requestId}/reject

差し戻し

**Response:** `200 OK`

---

## 部下勤怠一覧 API（上長）

### GET /api/manager/subordinates/today

本日の部下出勤状況

**Response:** `200 OK`
```json
{
  "subordinates": [
    {
      "id": 3,
      "name": "鈴木花子",
      "department": "開発部",
      "clockIn": "08:55",
      "clockOut": null,
      "status": "WORKING"
    },
    {
      "id": 4,
      "name": "佐藤次郎",
      "department": "開発部",
      "clockIn": null,
      "clockOut": null,
      "status": "NOT_CLOCKED_IN"
    }
  ]
}
```

### GET /api/manager/subordinates/{employeeId}/history?yearMonth=2026-07

部下の月別勤怠（勤怠履歴 API と同じレスポンス形式）

---

## 社員管理 API（管理者）

### GET /api/admin/employees?includeInactive=false

社員一覧

**Response:** `200 OK`
```json
{
  "employees": [
    {
      "id": 1,
      "name": "田中太郎",
      "email": "tanaka@example.com",
      "role": "ADMIN",
      "isManager": true,
      "active": true,
      "departments": [
        {"id": 1, "name": "開発部", "isPrimary": true}
      ]
    }
  ]
}
```

### POST /api/admin/employees

社員登録

**Request:**
```json
{
  "name": "新入太郎",
  "email": "shinnyu@example.com",
  "password": "initial123",
  "role": "EMPLOYEE",
  "isManager": false,
  "departments": [
    {"departmentId": 1, "isPrimary": true},
    {"departmentId": 2, "isPrimary": false}
  ]
}
```

**Response:** `201 Created`
```json
{
  "id": 5,
  "name": "新入太郎",
  "email": "shinnyu@example.com",
  "role": "EMPLOYEE",
  "isManager": false,
  "active": true,
  "departments": [
    {"id": 1, "name": "開発部", "isPrimary": true},
    {"id": 2, "name": "営業部", "isPrimary": false}
  ]
}
```

**Error:**
- `400 Bad Request` — バリデーションエラー
- `409 Conflict` — メールアドレス重複

### PUT /api/admin/employees/{id}

社員更新

**Request:**
```json
{
  "name": "新入太郎",
  "email": "shinnyu@example.com",
  "role": "EMPLOYEE",
  "isManager": false,
  "departments": [
    {"departmentId": 1, "isPrimary": true}
  ]
}
```

**Response:** `200 OK`（EmployeeResponse と同じ形式）

**Error:**
- `404 Not Found` — 社員が見つからない
- `409 Conflict` — メールアドレス重複 / 楽観ロック競合

### DELETE /api/admin/employees/{id}

退職処理（論理削除）

**Response:** `204 No Content`

**Error:** `404 Not Found`

---

## 部署管理 API（管理者）

### GET /api/admin/departments

部署一覧

**Response:** `200 OK`
```json
{
  "departments": [
    {
      "id": 1,
      "name": "開発部",
      "manager": {"id": 2, "name": "田中太郎"},
      "employeeCount": 5
    },
    {
      "id": 2,
      "name": "営業部",
      "manager": null,
      "employeeCount": 3
    }
  ]
}
```

### POST /api/admin/departments

部署作成

**Request:**
```json
{
  "name": "営業部",
  "managerId": 2
}
```

**Response:** `201 Created`
```json
{
  "id": 3,
  "name": "営業部",
  "manager": {"id": 2, "name": "田中太郎"},
  "employeeCount": 0
}
```

**Error:** `409 Conflict` — 部署名重複

### PUT /api/admin/departments/{id}

部署更新

**Request:**
```json
{
  "name": "営業部",
  "managerId": 3
}
```

**Response:** `200 OK`（DepartmentResponse と同じ形式）

**Error:** `404 Not Found`

### DELETE /api/admin/departments/{id}

部署削除

**Response:** `204 No Content`

**Error:**
- `404 Not Found` — 部署が見つからない
- `409 Conflict` — 所属社員が存在するため削除不可

---

## 月次集計 API（管理者）

### GET /api/admin/monthly-summary?yearMonth=2026-07

全社員の月次集計一覧

**Response:** `200 OK`
```json
{
  "yearMonth": "2026-07",
  "confirmed": false,
  "summaries": [
    {
      "employeeId": 1,
      "employeeName": "田中太郎",
      "department": "開発部",
      "workingDays": 20,
      "totalWorkingHours": "160:00",
      "overtimeHours": "10:30",
      "absentDays": 0
    }
  ]
}
```

### POST /api/admin/monthly-summary/confirm?yearMonth=2026-07

月次確定

**Response:** `200 OK`

**Error:** `409 Conflict` — 既に確定済み

### GET /api/admin/monthly-summary/export?yearMonth=2026-07&format=csv

CSV / PDF エクスポート（format=csv / format=pdf）

---

## 有休残日数 API

### GET /api/paid-leave/balance

自分の有休残日数

**Response:** `200 OK`
```json
{
  "fiscalYear": 2026,
  "grantedDays": 20,
  "usedDays": 3.5,
  "remainingDays": 16.5
}
```
