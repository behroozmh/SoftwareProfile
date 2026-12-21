# ۴. طراحی پایگاه داده PostgreSQL

## ۴.۱ اصول کلی

- استفاده از UUID یا Serial برای شناسه مستقل همه موجودیت‌ها
- تفکیک اطلاعات پایه از اطلاعات وابسته
- جلوگیری از ذخیره فهرست تکنولوژی‌ها در یک فیلد متنی (جدول مستقل Technology)
- نگهداری تاریخچه تغییرات (Audit Columns)
- نسخه‌بندی چک‌لیست و مستندات
- تفکیک اطلاعات محیط‌های مختلف
- استفاده از وضعیت فعال/غیرفعال به جای حذف فیزیکی (Soft Delete)
- اندیس‌گذاری مناسب برای سرعت کوئری‌های گزارش‌گیری
- **ذخیره فایل‌ها در دیتابیس:** فایل‌های مستندات و شواهد در یک جدول واحد (`document_version`) با نوع داده `BYTEA` ذخیره می‌شوند (بدون NAS)

## ۴.۲ فهرست جداول اصلی

| جدول | توضیح |
|-------|---------|
| `software` | اطلاعات اصلی نرم‌افزار (شناسه، نام، وضعیت چرخه عمر، مالک، ...) |
| `software_owner` | مالکیت و مسئولیت نرم‌افزار |
| `software_team` | تیم‌های تولیدکننده و پشتیبانی |
| `software_module` | ماژول‌های نرم‌افزار و مسئولیت هر کدام |
| `software_version` | نسخه‌های نرم‌افزار |
| `software_technology` | فناوری‌های استفاده‌شده در هر نرم‌افزار |
| `technology_catalog` | کاتالوگ فناوری‌های سازمان (دسته‌بندی، نسخه توصیه‌شده) |
| `software_environment` | محیط‌های استقرار (توسعه، تست، تولید) |
| `server` | اطلاعات سرورها (CPU, RAM, Storage, IP, ...) |
| `environment_server` | ارتباط محیط و سرور |
| `software_database` | پایگاه‌های داده نرم‌افزار |
| `software_api` | APIهای ارائه‌شده و مصرف‌شده |
| `software_dependency` | وابستگی بین نرم‌افزارها (مبدأ-مقصد) |
| `software_document` | مستندات هر نرم‌افزار (متادیتا) |
| `document_version` | نسخه‌های فایل مستندات (محتوای باینری در دیتابیس) |
| `checklist_template` | قالب چک‌لیست (نسخه‌بندی شده) |
| `checklist_template_version` | نسخه‌های قالب چک‌لیست |
| `checklist_category` | دسته‌بندی سؤالات |
| `checklist_question` | سؤالات چک‌لیست (نوع پاسخ، وزن، اجباری، ...) |
| `checklist_option` | گزینه‌های پاسخ برای سؤال چندگزینه‌ای |
| `checklist_instance` | نمونه چک‌لیست برای یک نرم‌افزار خاص |
| `checklist_response` | پاسخ‌های ثبت‌شده به سؤالات |
| `checklist_evidence` | شواهد فایل بارگذاری‌شده برای پاسخ (فایل در دیتابیس) |
| `software_review` | بازبینی‌ها و تأییدیه‌ها |
| `software_risk` | ریسک‌های شناسایی‌شده |
| `technical_debt` | بدهی‌های فنی |
| `software_audit` | تاریخچه تغییرات عمومی |
| `workflow_instance` | نمونه گردش کار |
| `workflow_task` | وظایف گردش کار |
| `users` | کاربران سامانه (مطابق با SSO) |
| `roles` | نقش‌های سیستم |
| `user_roles` | ارتباط کاربر و نقش |
| `software_access` | کنترل دسترسی در سطح نرم‌افزار و واحد سازمانی |

## ۴.۳ ERD متنی (توضیح روابط)

```
software 1:N software_module
software 1:N software_version
software 1:N software_technology
software 1:N software_environment
software 1:N software_database
software 1:N software_api
software 1:N software_dependency (self-join: principle -> dependent)
software 1:N software_document
software 1:N software_risk
software 1:N technical_debt
software 1:N software_review
software 1:N checklist_instance
software 1:N workflow_instance

technology_catalog 1:N software_technology
checklist_template 1:N checklist_template_version
checklist_template_version 1:N checklist_category
checklist_category 1:N checklist_question
checklist_question 1:N checklist_option
checklist_instance 1:N checklist_response
checklist_response 1:N checklist_evidence
server 1:N environment_server
software_environment 1:N environment_server
users 1:N user_roles
roles 1:N user_roles
software 1:N software_access
software_document 1:N document_version
```

## ۴.۴ چند جدول کلیدی (DDL خلاصه)

