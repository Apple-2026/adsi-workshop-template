# DB 設計

## ER 図

```
┌──────────────┐       ┌─────────────────────┐       ┌──────────────┐
│  employees   │───┐   │ employee_departments │   ┌───│ departments  │
│──────────────│   │   │─────────────────────│   │   │──────────────│
│ id (PK)      │   └──▶│ id (PK)             │◀──┘   │ id (PK)      │
│ name         │       │ employee_id (FK)     │       │ name         │
│ email (UQ)   │       │ department_id (FK)   │       │ manager_id(FK)│
│ password     │       │ is_primary           │       │ version      │
│ role         │       └─────────────────────┘       └──────────────┘
│ is_manager   │                                            │
│ active       │◀───────────────────────────────────────────┘
│ version      │
└──────────────┘
       │
       │ 1:N
       ▼
┌──────────────────┐     ┌──────────────────────────────────────────┐
│  time_records    │     │  requests                                │
│──────────────────│     │──────────────────────────────────────────│
│ id (PK)          │     │ id (PK)                                  │
│ employee_id (FK) │     │ employee_id (FK)                         │
│ record_date      │     │ type                                     │
│ clock_in         │     │ status                                   │
│ clock_out        │     │ target_date                              │
│ comment          │     │ corrected_clock_in                       │
│ version          │     │ corrected_clock_out                      │
└──────────────────┘     │ leave_type                               │
                         │ reason                                   │
       │                 │ original_request_id (FK self)            │
       │ 1:N             │ approver_id (FK → employees)             │
       ▼                 │ approved_at                              │
┌──────────────────┐     │ created_at                               │
│ monthly_summaries│     │ version                                  │
│──────────────────│     └──────────────────────────────────────────┘
│ id (PK)          │
│ employee_id (FK) │
│ year_month       │     ┌──────────────────────┐
│ working_days     │     │ paid_leave_balances  │
│ total_working_min│     │──────────────────────│
│ overtime_minutes │     │ id (PK)              │
│ late_night_min   │     │ employee_id (FK)     │
│ absent_days      │     │ fiscal_year          │
│ confirmed        │     │ granted_days         │
│ confirmed_at     │     │ used_days            │
│ confirmed_by(FK) │     │ version              │
│ version          │     └──────────────────────┘
└──────────────────┘
```

---

## テーブル定義

### employees

| カラム | 型 | 制約 | 説明 |
|--------|----|------|------|
| id | BIGSERIAL | PK | |
| name | VARCHAR(100) | NOT NULL | 氏名 |
| email | VARCHAR(255) | NOT NULL, UNIQUE | ログインID |
| password | VARCHAR(255) | NOT NULL | BCrypt ハッシュ |
| role | VARCHAR(20) | NOT NULL | EMPLOYEE / MANAGER / ADMIN |
| is_manager | BOOLEAN | NOT NULL DEFAULT false | 上長フラグ |
| active | BOOLEAN | NOT NULL DEFAULT true | 在籍フラグ |
| version | BIGINT | NOT NULL DEFAULT 0 | 楽観ロック |
| created_at | TIMESTAMP | NOT NULL DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL DEFAULT now() | |

### departments

| カラム | 型 | 制約 | 説明 |
|--------|----|------|------|
| id | BIGSERIAL | PK | |
| name | VARCHAR(100) | NOT NULL, UNIQUE | 部署名 |
| manager_id | BIGINT | FK → employees(id), NULL 許容 | 上長 |
| version | BIGINT | NOT NULL DEFAULT 0 | |
| created_at | TIMESTAMP | NOT NULL DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL DEFAULT now() | |

### employee_departments

| カラム | 型 | 制約 | 説明 |
|--------|----|------|------|
| id | BIGSERIAL | PK | |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | |
| department_id | BIGINT | NOT NULL, FK → departments(id) | |
| is_primary | BOOLEAN | NOT NULL DEFAULT false | 主務部署 |
| created_at | TIMESTAMP | NOT NULL DEFAULT now() | |

**制約:** UNIQUE(employee_id, department_id)

**アプリケーション制約:** 1 社員につき is_primary=true は 1 レコードのみ（アプリ層で制御）

