# Unit of Work 分割 — 勤怠管理アプリ

## 現在の進捗

- **Unit 0（基盤）**: 完了
  - Backend: 認証 / 社員CRUD / 部署CRUD / テスト基盤 / Flyway V1-V3
  - Frontend: ログイン / 共通レイアウト / サイドバー / 社員管理 / 部署管理

## 残タスクの依存図

```
Phase B (2人で並行実装 — 即着手可能)
  ├── Unit 1: 打刻・勤怠履歴 (BE+FE)     ← 担当者 A
  └── Unit 2: 申請・承認・有休 (BE+FE)    ← 担当者 B

Phase C (Phase B 完了後 — 合流)
  └── Unit 3: 月次集計 + 統合テスト       ← 合同 or どちらか
```

## 時間軸

```
現在 →

[Unit 1: 打刻・履歴] ───────────────▶ 完了 ─┐
[Unit 2: 申請・承認] ───────────────▶ 完了 ─┤
                                            └──▶ [Unit 3: 集計] ▶ 完了
```

## Unit 一覧（残タスク）

| Unit | 名前 | Phase | 依存先 | テーブル | 推定工数 |
|------|------|-------|--------|----------|---------|
| 1 | 打刻・勤怠履歴 | B | Unit 0 ✅ | time_records | 中 |
| 2 | 申請・承認・有休 | B | Unit 0 ✅ | requests, paid_leave_balances | 大 |
| 3 | 月次集計 | C | Unit 1, 2 | monthly_summaries | 小 |

## 並行性のポイント

- **Unit 1 と Unit 2 はテーブルが完全に分離** → コンフリクトなし
- サービス層の交差もなし（AttendanceService vs RequestService/PaidLeaveService）
- 共有するのは Employee Entity のみ（Unit 0 で確定済み）
- **Git ブランチ**: `feature/unit-1-attendance` / `feature/unit-2-request` で並行作業

## 担当の推奨割り振り

| 担当者 | Unit | 理由 |
|--------|------|------|
| A | Unit 1（打刻・履歴） | ロジックが比較的シンプル。ダッシュボード画面の拡張あり |
| B | Unit 2（申請・承認） | ビジネスルールが多く、フォームの種別切替が複雑 |

Unit 2 の方が工数が大きいので、Unit 1 が先に終わった担当者 A が Unit 3 に着手する形が効率的。

## 各 Unit の詳細

→ `unit_1_attendance.md` / `unit_2_request.md` / `unit_3_summary.md`