```sql
-- جدول اصلی نرم‌افزارها
CREATE TABLE software (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name_fa VARCHAR(200) NOT NULL,
    name_en VARCHAR(200),
    description TEXT,
    owner_unit VARCHAR(200),
    product_owner VARCHAR(200),
    project_manager VARCHAR(200),
    technical_manager VARCHAR(200),
    production_team VARCHAR(200),
    start_date DATE,
    go_live_date DATE,
    lifecycle_status VARCHAR(50) DEFAULT 'پیشنهادی',
    importance_level VARCHAR(20),
    sensitivity_level VARCHAR(20),
    business_group VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version INT DEFAULT 1
);

-- کاتالوگ فناوری‌ها
CREATE TABLE technology_catalog (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL, -- Programming Language, Backend Framework, ...
    recommended_version VARCHAR(50),
    support_status VARCHAR(50), -- Supported, Deprecated, EOL
    end_of_support_date DATE,
    is_active BOOLEAN DEFAULT TRUE
);

-- فناوری‌های استفاده‌شده در نرم‌افزار (چندرکوردی)
CREATE TABLE software_technology (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID REFERENCES software(id),
    technology_id UUID REFERENCES technology_catalog(id),
    version_used VARCHAR(50),
    usage_description TEXT,
    target_upgrade_version VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE
);

-- قالب چک‌لیست (نسخه‌بندی شده)
CREATE TABLE checklist_template (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    version INT DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- سؤال چک‌لیست
CREATE TABLE checklist_question (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_version_id UUID REFERENCES checklist_template_version(id),
    category_id UUID REFERENCES checklist_category(id),
    question_text TEXT NOT NULL,
    answer_type VARCHAR(50), -- boolean, choice, text_short, text_long, number, date, file, link, table, score
    is_required BOOLEAN DEFAULT TRUE,
    weight NUMERIC(5,2) DEFAULT 1.0,
    acceptance_criteria TEXT,
    responsible_role VARCHAR(100),
    depends_on_question_id UUID REFERENCES checklist_question(id),
    is_active BOOLEAN DEFAULT TRUE
);

-- نمونه چک‌لیست برای یک نرم‌افزار
CREATE TABLE checklist_instance (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID REFERENCES software(id),
    template_version_id UUID REFERENCES checklist_template_version(id),
    status VARCHAR(50) DEFAULT 'تکمیل نشده',
    total_score NUMERIC(5,2),
    assessed_by VARCHAR(100),
    assessed_date TIMESTAMP,
    approved_by VARCHAR(100),
    approved_date TIMESTAMP,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- پاسخ‌های چک‌لیست
CREATE TABLE checklist_response (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instance_id UUID REFERENCES checklist_instance(id),
    question_id UUID REFERENCES checklist_question(id),
    answer_text TEXT,
    answer_file VARCHAR(500), -- path/reference to file in document_version (not NAS path)
    status VARCHAR(50), -- تکمیل نشده، در حال تکمیل، تکمیل شده، نیازمند اصلاح، تأیید شده، نامرتبط
    score NUMERIC(5,2),
    assessed_by VARCHAR(100),
    assessed_date TIMESTAMP,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- نسخه‌های فایل مستندات و شواهد (ذخیره باینری در دیتابیس - جدول واحد)
CREATE TABLE document_version (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID REFERENCES software_document(id),
    file_name VARCHAR(500) NOT NULL,
    file_type VARCHAR(100) NOT NULL, -- pdf, docx, xlsx, png, jpg, vsd, vsdx
    file_size BIGINT NOT NULL, -- بایت
    file_data BYTEA NOT NULL, -- محتوای فایل ذخیره شده در دیتابیس
    version_number INT NOT NULL DEFAULT 1,
    uploaded_by VARCHAR(100),
    uploaded_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- مستندات نرم‌افزار (متادیتا)
CREATE TABLE software_document (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID REFERENCES software(id),
    title VARCHAR(200) NOT NULL,
    document_type VARCHAR(50), -- Business, Requirements, Analysis, Architecture, Database, API, UI/UX, Security, Testing, Deployment, Operation
    uploaded_by VARCHAR(100),
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Audit Log عمومی
CREATE TABLE software_audit (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type VARCHAR(100),
    entity_id UUID,
    action VARCHAR(20), -- INSERT, UPDATE, DELETE
    old_values JSONB,
    new_values JSONB,
    changed_by VARCHAR(100),
    changed_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## ۴.۵ استراتژی اندیس‌گذاری

```sql
CREATE INDEX idx_software_code ON software(code);
CREATE INDEX idx_software_status ON software(lifecycle_status);
CREATE INDEX idx_software_unit ON software(owner_unit);
CREATE INDEX idx_checklist_instance_software ON checklist_instance(software_id);
CREATE INDEX idx_checklist_response_instance ON checklist_response(instance_id);
CREATE INDEX idx_software_technology_soft ON software_technology(software_id);
CREATE INDEX idx_audit_entity ON software_audit(entity_type, entity_id);
CREATE INDEX idx_document_version_document ON document_version(document_id);
CREATE INDEX idx_document_version_active ON document_version(is_active);
```

## ۴.۶ نسخه‌سازی و Soft Delete

- همه جداول اصلی و دارای حذف منطقی، ستون `is_active` دارند. حذف منطقی با `is_active = FALSE` انجام می‌شود.
- ستون `version` برای قفل خوش‌بینانه (Optimistic Locking) استفاده می‌شود.
- جدول `software_audit` هر تغییر INSERT/UPDATE/DELETE را در قالب JSONB ثبت می‌کند.
- فایل‌ها در `document_version` نسخه‌بندی می‌شوند (هر بار آپلود، نسخه جدید با `version_number` بیشتر).
