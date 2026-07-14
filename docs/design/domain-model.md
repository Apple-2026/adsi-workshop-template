# ドメインモデル設計

## ドメイン概要図

```
┌─────────────────────────────────────────────────────────────────┐
│                      勤怠管理ドメイン                              │
├─────────────┬──────────────┬──────────────┬────────────────────────┤
│  社員・組織  │    打刻      │   申請・承認  │      集計            │
│             │              │              │                      │
│ Employee    │ TimeRecord   │ Request      │ MonthlySummary       │
│ Department  │              │              │                      │
│ EmployeeDept│              │              │ PaidLeaveBalance     │
└─────────────┴──────────────┴──────────────┴────────────────────────┘
```

---

## Entity

### Employee（社員）

| 属性 | 型 | 説明 |
|------|----|------|
| id | Long | PK（自動採番） |
| name | String | 氏名 |
| email | String | メールアドレス（ログインID） |
| password | String | ハッシュ済みパスワード |
| role | Role (enum) | EMPLOYEE / MANAGER / ADMIN |
| isManager | boolean | 上長フラグ（部署の承認者として割当可能か） |
| active | boolean | true=在籍, false=退職済み |
| version | Long | 楽観ロック |

**ビジネスルール:**
- email はユニーク
- active=false の社員はログイン不可
- ロールと上長フラグは独立（管理者でも上長フラグは別途設定）

### Department（部署）

| 属性 | 型 | 説明 |
|------|----|------|
| id | Long | PK |
| name | String | 部署名（ユニーク） |
| managerId | Long | 上長の Employee ID（FK） |
| version | Long | 楽観ロック |

**ビジネスルール:**
- フラット構造（階層なし）
- 部署ごとに 1 名の上長（承認者）を設定

### EmployeeDepartment（社員-部署 関連）

| 属性 | 型 | 説明 |
|------|----|------|
| id | Long | PK |
| employeeId | Long | FK → Employee |
| departmentId | Long | FK → Department |
| isPrimary | boolean | 主務部署フラグ |

**ビジネスルール:**
- 1 社員につき主務部署は必ず 1 つ
- 兼務で複数レコード可。isPrimary=true は 1 つだけ

### TimeRecord（打刻記録）

| 属性 | 型 | 説明 |
|------|----|------|
| id | Long | PK |
| employeeId | Long | FK → Employee |
| date | LocalDate | 打刻日 |
| clockIn | LocalDateTime | 出勤時刻 |
| clockOut | LocalDateTime | 退勤時刻（null=未退勤） |
| comment | String | メモ（任意） |
| version | Long | 楽観ロック |

**ビジネスルール:**
- 同一社員・同一日に複数レコード可（複数回出退勤）
- clockOut が null のまま翌日を迎えた場合はエラー状態
- 出勤済み（clockOut=null のレコードが存在）でなければ退勤不可

### Request（申請）

| 属性 | 型 | 説明 |
|------|----|------|
| id | Long | PK |
| employeeId | Long | FK → Employee（申請者） |
| type | RequestType (enum) | ATTENDANCE_CORRECTION / LEAVE / LEAVE_MODIFICATION |
| status | RequestStatus (enum) | PENDING / APPROVED / REJECTED |
| targetDate | LocalDate | 対象日 |
| correctedClockIn | LocalTime | 修正出勤時刻（勤怠修正時） |
| correctedClockOut | LocalTime | 修正退勤時刻（勤怠修正時） |
| leaveType | LeaveType (enum) | FULL_DAY / AM_HALF / PM_HALF（休暇時） |
| reason | String | 修正理由（勤怠修正は必須、休暇は任意） |
| originalRequestId | Long | 元の申請ID（休暇修正/キャンセル時） |
| approverId | Long | FK → Employee（承認者=主務部署の上長） |
| approvedAt | LocalDateTime | 承認/差し戻し日時 |
| createdAt | LocalDateTime | 申請日時 |
| version | Long | 楽観ロック |

**ビジネスルール:**
- 承認者は申請者の主務部署の上長（自動設定）
- 差し戻し後、申請者は同一対象日で再申請可能
- 休暇修正の場合、originalRequestId で元の承認済み休暇を参照
- 有休残日数が 0 の場合、FULL_DAY / AM_HALF / PM_HALF の申請は不可

### MonthlySummary（月次集計）

| 属性 | 型 | 説明 |
|------|----|------|
| id | Long | PK |
| employeeId | Long | FK → Employee |
| yearMonth | YearMonth | 対象年月 |
| workingDays | int | 出勤日数 |
| totalWorkingMinutes | int | 総労働時間（分） |
| overtimeMinutes | int | 残業時間（分） |
| lateNightMinutes | int | 深夜残業時間（分）22:00以降 |
| absentDays | int | 欠勤日数 |
| confirmed | boolean | 確定フラグ |
| confirmedAt | LocalDateTime | 確定日時 |
| confirmedBy | Long | 確定者（管理者）の Employee ID |
| version | Long | 楽観ロック |