### time_records

| カラム | 型 | 制約 | 説明 |
|--------|----|------|------|
| id | BIGSERIAL | PK | |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | |
| record_date | DATE | NOT NULL | 打刻日 |
| clock_in | TIMESTAMP | NOT NULL | 出勤時刻 |
| clock_out | TIMESTAMP | NULL | 退勤時刻 |
| comment | VARCHAR(500) | NULL | メモ |
| version | BIGINT | NOT NULL DEFAULT 0 | |
| created_at | TIMESTAMP | NOT NULL DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL DEFAULT now() | |

**インデックス:** (employee_id, record_date)

### requests

| カラム | 型 | 制約 | 説明 |
|--------|----|------|------|
| id | BIGSERIAL | PK | |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | 申請者 |
| type | VARCHAR(30) | NOT NULL | ATTENDANCE_CORRECTION / LEAVE / LEAVE_MODIFICATION |
| status | VARCHAR(20) | NOT NULL DEFAULT 'PENDING' | PENDING / APPROVED / REJECTED |
| target_date | DATE | NOT NULL | 対象日 |
| corrected_clock_in | TIME | NULL | 修正出勤時刻 |
| corrected_clock_out | TIME | NULL | 修正退勤時刻 |
| leave_type | VARCHAR(20) | NULL | FULL_DAY / AM_HALF / PM_HALF |
| reason | VARCHAR(1000) | NULL | 修正理由 |
| original_request_id | BIGINT | FK → requests(id), NULL | 元申請（休暇修正時） |
| approver_id | BIGINT | NOT NULL, FK → employees(id) | 承認者 |
| approved_at | TIMESTAMP | NULL | 承認/差し戻し日時 |
| created_at | TIMESTAMP | NOT NULL DEFAULT now() | 申請日時 |
| version | BIGINT | NOT NULL DEFAULT 0 | |

**インデックス:** (approver_id, status), (employee_id)

### monthly_summaries

| カラム | 型 | 制約 | 説明 |
|--------|----|------|------|
| id | BIGSERIAL | PK | |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | |
| year_month | VARCHAR(7) | NOT NULL | "2026-07" 形式 |
| working_days | INT | NOT NULL DEFAULT 0 | 出勤日数 |
| total_working_minutes | INT | NOT NULL DEFAULT 0 | 総労働時間（分） |
| overtime_minutes | INT | NOT NULL DEFAULT 0 | 残業時間（分） |
| late_night_minutes | INT | NOT NULL DEFAULT 0 | 深夜残業（分） |
| absent_days | INT | NOT NULL DEFAULT 0 | 欠勤日数 |
| confirmed | BOOLEAN | NOT NULL DEFAULT false | 確定フラグ |
| confirmed_at | TIMESTAMP | NULL | |
| confirmed_by | BIGINT | FK → employees(id), NULL | |
| version | BIGINT | NOT NULL DEFAULT 0 | |
| created_at | TIMESTAMP | NOT NULL DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL DEFAULT now() | |

**制約:** UNIQUE(employee_id, year_month)

### paid_leave_balances

| カラム | 型 | 制約 | 説明 |
|--------|----|------|------|
| id | BIGSERIAL | PK | |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | |
| fiscal_year | INT | NOT NULL | 年度（2026=2026年度=2026/4〜2027/3） |
| granted_days | INT | NOT NULL DEFAULT 20 | 付与日数 |
| used_days | DECIMAL(4,1) | NOT NULL DEFAULT 0 | 消化日数（半休=0.5） |
| version | BIGINT | NOT NULL DEFAULT 0 | |
| created_at | TIMESTAMP | NOT NULL DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL DEFAULT now() | |

**制約:** UNIQUE(employee_id, fiscal_year)

---

## Flyway マイグレーション方針

- `V1__create_employees.sql`
- `V2__create_departments.sql`
- `V3__create_employee_departments.sql`
- `V4__create_time_records.sql`
- `V5__create_requests.sql`
- `V6__create_monthly_summaries.sql`
- `V7__create_paid_leave_balances.sql`

実装時に Unit 単位で作成。
