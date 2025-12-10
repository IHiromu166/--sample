# 建築プロジェクト管理システム

小規模建築事務所向けの公共事業プロジェクト管理システムです。工程管理（スケジュール）に重点を置き、ガントチャート形式の工程表と日報による実績管理を提供します。

## 機能概要

### フェーズ1（MVP）- 実装済み
- ✅ ユーザー認証・認可（JWT）
- ✅ プロジェクト基本管理
- ✅ 工程表管理（タスクCRUD）
- ✅ 日報管理

### フェーズ2（今後実装予定）
- 写真管理・写真台帳
- 図面管理
- 進捗管理・実績反映
- ダッシュボード

### フェーズ3（今後実装予定）
- 工事成績評定対応
- 各種レポート出力
- 通知機能

## 技術スタック

### バックエンド
- Java 17
- Spring Boot 3.2.0
- MyBatis 3.0.3
- PostgreSQL 15
- Spring Security + JWT
- Flyway（DBマイグレーション）

### インフラ
- Docker Compose

## プロジェクト構成

```
construction-management/
├── backend/
│   ├── src/main/java/com/construction/
│   │   ├── config/           # 設定クラス（Security等）
│   │   ├── controller/       # REST APIコントローラー
│   │   ├── dto/              # データ転送オブジェクト
│   │   ├── entity/           # エンティティクラス
│   │   ├── mapper/           # MyBatisマッパーインターフェース
│   │   ├── security/         # セキュリティ関連
│   │   ├── service/          # ビジネスロジック
│   │   └── util/             # ユーティリティ
│   ├── src/main/resources/
│   │   ├── application.yml   # アプリケーション設定
│   │   ├── db/migration/     # Flywayマイグレーション
│   │   └── mapper/           # MyBatis XMLマッパー
│   └── pom.xml
├── docker-compose.yml
└── README.md
```

## セットアップ手順

### 前提条件
- Java 17以上
- Docker & Docker Compose
- （オプション）Maven 3.6以上（Maven Wrapperが含まれているため不要）

### 1. リポジトリのクローン

```bash
cd construction-management
```

### 2. データベースの起動

```bash
docker-compose up -d
```

これにより以下が起動します：
- PostgreSQL（ポート5432）
- pgAdmin（ポート5050）

### 3. データベース接続確認

**pgAdminにアクセス:**
- URL: http://localhost:5050
- Email: admin@construction.com
- Password: admin

**PostgreSQL接続情報:**
- Host: postgres（Docker内）またはlocalhost（ホストから）
- Port: 5432
- Database: construction_db
- Username: construction_user
- Password: construction_pass

### 4. アプリケーションのビルドと起動

**Maven Wrapperを使用する場合（推奨）:**

```bash
cd backend
./mvnw clean install
./mvnw spring-boot:run
```

**Mavenがインストールされている場合:**

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

アプリケーションは http://localhost:8080 で起動します。

**注意:** 初回起動時はMaven Wrapperが依存関係をダウンロードするため、時間がかかる場合があります。

## API エンドポイント

### 認証API
- `POST /api/auth/register` - ユーザー登録
- `POST /api/auth/login` - ログイン

### プロジェクトAPI
- `GET /api/projects` - プロジェクト一覧取得
- `GET /api/projects/{id}` - プロジェクト詳細取得
- `GET /api/projects/status/{status}` - ステータス別プロジェクト取得
- `POST /api/projects` - プロジェクト作成
- `PUT /api/projects/{id}` - プロジェクト更新
- `DELETE /api/projects/{id}` - プロジェクト削除

### タスク（工程表）API
- `GET /api/tasks/project/{projectId}` - プロジェクトのタスク一覧取得
- `GET /api/tasks/project/{projectId}/root` - ルートタスク取得
- `GET /api/tasks/{id}` - タスク詳細取得
- `POST /api/tasks` - タスク作成
- `PUT /api/tasks/{id}` - タスク更新
- `PATCH /api/tasks/{id}/progress` - 進捗率更新
- `DELETE /api/tasks/{id}` - タスク削除