**ビジネスルール:**
- confirmed=true の月は勤怠修正申請を受け付けない
- 管理者のみ確定操作が可能

### PaidLeaveBalance（有休残日数）

| 属性 | 型 | 説明 |
|------|----|------|
| id | Long | PK |
| employeeId | Long | FK → Employee |
| fiscalYear | int | 年度（4月始まり。2026年度=2026） |
| grantedDays | int | 付与日数（20） |
| usedDays | BigDecimal | 消化日数（半休=0.5） |
| version | Long | 楽観ロック |

**ビジネスルール:**
- 毎年 4 月に全社員一律 20 日付与
- 休暇申請承認時: FULL_DAY → usedDays +1, AM_HALF/PM_HALF → usedDays +0.5
- 休暇キャンセル承認時: 消化分を戻す
- remainingDays = grantedDays - usedDays

---

## Value Object

### WorkDuration（勤務時間）

```java
public record WorkDuration(int totalMinutes, int overtimeMinutes, int lateNightMinutes) {
    public static WorkDuration calculate(LocalDateTime clockIn, LocalDateTime clockOut, boolean isHalfDay) {
        // 計算ロジック
    }
}
```

### DateRange（期間）

```java
public record DateRange(LocalDate from, LocalDate to) {}
```

---

## Enum

```java
public enum Role { EMPLOYEE, MANAGER, ADMIN }
public enum RequestType { ATTENDANCE_CORRECTION, LEAVE, LEAVE_MODIFICATION }
public enum RequestStatus { PENDING, APPROVED, REJECTED }
public enum LeaveType { FULL_DAY, AM_HALF, PM_HALF }
```

---

## Service

### AttendanceService

- `clockIn(employeeId, comment)` — 出勤打刻
- `clockOut(employeeId, comment)` — 退勤打刻
- `getTodayRecords(employeeId)` — 本日の打刻一覧
- `getMonthlyRecords(employeeId, yearMonth)` — 月次打刻一覧
- `exportCsv(employeeId, yearMonth)` — CSV 出力

### RequestService

- `createAttendanceCorrection(employeeId, targetDate, clockIn, clockOut, reason)` — 勤怠修正申請
- `createLeaveRequest(employeeId, targetDate, leaveType)` — 休暇申請
- `createLeaveModification(employeeId, originalRequestId, ...)` — 休暇修正/キャンセル
- `approve(requestId, approverId)` — 承認
- `reject(requestId, approverId)` — 差し戻し
- `getPendingRequests(approverId)` — 未処理申請一覧

### EmployeeService

- `create(...)` / `update(...)` / `deactivate(id)` — CRUD
- `findById(id)` / `findAll()` / `findByDepartment(deptId)`
- `authenticate(email, password)` — 簡易認証

### DepartmentService

- `create(...)` / `update(...)` / `delete(id)`
- `assignManager(deptId, employeeId)` — 上長設定

### MonthlySummaryService

- `calculate(yearMonth)` — 月次集計を計算
- `confirm(yearMonth, adminId)` — 確定
- `exportCsv(yearMonth)` / `exportPdf(yearMonth)` — 出力

### PaidLeaveService

- `grantAnnual()` — 年次付与（4月バッチ）
- `getBalance(employeeId, fiscalYear)` — 残日数取得
- `consume(employeeId, leaveType)` — 消化
- `restore(employeeId, leaveType)` — キャンセル時の戻し

---

## Repository (interface)

```java
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    List<Employee> findByActiveTrue();
}

public interface DepartmentRepository extends JpaRepository<Department, Long> {}

public interface EmployeeDepartmentRepository extends JpaRepository<EmployeeDepartment, Long> {
    List<EmployeeDepartment> findByEmployeeId(Long employeeId);
    Optional<EmployeeDepartment> findByEmployeeIdAndIsPrimaryTrue(Long employeeId);
    List<EmployeeDepartment> findByDepartmentId(Long departmentId);
}

public interface TimeRecordRepository extends JpaRepository<TimeRecord, Long> {
    List<TimeRecord> findByEmployeeIdAndDate(Long employeeId, LocalDate date);
    List<TimeRecord> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate from, LocalDate to);
    Optional<TimeRecord> findByEmployeeIdAndClockOutIsNull(Long employeeId);
}

public interface RequestRepository extends JpaRepository<Request, Long> {
    List<Request> findByApproverIdAndStatus(Long approverId, RequestStatus status);
    List<Request> findByEmployeeId(Long employeeId);
}

public interface MonthlySummaryRepository extends JpaRepository<MonthlySummary, Long> {
    Optional<MonthlySummary> findByEmployeeIdAndYearMonth(Long employeeId, YearMonth yearMonth);
    List<MonthlySummary> findByYearMonth(YearMonth yearMonth);
}

public interface PaidLeaveBalanceRepository extends JpaRepository<PaidLeaveBalance, Long> {
    Optional<PaidLeaveBalance> findByEmployeeIdAndFiscalYear(Long employeeId, int fiscalYear);
}
```

---

## 依存方向

```
Controller → Service (interface) → Repository (interface) → Entity
                                                           → Value Object
```
