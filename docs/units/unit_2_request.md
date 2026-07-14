# Unit 2: 申請・承認・有休

## Phase: B（Unit 1 と並行実装）| 担当者 B 推奨

## 依存

- Unit 0 ✅ 完了（Employee / Department / EmployeeDepartment / 認証 / テスト基盤）

---

## ユーザーストーリー

- 社員として、勤怠修正申請を作成できる（対象日・修正時刻・理由）
- 社員として、休暇申請を作成できる（有休 / 午前半休 / 午後半休）
- 社員として、承認済み休暇の修正・キャンセル申請を作成できる
- 社員として、自分の申請一覧と状態を確認できる
- 社員として、有休残日数を確認できる
- 上長として、部下の未処理申請一覧を確認できる
- 上長として、申請を承認 or 差し戻しできる
- 上長承認時、有休残日数が自動で消化される
- 有休残日数が 0 の場合、休暇申請ができない

---

## Backend スコープ

### Flyway

- `V5__create_requests.sql`
- `V6__create_paid_leave_balances.sql`

### 新規ファイル

| パッケージ | ファイル | 役割 |
|-----------|---------|------|
| request | Request.java | Entity |
| request | RequestType.java | Enum |
| request | RequestStatus.java | Enum |
| request | LeaveType.java | Enum |
| request | RequestRepository.java | Repository |
| request | RequestService.java | Service interface |
| request | RequestServiceImpl.java | Service impl |
| request | RequestController.java | Controller（社員向け） |
| request | ApprovalController.java | Controller（上長向け） |
| request/dto | CreateRequestBody.java | リクエスト DTO |
| request/dto | RequestResponse.java | レスポンス DTO |
| request/dto | ApprovalRequestItem.java | 承認一覧用 DTO |
| paidleave | PaidLeaveBalance.java | Entity |
| paidleave | PaidLeaveBalanceRepository.java | Repository |
| paidleave | PaidLeaveService.java | Service interface |
| paidleave | PaidLeaveServiceImpl.java | Service impl |
| paidleave | PaidLeaveController.java | Controller |
| paidleave/dto | PaidLeaveBalanceResponse.java | レスポンス DTO |

### API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/requests | 申請作成（種別で分岐） |
| GET | /api/requests?status= | 自分の申請一覧 |
| GET | /api/approvals/pending | 未処理申請一覧（上長） |
| POST | /api/approvals/{id}/approve | 承認 |
| POST | /api/approvals/{id}/reject | 差し戻し |
| GET | /api/paid-leave/balance | 有休残日数 |

---

## Frontend スコープ

### 画面

| 画面 | URL | 状態 |
|------|-----|------|
| 修正申請 | `/requests/new` | 新規 |
| 申請一覧 | `/requests` | 新規 |
| 承認 | `/manager/approvals` | 新規 |

### コンポーネント

- `RequestForm` — 申請フォーム（種別切替: 勤怠修正 / 休暇 / 休暇修正）
- `ApprovalCard` — 承認カード（承認/差し戻しアクション付き）
- `StatusBadge` — 申請ステータス表示

---

## ビジネスルール

1. 勤怠修正: reason（修正理由）は必須
2. 休暇申請: 有休残日数 > 0 でなければ申請不可
3. 休暇修正: originalRequestId の申請が APPROVED でなければ不可
4. 承認者は申請者の主務部署の上長（自動設定）
5. 承認時（休暇）: PaidLeaveBalance.usedDays を加算（FULL_DAY=1, HALF=0.5）
6. 差し戻し時: status=REJECTED。申請者は再申請可能
7. 休暇キャンセル承認時: 消化分を戻す（usedDays を減算）
8. 月次確定済み月への勤怠修正申請はブロック（Unit 3 統合時に接続）

---

## テストケース

### Backend

- **RequestService**:
  - 勤怠修正: 正常作成 / 理由なしエラー
  - 休暇申請: 正常 / 残日数不足エラー / 半休=0.5 消化
  - 休暇修正: 元申請が APPROVED の場合のみ可
  - approve: ステータス変更 + 有休消化
  - reject: ステータス変更のみ
- **PaidLeaveService**:
  - getBalance: 正常取得
  - consume: FULL_DAY → −1 / AM_HALF → −0.5
  - restore: キャンセル承認 → 戻し
  - grantAnnual: 全社員に 20 日付与
- **RequestController / ApprovalController**: HTTP ステータス
- **権限テスト**: 一般社員が /api/approvals にアクセス不可

### Frontend

- 申請フォーム: 種別切替で入力項目変化 / バリデーション
- 承認画面: 承認/差し戻しアクション
- 有休残日数表示

---

## 完了条件

- [ ] `./gradlew test` 全パス
- [ ] 勤怠修正・休暇・休暇修正の申請が作成できる
- [ ] 上長が承認/差し戻しできる
- [ ] 承認時に有休残日数が自動消化される
- [ ] 残日数 0 で休暇申請がブロックされる
- [ ] 申請一覧で自分の申請状況を確認できる

---

## Git ブランチ

`feature/unit-2-request`
