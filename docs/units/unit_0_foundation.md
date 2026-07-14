# Unit 0: プロジェクト基盤・認証・社員/部署

## Phase: A（先行実装 — 他の全 Unit の前提）

## 目的

テストが実行できるプロジェクト骨格を構築し、社員・部署の CRUD と簡易ログインを実装する。
Phase B の 2 人が即座に TDD を開始できる状態にする。

---

## ユーザーストーリー

- 管理者として、社員を登録・編集・退職処理できる
- 管理者として、部署を登録・編集・削除でき、上長を設定できる
- 社員として、メールアドレスとパスワードでログインできる
- 退職済み社員としてはログインできない

---

## スコープ

### Backend 基盤

- Spring Boot プロジェクト初期化（Gradle / Maven）
- PostgreSQL 接続設定（application.yml / test 用 H2 or Testcontainers）
- Flyway 設定
- 共通例外ハンドリング（`@RestControllerAdvice`）
- 共通レスポンス形式（エラー DTO）
- テスト基盤（JUnit 5 / MockMvc / `@ActiveProfiles("test")`）
- ArchUnit レイヤーテスト

### Frontend 基盤

- Next.js プロジェクト初期化
- 共通レイアウト（ヘッダー + サイドバー + メイン）
- ロール別メニュー表示制御
- API クライアントユーティリティ（fetch ラッパー + withBasePath）
- ログイン画面
- 認証状態管理

### Flyway マイグレーション

- `V1__create_employees.sql`
- `V2__create_departments.sql`
- `V3__create_employee_departments.sql`

### Entity

- Employee（+ Role enum）
- Department
- EmployeeDepartment

### API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/auth/login | ログイン |
| POST | /api/auth/logout | ログアウト |
| GET | /api/auth/me | 現在ユーザー |
| GET | /api/admin/employees | 社員一覧 |
| POST | /api/admin/employees | 社員登録 |
| PUT | /api/admin/employees/{id} | 社員更新 |
| DELETE | /api/admin/employees/{id} | 退職処理 |
| GET | /api/admin/departments | 部署一覧 |
| POST | /api/admin/departments | 部署作成 |
| PUT | /api/admin/departments/{id} | 部署更新 |
| DELETE | /api/admin/departments/{id} | 部署削除 |

### 画面

| 画面 | URL | 説明 |
|------|-----|------|
| ログイン | /login | メール+パスワード |
| 共通レイアウト | — | ヘッダー+サイドバー+メイン |
| 社員管理 | /admin/employees | 一覧+登録/編集モーダル |
| 部署管理 | /admin/departments | 一覧+登録/編集モーダル |

---

## 完了条件

- [ ] `./gradlew test` (or `mvn test`) が通る
- [ ] Backend: 認証 API + 社員 CRUD + 部署 CRUD のテストが通る
- [ ] Frontend: ログイン画面 + 共通レイアウト + 社員/部署管理画面が動く
- [ ] Flyway マイグレーションが PostgreSQL / テスト DB で通る
- [ ] ArchUnit レイヤーテストが通る
- [ ] 他の開発者がクローンして `docker-compose up` + テスト実行できる

---

## テストケース（主要）

### Backend

- EmployeeService: 登録 / 更新 / 退職処理 / メール重複エラー
- DepartmentService: 作成 / 更新 / 削除 / 上長設定
- AuthController: ログイン成功 / 失敗 / 退職済みログイン不可
- EmployeeController: CRUD の HTTP ステータス確認
- ArchUnit: Controller→Service→Repository の依存方向

### Frontend

- ログインフォーム: 入力バリデーション / エラー表示
- サイドバー: ロール別メニュー表示
