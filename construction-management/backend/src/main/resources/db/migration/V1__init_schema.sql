-- ユーザーテーブル
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'PROJECT_MANAGER', 'SITE_SUPERVISOR', 'USER')),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- プロジェクトテーブル
CREATE TABLE projects (
    id BIGSERIAL PRIMARY KEY,
    project_name VARCHAR(200) NOT NULL,
    client VARCHAR(200) NOT NULL,
    location VARCHAR(300),
    contract_amount DECIMAL(15, 2),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    description TEXT,
    notes TEXT,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PLANNING', 'IN_PROGRESS', 'COMPLETED', 'SUSPENDED')) DEFAULT 'PLANNING',
    created_by BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- プロジェクトメンバーテーブル
CREATE TABLE project_members (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50),
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(project_id, user_id)
);

-- 工程項目（タスク）テーブル
CREATE TABLE tasks (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    parent_task_id BIGINT REFERENCES tasks(id) ON DELETE CASCADE,
    task_name VARCHAR(200) NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    progress_rate INTEGER NOT NULL DEFAULT 0 CHECK (progress_rate >= 0 AND progress_rate <= 100),
    assigned_to BIGINT REFERENCES users(id),
    contractor VARCHAR(200),
    is_milestone BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- タスク依存関係テーブル
CREATE TABLE task_dependencies (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    depends_on_task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    dependency_type VARCHAR(20) NOT NULL CHECK (dependency_type IN ('FS', 'SS', 'FF', 'SF')) DEFAULT 'FS',
    lag_days INTEGER DEFAULT 0,
    UNIQUE(task_id, depends_on_task_id),
    CHECK (task_id != depends_on_task_id)
);

-- 日報テーブル
CREATE TABLE daily_reports (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    report_date DATE NOT NULL,
    weather VARCHAR(20),
    temperature DECIMAL(4, 1),
    work_content TEXT NOT NULL,
    worker_count INTEGER,
    work_hours DECIMAL(5, 2),
    notes TEXT,
    issues TEXT,
    status VARCHAR(20) NOT NULL CHECK (status IN ('DRAFT', 'SUBMITTED', 'APPROVED')) DEFAULT 'DRAFT',
    created_by BIGINT NOT NULL REFERENCES users(id),
    approved_by BIGINT REFERENCES users(id),
    approved_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(project_id, report_date)
);

-- 日報工程項目テーブル（日報とタスクの紐付け）
CREATE TABLE daily_report_tasks (
    id BIGSERIAL PRIMARY KEY,
    daily_report_id BIGINT NOT NULL REFERENCES daily_reports(id) ON DELETE CASCADE,
    task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    progress_rate INTEGER NOT NULL CHECK (progress_rate >= 0 AND progress_rate <= 100),
    work_content TEXT,
    UNIQUE(daily_report_id, task_id)
);

-- 写真テーブル
CREATE TABLE photos (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    task_id BIGINT REFERENCES tasks(id) ON DELETE SET NULL,
    daily_report_id BIGINT REFERENCES daily_reports(id) ON DELETE SET NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    photo_type VARCHAR(20) NOT NULL CHECK (photo_type IN ('BEFORE', 'DURING', 'AFTER', 'INSPECTION', 'RECORD')),
    category VARCHAR(100),
    location VARCHAR(200),
    description TEXT,
    photographer VARCHAR(100),
    taken_at TIMESTAMP,
    uploaded_by BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 図面テーブル
CREATE TABLE drawings (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    drawing_number VARCHAR(50) NOT NULL,
    drawing_name VARCHAR(200) NOT NULL,
    drawing_type VARCHAR(50),
    version INTEGER NOT NULL DEFAULT 1,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    description TEXT,
    created_date DATE,
    approved_date DATE,
    is_latest BOOLEAN NOT NULL DEFAULT TRUE,
    uploaded_by BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(project_id, drawing_number, version)
);

-- 工事成績評定項目テーブル
CREATE TABLE evaluation_items (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(50) NOT NULL,
    item_name VARCHAR(200) NOT NULL,
    description TEXT,
    max_score INTEGER NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- プロジェクト評定テーブル
CREATE TABLE project_evaluations (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    evaluation_item_id BIGINT NOT NULL REFERENCES evaluation_items(id) ON DELETE CASCADE,
    score INTEGER,
    evidence TEXT,
    notes TEXT,
    evaluated_by BIGINT REFERENCES users(id),
    evaluated_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(project_id, evaluation_item_id)
);

-- 協力会社マスタ
CREATE TABLE contractors (
    id BIGSERIAL PRIMARY KEY,
    company_name VARCHAR(200) NOT NULL UNIQUE,
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(300),
    specialty VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- インデックス作成
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_created_by ON projects(created_by);
CREATE INDEX idx_project_members_project_id ON project_members(project_id);
CREATE INDEX idx_project_members_user_id ON project_members(user_id);
CREATE INDEX idx_tasks_project_id ON tasks(project_id);
CREATE INDEX idx_tasks_parent_task_id ON tasks(parent_task_id);
CREATE INDEX idx_tasks_start_date ON tasks(start_date);
CREATE INDEX idx_tasks_end_date ON tasks(end_date);
CREATE INDEX idx_daily_reports_project_id ON daily_reports(project_id);
CREATE INDEX idx_daily_reports_report_date ON daily_reports(report_date);
CREATE INDEX idx_daily_reports_status ON daily_reports(status);
CREATE INDEX idx_photos_project_id ON photos(project_id);
CREATE INDEX idx_photos_task_id ON photos(task_id);
CREATE INDEX idx_photos_photo_type ON photos(photo_type);
CREATE INDEX idx_drawings_project_id ON drawings(project_id);
CREATE INDEX idx_drawings_is_latest ON drawings(is_latest);

-- 初期データ挿入（評定項目）
INSERT INTO evaluation_items (category, item_name, description, max_score, display_order) VALUES
('施工体制', '施工体制一般', '施工体制台帳、各種届出の整備状況', 10, 1),
('施工体制', '配置技術者', '現場代理人、主任技術者等の配置状況', 10, 2),
('施工状況', '施工管理', '施工計画書、工程管理、品質管理の実施状況', 15, 3),
('施工状況', '工程管理', '工程管理の適切性、工期遵守の状況', 15, 4),
('施工状況', '安全管理', '安全管理体制、安全教育の実施状況', 15, 5),
('出来形・品質', '出来形', '出来形管理の実施状況、規格値の遵守', 15, 6),
('出来形・品質', '品質', '品質管理の実施状況、試験結果', 15, 7),
('対応評価', '創意工夫', '施工上の創意工夫、提案の実施', 5, 8);
