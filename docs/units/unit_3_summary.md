# Unit 3: 月次集計

## Phase: C（Unit 1 + Unit 2 完了後）

## 依存

- Unit 1（TimeRecord / WorkDuration — 打刻データから集計）
- Unit 2（Request — 確定後の申請ブロック / PaidLeaveBalance — 有休日数）

---

## ユーザーストーリー

- 管理者として、全社員の月次勤怠集計を一覧で確認できる
- 管理者として、月次集計を CSV でエクスポートできる
- 管理者として、月次集計を PDF でエクスポートできる
- 管理者として、月次集計を確定でき、確定後は該当月の修正申請を受け付けない
- 社員として、確定済み月に対する勤怠修正申請が拒否される

---

## Backend スコープ

### Flyway

- `V7__create_monthly_summaries.sql`

### 新規ファイル

| パッケージ | ファイル | 役割 |
|-----------|---------|------|
| summary | MonthlySummary.java | Entity |
| summary | MonthlySummaryRepository.java | Repository |
| summary | MonthlySummaryService.java | Service interface |
| summary | MonthlySummaryServiceImpl.java | Service impl |
| summary | MonthlySummaryController.java | Controller |
| summary/dto | MonthlySummaryResponse.java | DTO |

### API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| GET | /api/admin/monthly-summary?yearMonth= | 全社員の月次集計一覧 |
| POST | /api/admin/monthly-summary/confirm?yearMonth= | 月次確定 |
| GET | /api/admin/monthly-summary/export?yearMonth=&format= | CSV/PDF出力 |

---

## Frontend スコープ

### 画面

| 画面 | URL | 状態 |
|------|-----|------|
| 月次集計 | `/admin/monthly-summary` | 新規 |

---

## ビジネスルール

1. 出勤日数 = 打刻レコードが存在する日の数
2. 総労働時間 = 各日の WorkDuration.totalMinutes の合計
3. 残業時間 = 各日の WorkDuration.overtimeMinutes の合計
4. 欠勤日数 = 営業日（平日 − 祝日）− 出勤日数 − 有休日数
5. confirmed=true の月は勤怠修正申請を拒否
6. 二重確定はエラー
7. 管理者のみ確定操作可能

---

## 統合テスト（全 Unit 横断）

Unit 3 完了時点で E2E シナリオを実施:

1. **正常フロー**: ログイン → 出勤 → 退勤 → 勤怠履歴で確認
2. **修正フロー**: 打刻忘れ → 修正申請 → 上長承認 → 履歴反映
3. **休暇フロー**: 休暇申請 → 承認 → 有休残日数減少 → キャンセル → 戻し
4. **月次確定フロー**: 集計表示 → 確定 → 修正申請ブロック
5. **権限テスト**: 一般社員が管理画面にアクセス不可

---

## 完了条件

- [ ] `./gradlew test` 全パス
- [ ] 月次集計一覧が表示される
- [ ] CSV/PDF エクスポートが動作する
- [ ] 確定後に修正申請がブロックされる
- [ ] 統合テスト 5 シナリオ通過

---

## Git ブランチ

`feature/unit-3-summary`