### 日報API
- `GET /api/daily-reports/project/{projectId}` - プロジェクトの日報一覧取得
- `GET /api/daily-reports/project/{projectId}/range` - 期間指定で日報取得
- `GET /api/daily-reports/{id}` - 日報詳細取得
- `POST /api/daily-reports` - 日報作成
- `PUT /api/daily-reports/{id}` - 日報更新
- `POST /api/daily-reports/{id}/approve` - 日報承認
- `DELETE /api/daily-reports/{id}` - 日報削除

## APIの使用例

### 1. ユーザー登録

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password123",
    "email": "admin@example.com",
    "fullName": "管理者",
    "role": "ADMIN"
  }'
```

### 2. ログイン

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password123"
  }'
```

レスポンスからtokenを取得し、以降のAPIリクエストで使用します。

### 3. プロジェクト作成

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "projectName": "〇〇市庁舎建設工事",
    "client": "〇〇市",
    "location": "〇〇市中央区1-1-1",
    "contractAmount": 500000000,
    "startDate": "2024-04-01",
    "endDate": "2025-03-31",
    "description": "新庁舎建設工事",
    "status": "IN_PROGRESS"
  }'
```

### 4. タスク（工程）作成

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "projectId": 1,
    "taskName": "基礎工事",
    "description": "杭打ち、基礎コンクリート打設",
    "startDate": "2024-04-01",
    "endDate": "2024-06-30",
    "progressRate": 0,
    "isMilestone": false,
    "displayOrder": 1
  }'
```

### 5. 日報作成

```bash
curl -X POST http://localhost:8080/api/daily-reports \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "projectId": 1,
    "reportDate": "2024-04-01",
    "weather": "晴れ",
    "temperature": 18.5,
    "workContent": "基礎掘削作業を実施。深さ2mまで掘削完了。",
    "workerCount": 10,
    "workHours": 8.0,
    "notes": "順調に進行",
    "status": "SUBMITTED"
  }'
```

## ユーザーロール

システムには以下の4つのロールがあります：

- **ADMIN**: システム管理者（全ての操作が可能）
- **PROJECT_MANAGER**: プロジェクトマネージャー（プロジェクト作成、日報承認等）
- **SITE_SUPERVISOR**: 現場監督（日報作成、タスク更新等）
- **USER**: 一般ユーザー（閲覧のみ）

## データベーススキーマ

主要テーブル：
- `users` - ユーザー情報
- `projects` - プロジェクト情報
- `project_members` - プロジェクトメンバー
- `tasks` - 工程項目（タスク）
- `task_dependencies` - タスク依存関係
- `daily_reports` - 日報
- `daily_report_tasks` - 日報と工程項目の紐付け
- `photos` - 写真管理
- `drawings` - 図面管理
- `evaluation_items` - 工事成績評定項目
- `project_evaluations` - プロジェクト評定
- `contractors` - 協力会社マスタ

詳細は `backend/src/main/resources/db/migration/V1__init_schema.sql` を参照してください。

## 開発

### ホットリロード

Spring Boot DevToolsが有効になっているため、コード変更時に自動的に再起動します。

### データベースマイグレーション

Flywayを使用しています。新しいマイグレーションファイルは以下の命名規則で作成してください：

```
V{バージョン番号}__{説明}.sql
例: V2__add_photo_table.sql
```

### ログ設定

`application.yml`でログレベルを調整できます。

## トラブルシューティング

### データベース接続エラー

Docker Composeでデータベースが起動しているか確認してください：

```bash
docker-compose ps
```

### ポート競合

ポート8080または5432が既に使用されている場合は、`application.yml`または`docker-compose.yml`を編集してポート番号を変更してください。

## 今後の実装予定

- フロントエンド（React/Vue.js）
- ガントチャート表示（DHTMLX GanttまたはFrappe Gantt）
- 写真アップロード・写真台帳出力
- 図面管理・図面ビューア
- Excel/PDF出力機能
- メール通知機能

## ライセンス

このプロジェクトは開発中のサンプルです。

## 連絡先

質問や問題がある場合は、プロジェクト管理者にお問い合わせください。
