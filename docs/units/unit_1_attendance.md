# Unit 1: 打刻・勤怠履歴

## Phase: B（Unit 2 と並行実装）| 担当者 A 推奨

## 依存

- Unit 0 ✅ 完了（Employee / Department / 認証 / テスト基盤）

---

## ユーザーストーリー

- 社員として、出勤ボタンを押して出勤を記録できる
- 社員として、退勤ボタンを押して退勤を記録できる
- 社員として、打刻時にコメント（メモ）を残せる
- 社員として、ダッシュボードで本日の打刻記録を確認できる
- 社員として、勤怠履歴で当月の勤務実績を一覧で確認できる
- 社員として、勤怠履歴を CSV でエクスポートできる
- 上長として、ダッシュボードで部下の本日出勤状況を確認できる
- 上長として、部下勤怠一覧で部下の月別勤怠を確認できる

---

## Backend スコープ

### Flyway

- `V4__create_time_records.sql`

### 新規ファイル

| パッケージ | ファイル | 役割 |
|-----------|---------|------|
| attendance | TimeRecord.java | Entity |
| attendance | TimeRecordRepository.java | Repository |
| attendance | AttendanceService.java | Service interface |
| attendance | AttendanceServiceImpl.java | Service impl |
| attendance | AttendanceController.java | Controller |
| attendance | ManagerController.java | 上長向け API |
| attendance/dto | ClockRequest.java | リクエスト DTO |
| attendance/dto | TimeRecordResponse.java | レスポンス DTO |
| attendance/dto | TodayAttendanceResponse.java | |
| attendance/dto | MonthlyHistoryResponse.java | |
| attendance/dto | SubordinatesTodayResponse.java | |
| common | WorkDuration.java | Value Object（勤務時間計算） |

### API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/attendance/clock-in | 出勤打刻 |
| POST | /api/attendance/clock-out | 退勤打刻 |
| GET | /api/attendance/today | 本日の打刻一覧 |
| GET | /api/attendance/history?yearMonth= | 月別勤怠一覧 |
| GET | /api/attendance/history/export?yearMonth= | CSV エクスポート |
| GET | /api/manager/subordinates/today | 部下の本日出勤状況 |
| GET | /api/manager/subordinates/{id}/history?yearMonth= | 部下の月別勤怠 |

---

## Frontend スコープ

### 画面

| 画面 | URL | 状態 |
|------|-----|------|
| ダッシュボード | `/` | 既存を拡張（打刻ボタン + 本日記録 + 部下状況） |
| 勤怠履歴 | `/history` | 新規 |
| 部下勤怠一覧 | `/manager/subordinates` | 新規 |

### コンポーネント

- `ClockButton` — 出勤/退勤ボタン（状態切替）
- `TimeDisplay` — 現在時刻リアルタイム表示
- `AttendanceTable` — 勤怠一覧テーブル
- `MonthPicker` — 月選択

---

## ビジネスルール

1. 出勤済み（未退勤レコードあり）の状態でのみ退勤可能
2. 未出勤状態で退勤 → 409 エラー
3. 同日に複数回の出退勤が可能
4. 勤務時間 = 退勤 − 出勤 − 1h（休憩控除）
5. 残業 = 18:00 以降の勤務時間
6. 深夜残業 = 22:00 以降の勤務時間
7. 半休日は休憩控除なし（午前半休: 13:00〜18:00=5h / 午後半休: 9:00〜12:00=3h）

---

## テストケース

### Backend

- **WorkDuration**:
  - 通常勤務 9:00-18:00 → 実働8h, 残業0
  - 残業 9:00-20:00 → 実働10h, 残業2h
  - 深夜 9:00-23:00 → 深夜残業1h
  - 午前半休 13:00-18:00 → 5h, 休憩控除なし
  - 午後半休 9:00-12:00 → 3h, 休憩控除なし
- **AttendanceService**:
  - clockIn 正常
  - clockOut 正常
  - 未出勤で退勤 → エラー
  - 同日複数回出退勤
- **AttendanceController**: HTTP ステータス
- **ManagerController**: 部下一覧が担当部署配下のみ

### Frontend

- ダッシュボード: 打刻ボタンの活性/非活性切替
- 勤怠履歴: 月切替 / テーブル表示

---

## 完了条件

- [ ] `./gradlew test` 全パス
- [ ] ダッシュボードで出退勤打刻ができる
- [ ] 勤怠履歴で当月の勤務実績が閲覧できる
- [ ] CSV エクスポートが動作する
- [ ] 上長が部下の出勤状況を確認できる

---

## Git ブランチ

`feature/unit-1-attendance`
