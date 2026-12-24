-- Realistic, idempotent seed dataset for local/UAT verification.
-- Target database: application database (for example software_portfolio), NOT the automated test database.
-- The dataset can be re-applied safely; all rows use fixed identifiers and ON CONFLICT updates.

BEGIN;

-- ---------------------------------------------------------------------------
-- Software profiles (9 assets covering all major lifecycle groups)
-- ---------------------------------------------------------------------------
INSERT INTO software (
    id, code, name_fa, name_en, description, owner_unit, product_owner, project_manager,
    technical_manager, production_team, start_date, go_live_date, lifecycle_status,
    importance_level, sensitivity_level, business_group, is_active,
    created_by, created_date, last_modified_by, last_modified_date, version
) VALUES
    ('11111111-0000-0000-0000-000000000001', 'SW-000001',
     'سامانه جامع مالی و بودجه', 'Integrated Financial and Budget System',
     'سامانه یکپارچه ثبت اسناد مالی، بودجه‌ریزی و گزارش‌های مالی سازمان.',
     'واحد فناوری اطلاعات', 'مدیر مالی', 'مدیر پروژه مالی', 'معمار ارشد نرم‌افزار', 'تیم توسعه سامانه‌های مالی',
     DATE '2023-02-01', DATE '2024-01-15', 'عملیاتی', 'CRITICAL', 'HIGH', 'مالی', TRUE,
     'seed', TIMESTAMP '2026-11-01 09:00:00', 'seed', TIMESTAMP '2026-11-01 09:00:00', 1),
    ('11111111-0000-0000-0000-000000000002', 'SW-000002',
     'سامانه مدیریت اسناد و مکاتبات', 'Document and Correspondence Management System',
     'ثبت، گردش و آرشیو الکترونیکی مکاتبات و مستندات اداری.',
     'واحد اداری و پشتیبانی', 'مدیر اداری', 'کارشناس ارشد اداری', 'سرپرست فنی', 'تیم پشتیبانی اسناد',
     DATE '2024-03-10', DATE '2024-12-05', 'عملیاتی', 'HIGH', 'MEDIUM', 'اداری', TRUE,
     'seed', TIMESTAMP '2026-11-02 09:00:00', 'seed', TIMESTAMP '2026-11-02 09:00:00', 1),
    ('11111111-0000-0000-0000-000000000003', 'SW-000003',
     'سامانه منابع انسانی', 'Human Resources System',
     'مدیریت اطلاعات پرسنلی، حضور و غیاب، مرخصی و ارزیابی عملکرد کارکنان.',
     'واحد سرمایه انسانی', 'مدیر منابع انسانی', 'کارشناس منابع انسانی', 'مدیر فنی منابع انسانی', 'تیم نگهداشت منابع انسانی',
     DATE '2022-06-01', DATE '2023-04-20', 'در حال نگهداری', 'MEDIUM', 'MEDIUM', 'سرمایه انسانی', TRUE,
     'seed', TIMESTAMP '2026-11-03 09:00:00', 'seed', TIMESTAMP '2026-11-03 09:00:00', 1),
    ('11111111-0000-0000-0000-000000000004', 'SW-000004',
     'سامانه پایش و مانیتورینگ زیرساخت', 'Infrastructure Monitoring System',
     'پایش بلادرنگ سرورها، سرویس‌ها و هشدارهای زیرساخت فناوری اطلاعات.',
     'واحد فناوری اطلاعات', 'مدیر زیرساخت', 'مدیر پروژه پایش', 'معمار راهکار', 'تیم زیرساخت و DevOps',
     DATE '2025-07-01', DATE '2026-06-30', 'در حال توسعه', 'HIGH', 'HIGH', 'فناوری', TRUE,
     'seed', TIMESTAMP '2026-11-04 09:00:00', 'seed', TIMESTAMP '2026-11-04 09:00:00', 1),
    ('11111111-0000-0000-0000-000000000005', 'SW-000005',
     'سامانه خدمات شهروندی', 'Citizen Services Portal',
     'درگاه یکپارچه ارائه خدمات الکترونیکی به شهروندان.',
     'واحد فناوری اطلاعات', 'مدیر خدمات الکترونیکی', 'مدیر پروژه خدمات', 'معمار نرم‌افزار', 'تیم طراحی تجربه کاربری',
     DATE '2026-08-15', NULL, 'در حال طراحی', 'MEDIUM', 'MEDIUM', 'خدمات', TRUE,
     'seed', TIMESTAMP '2026-11-05 09:00:00', 'seed', TIMESTAMP '2026-11-05 09:00:00', 1),
    ('11111111-0000-0000-0000-000000000006', 'SW-000006',
     'سامانه قدیمی حضور و غیاب', 'Legacy Attendance System',
     'سامانه قدیمی ثبت تردد که با سامانه منابع انسانی جایگزین شده است.',
     'واحد سرمایه انسانی', 'کارشناس منابع انسانی', 'کارشناس پشتیبانی', 'کارشناس ارشد فنی', 'تیم پشتیبانی قدیمی',
     DATE '2018-01-10', DATE '2018-09-01', 'بازنشسته', 'LOW', 'LOW', 'سرمایه انسانی', TRUE,
     'seed', TIMESTAMP '2026-11-06 09:00:00', 'seed', TIMESTAMP '2026-11-06 09:00:00', 1),
    ('11111111-0000-0000-0000-000000000007', 'SW-000007',
     'سامانه آزمایشی داشبورد تحلیل', 'Analytics Dashboard Pilot',
     'ایده اولیه داشبورد تحلیلی برای پایش شاخص‌های مدیریتی.',
     'واحد برنامه‌ریزی', 'مدیر برنامه‌ریزی', 'کارشناس تحلیل داده', 'کارشناس فنی', 'تیم نوآوری',
     DATE '2026-12-01', NULL, 'پیشنهادی', 'MEDIUM', 'LOW', 'برنامه‌ریزی', TRUE,
     'seed', TIMESTAMP '2026-11-07 09:00:00', 'seed', TIMESTAMP '2026-11-07 09:00:00', 1),
    ('11111111-0000-0000-0000-000000000008', 'SW-000008',
     'سامانه پشتیبانی میدانی', 'Field Support System',
     'سامانه ثبت درخواست‌های پشتیبانی میدانی که توسعه آن متوقف شده است.',
     'واحد عملیات', 'مدیر عملیات', 'کارشناس پشتیبانی', 'کارشناس فنی', 'تیم پشتیبانی میدانی',
     DATE '2025-01-20', NULL, 'متوقف‌شده', 'LOW', 'MEDIUM', 'عملیات', TRUE,
     'seed', TIMESTAMP '2026-11-08 09:00:00', 'seed', TIMESTAMP '2026-11-08 09:00:00', 1),
    ('11111111-0000-0000-0000-000000000009', 'SW-000009',
     'سامانه مدیریت قراردادها', 'Contract Management System',
     'ثبت، پیگیری و آرشیو قراردادهای سازمانی و یادآوری سررسیدها.',
     'واحد حقوقی', 'مدیر حقوقی', 'کارشناس قراردادها', 'مدیر فنی', 'تیم توسعه سامانه‌های اداری',
     DATE '2025-05-01', DATE '2026-11-20', 'آماده بهره‌برداری', 'HIGH', 'MEDIUM', 'حقوقی', TRUE,
     'seed', TIMESTAMP '2026-11-09 09:00:00', 'seed', TIMESTAMP '2026-11-09 09:00:00', 1)
ON CONFLICT (id) DO UPDATE SET
    code = EXCLUDED.code,
    name_fa = EXCLUDED.name_fa,
    name_en = EXCLUDED.name_en,
    description = EXCLUDED.description,
    owner_unit = EXCLUDED.owner_unit,
    product_owner = EXCLUDED.product_owner,
    project_manager = EXCLUDED.project_manager,
    technical_manager = EXCLUDED.technical_manager,
    production_team = EXCLUDED.production_team,
    start_date = EXCLUDED.start_date,
    go_live_date = EXCLUDED.go_live_date,
    lifecycle_status = EXCLUDED.lifecycle_status,
    importance_level = EXCLUDED.importance_level,
    sensitivity_level = EXCLUDED.sensitivity_level,
    business_group = EXCLUDED.business_group,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date,
    version = EXCLUDED.version;

-- Seed a couple of software releases for detail-page verification.
INSERT INTO software_version (
    id, software_id, version_number, release_date, changes_summary, lifecycle_status,
    is_active, created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('12121212-0000-0000-0000-000000000001', '11111111-0000-0000-0000-000000000001',
     '2.4.0', DATE '2026-09-15', 'افزودن گزارش‌های بودجه ریالی و بهبود عملکرد کوئری‌ها.', 'عملیاتی', TRUE,
     'seed', TIMESTAMP '2026-11-10 09:00:00', 'seed', TIMESTAMP '2026-11-10 09:00:00'),
    ('12121212-0000-0000-0000-000000000002', '11111111-0000-0000-0000-000000000001',
     '2.3.1', DATE '2026-04-20', 'رفع خطاهای ثبت اسناد و بهبود گزارش‌های مالی.', 'عملیاتی', TRUE,
     'seed', TIMESTAMP '2026-11-10 09:05:00', 'seed', TIMESTAMP '2026-11-10 09:05:00'),
    ('12121212-0000-0000-0000-000000000003', '11111111-0000-0000-0000-000000000004',
     '0.9.0', DATE '2026-12-01', 'نسخه آزمایشی پایش سرورها و هشدارهای زیرساخت.', 'در حال توسعه', TRUE,
     'seed', TIMESTAMP '2026-11-10 09:10:00', 'seed', TIMESTAMP '2026-11-10 09:10:00')
ON CONFLICT (id) DO UPDATE SET
    software_id = EXCLUDED.software_id,
    version_number = EXCLUDED.version_number,
    release_date = EXCLUDED.release_date,
    changes_summary = EXCLUDED.changes_summary,
    lifecycle_status = EXCLUDED.lifecycle_status,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

-- ---------------------------------------------------------------------------
-- Checklist templates (versioned, with categories, questions, and options)
-- ---------------------------------------------------------------------------
INSERT INTO checklist_template (
    id, title, description, version, is_active, created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('22222222-0000-0000-0000-000000000001',
     'قالب جامع ارزیابی شناسنامه نرم‌افزار',
     'ارزیابی مستندات، معماری، امنیت و پایداری نرم‌افزارهای سازمان.',
     1, TRUE, 'seed', TIMESTAMP '2026-11-01 10:00:00', 'seed', TIMESTAMP '2026-11-01 10:00:00'),
    ('22222222-0000-0000-0000-000000000002',
     'قالب ارزیابی امنیت و زیرساخت',
     'بررسی کنترل‌های امنیتی، پیکربندی زیرساخت و پشتیبان‌گیری.',
     1, TRUE, 'seed', TIMESTAMP '2026-11-02 10:00:00', 'seed', TIMESTAMP '2026-11-02 10:00:00')
ON CONFLICT (id) DO UPDATE SET
    title = EXCLUDED.title,
    description = EXCLUDED.description,
    version = EXCLUDED.version,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

INSERT INTO checklist_template_version (
    id, template_id, version_number, description, is_active,
    created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('23232323-0000-0000-0000-000000000001', '22222222-0000-0000-0000-000000000001',
     1, 'نسخه اول قالب جامع ارزیابی شناسنامه نرم‌افزار.', TRUE,
     'seed', TIMESTAMP '2026-11-01 10:00:00', 'seed', TIMESTAMP '2026-11-01 10:00:00'),
    ('23232323-0000-0000-0000-000000000002', '22222222-0000-0000-0000-000000000002',
     1, 'نسخه اول قالب ارزیابی امنیت و زیرساخت.', TRUE,
     'seed', TIMESTAMP '2026-11-02 10:00:00', 'seed', TIMESTAMP '2026-11-02 10:00:00')
ON CONFLICT (id) DO UPDATE SET
    template_id = EXCLUDED.template_id,
    version_number = EXCLUDED.version_number,
    description = EXCLUDED.description,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

INSERT INTO checklist_category (
    id, template_version_id, code, title, description, display_order, is_active,
    created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('24242424-0000-0000-0000-000000000001', '23232323-0000-0000-0000-000000000001',
     'DOC', 'مستندات و الزامات', 'وجود و به‌روزبودن مستندات تحلیل، طراحی و کاربری.', 0, TRUE,
     'seed', TIMESTAMP '2026-11-01 10:05:00', 'seed', TIMESTAMP '2026-11-01 10:05:00'),
    ('24242424-0000-0000-0000-000000000002', '23232323-0000-0000-0000-000000000001',
     'ARCH', 'معماری و کیفیت کد', 'کیفیت معماری، جداسازی ماژول‌ها و رعایت استانداردهای توسعه.', 1, TRUE,
     'seed', TIMESTAMP '2026-11-01 10:05:00', 'seed', TIMESTAMP '2026-11-01 10:05:00'),
    ('24242424-0000-0000-0000-000000000003', '23232323-0000-0000-0000-000000000002',
     'SEC', 'کنترل‌های امنیتی', 'احراز هویت، مجوزدهی، رمزنگاری و مدیریت رخدادهای امنیتی.', 0, TRUE,
     'seed', TIMESTAMP '2026-11-02 10:05:00', 'seed', TIMESTAMP '2026-11-02 10:05:00'),
    ('24242424-0000-0000-0000-000000000004', '23232323-0000-0000-0000-000000000002',
     'OPS', 'زیرساخت و تداوم کسب‌وکار', 'پیکربندی سرور، پشتیبان‌گیری و برنامه بازیابی از حادثه.', 1, TRUE,
     'seed', TIMESTAMP '2026-11-02 10:05:00', 'seed', TIMESTAMP '2026-11-02 10:05:00')
ON CONFLICT (id) DO UPDATE SET
    template_version_id = EXCLUDED.template_version_id,
    code = EXCLUDED.code,
    title = EXCLUDED.title,
    description = EXCLUDED.description,
    display_order = EXCLUDED.display_order,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

INSERT INTO checklist_question (
    id, template_version_id, category_id, question_text, answer_type, is_required, weight,
    acceptance_criteria, responsible_role, display_order, is_active,
    created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('25252525-0000-0000-0000-000000000001', '23232323-0000-0000-0000-000000000001',
     '24242424-0000-0000-0000-000000000001',
     'آیا مستندات تحلیل و طراحی به‌روز و تأییدشده وجود دارد؟',
     'boolean', TRUE, 2.00, 'وجود مستند نسخه‌دار و تأییدشده در سامانه', 'ANALYST', 0, TRUE,
     'seed', TIMESTAMP '2026-11-01 10:10:00', 'seed', TIMESTAMP '2026-11-01 10:10:00'),
    ('25252525-0000-0000-0000-000000000002', '23232323-0000-0000-0000-000000000001',
     '24242424-0000-0000-0000-000000000001',
     'وضعیت به‌روزرسانی مستندات کاربری چگونه است؟',
     'choice', TRUE, 1.00, 'حداقل امتیاز گزینه «کامل»', 'SOFTWARE_OWNER', 1, TRUE,
     'seed', TIMESTAMP '2026-11-01 10:10:00', 'seed', TIMESTAMP '2026-11-01 10:10:00'),
    ('25252525-0000-0000-0000-000000000003', '23232323-0000-0000-0000-000000000001',
     '24242424-0000-0000-0000-000000000002',
     'آیا معماری نرم‌افزار مستند و ماژول‌ها مشخص شده‌اند؟',
     'boolean', TRUE, 2.00, 'مستند معماری و نمودار ماژول‌ها موجود باشد', 'ARCHITECT', 2, TRUE,
     'seed', TIMESTAMP '2026-11-01 10:10:00', 'seed', TIMESTAMP '2026-11-01 10:10:00'),
    ('25252525-0000-0000-0000-000000000004', '23232323-0000-0000-0000-000000000002',
     '24242424-0000-0000-0000-000000000003',
     'آیا احراز هویت و کنترل دسترسی مبتنی بر نقش پیاده‌سازی شده است؟',
     'boolean', TRUE, 2.00, 'کنترل دسترسی در همه سرویس‌ها فعال باشد', 'SECURITY_EXPERT', 0, TRUE,
     'seed', TIMESTAMP '2026-11-02 10:10:00', 'seed', TIMESTAMP '2026-11-02 10:10:00'),
    ('25252525-0000-0000-0000-000000000005', '23232323-0000-0000-0000-000000000002',
     '24242424-0000-0000-0000-000000000004',
     'آیا پشتیبان‌گیری دوره‌ای و آزمون بازیابی اجرا می‌شود؟',
     'choice', TRUE, 1.50, 'وجود گزارش آزمون بازیابی دوره‌ای', 'ADMIN', 1, TRUE,
     'seed', TIMESTAMP '2026-11-02 10:10:00', 'seed', TIMESTAMP '2026-11-02 10:10:00')
ON CONFLICT (id) DO UPDATE SET
    template_version_id = EXCLUDED.template_version_id,
    category_id = EXCLUDED.category_id,
    question_text = EXCLUDED.question_text,
    answer_type = EXCLUDED.answer_type,
    is_required = EXCLUDED.is_required,
    weight = EXCLUDED.weight,
    acceptance_criteria = EXCLUDED.acceptance_criteria,
    responsible_role = EXCLUDED.responsible_role,
    display_order = EXCLUDED.display_order,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

INSERT INTO checklist_option (
    id, question_id, option_text, score, display_order, is_active,
    created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('26262626-0000-0000-0000-000000000001', '25252525-0000-0000-0000-000000000002',
     'کامل و به‌روز', 100.00, 0, TRUE,
     'seed', TIMESTAMP '2026-11-01 10:12:00', 'seed', TIMESTAMP '2026-11-01 10:12:00'),
    ('26262626-0000-0000-0000-000000000002', '25252525-0000-0000-0000-000000000002',
     'ناقص', 50.00, 1, TRUE,
     'seed', TIMESTAMP '2026-11-01 10:12:00', 'seed', TIMESTAMP '2026-11-01 10:12:00'),
    ('26262626-0000-0000-0000-000000000003', '25252525-0000-0000-0000-000000000002',
     'وجود ندارد', 0.00, 2, TRUE,
     'seed', TIMESTAMP '2026-11-01 10:12:00', 'seed', TIMESTAMP '2026-11-01 10:12:00'),
    ('26262626-0000-0000-0000-000000000004', '25252525-0000-0000-0000-000000000005',
     'بله، با گزارش آزمون', 100.00, 0, TRUE,
     'seed', TIMESTAMP '2026-11-02 10:12:00', 'seed', TIMESTAMP '2026-11-02 10:12:00'),
    ('26262626-0000-0000-0000-000000000005', '25252525-0000-0000-0000-000000000005',
     'برنامه‌ریزی‌شده اما اجرا نشده', 30.00, 1, TRUE,
     'seed', TIMESTAMP '2026-11-02 10:12:00', 'seed', TIMESTAMP '2026-11-02 10:12:00')
ON CONFLICT (id) DO UPDATE SET
    question_id = EXCLUDED.question_id,
    option_text = EXCLUDED.option_text,
    score = EXCLUDED.score,
    display_order = EXCLUDED.display_order,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

-- ---------------------------------------------------------------------------
-- Technology catalog and software assignments
-- ---------------------------------------------------------------------------
INSERT INTO technology_catalog (
    id, name, category, recommended_version, support_status, end_of_support_date, is_active,
    created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('31313131-0000-0000-0000-000000000001', 'Java', 'platform', '17 LTS', 'supported', DATE '2030-12-31', TRUE,
     'seed', TIMESTAMP '2026-11-01 11:00:00', 'seed', TIMESTAMP '2026-11-01 11:00:00'),
    ('31313131-0000-0000-0000-000000000002', 'Spring Boot', 'framework', '3.4.3', 'supported', DATE '2027-12-31', TRUE,
     'seed', TIMESTAMP '2026-11-01 11:00:00', 'seed', TIMESTAMP '2026-11-01 11:00:00'),
    ('31313131-0000-0000-0000-000000000003', 'Angular', 'framework', '22.3', 'supported', DATE '2027-11-30', TRUE,
     'seed', TIMESTAMP '2026-11-01 11:00:00', 'seed', TIMESTAMP '2026-11-01 11:00:00'),
    ('31313131-0000-0000-0000-000000000004', 'PostgreSQL', 'database', '15', 'supported', DATE '2029-11-30', TRUE,
     'seed', TIMESTAMP '2026-11-01 11:00:00', 'seed', TIMESTAMP '2026-11-01 11:00:00'),
    ('31313131-0000-0000-0000-000000000005', 'Docker', 'platform', '27', 'supported', DATE '2028-12-31', TRUE,
     'seed', TIMESTAMP '2026-11-01 11:00:00', 'seed', TIMESTAMP '2026-11-01 11:00:00')
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    category = EXCLUDED.category,
    recommended_version = EXCLUDED.recommended_version,
    support_status = EXCLUDED.support_status,
    end_of_support_date = EXCLUDED.end_of_support_date,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

INSERT INTO software_technology (
    id, software_id, technology_id, version_used, usage_description, target_upgrade_version, is_active,
    created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('32323232-0000-0000-0000-000000000001', '11111111-0000-0000-0000-000000000001', '31313131-0000-0000-0000-000000000001', '17', 'زبان پیاده‌سازی سرویس‌های مالی', '17 LTS', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000002', '11111111-0000-0000-0000-000000000001', '31313131-0000-0000-0000-000000000002', '3.4.3', 'چارچوب سرویس‌های REST', '3.4.x', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000003', '11111111-0000-0000-0000-000000000001', '31313131-0000-0000-0000-000000000004', '15', 'پایگاه داده اصلی سامانه', '15', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000004', '11111111-0000-0000-0000-000000000002', '31313131-0000-0000-0000-000000000003', '22.3', 'رابط کاربری وب', '22.3', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000005', '11111111-0000-0000-0000-000000000002', '31313131-0000-0000-0000-000000000001', '17', 'زبان سرویس‌های اداری', '17 LTS', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000006', '11111111-0000-0000-0000-000000000002', '31313131-0000-0000-0000-000000000002', '3.4.3', 'چارچوب سرویس‌های REST', '3.4.x', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000007', '11111111-0000-0000-0000-000000000002', '31313131-0000-0000-0000-000000000004', '15', 'پایگاه داده اصلی سامانه', '15', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000008', '11111111-0000-0000-0000-000000000003', '31313131-0000-0000-0000-000000000003', '22.3', 'رابط کاربری وب', '22.3', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000009', '11111111-0000-0000-0000-000000000003', '31313131-0000-0000-0000-000000000001', '17', 'زبان سرویس‌های منابع انسانی', '17 LTS', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000010', '11111111-0000-0000-0000-000000000003', '31313131-0000-0000-0000-000000000004', '15', 'پایگاه داده اصلی سامانه', '15', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000011', '11111111-0000-0000-0000-000000000004', '31313131-0000-0000-0000-000000000001', '17', 'زبان سرویس‌های پایش', '17 LTS', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000012', '11111111-0000-0000-0000-000000000004', '31313131-0000-0000-0000-000000000002', '3.4.3', 'چارچوب سرویس‌های پایش', '3.4.x', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000013', '11111111-0000-0000-0000-000000000004', '31313131-0000-0000-0000-000000000004', '15', 'پایگاه داده پایش', '15', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000014', '11111111-0000-0000-0000-000000000004', '31313131-0000-0000-0000-000000000005', '27', 'استقرار کانتینری سرویس‌ها', '27', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000015', '11111111-0000-0000-0000-000000000005', '31313131-0000-0000-0000-000000000003', '22.3', 'رابط کاربری خدمات شهروندی', '22.3', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000016', '11111111-0000-0000-0000-000000000005', '31313131-0000-0000-0000-000000000001', '17', 'زبان سرویس‌های خدمات', '17 LTS', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000017', '11111111-0000-0000-0000-000000000005', '31313131-0000-0000-0000-000000000002', '3.4.3', 'چارچوب سرویس‌های خدمات', '3.4.x', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000018', '11111111-0000-0000-0000-000000000006', '31313131-0000-0000-0000-000000000001', '8', 'زبان پیاده‌سازی نسخه قدیمی', '17 LTS', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000019', '11111111-0000-0000-0000-000000000006', '31313131-0000-0000-0000-000000000004', '12', 'پایگاه داده نسخه قدیمی', '15', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000020', '11111111-0000-0000-0000-000000000009', '31313131-0000-0000-0000-000000000003', '22.3', 'رابط کاربری قراردادها', '22.3', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00'),
    ('32323232-0000-0000-0000-000000000021', '11111111-0000-0000-0000-000000000009', '31313131-0000-0000-0000-000000000001', '17', 'زبان سرویس‌های قراردادها', '17 LTS', TRUE, 'seed', TIMESTAMP '2026-11-01 11:10:00', 'seed', TIMESTAMP '2026-11-01 11:10:00')
ON CONFLICT (id) DO UPDATE SET
    software_id = EXCLUDED.software_id,
    technology_id = EXCLUDED.technology_id,
    version_used = EXCLUDED.version_used,
    usage_description = EXCLUDED.usage_description,
    target_upgrade_version = EXCLUDED.target_upgrade_version,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

-- ---------------------------------------------------------------------------
-- Risks (open high risks, medium risks, and closed/mitigated samples)
-- ---------------------------------------------------------------------------
INSERT INTO risks (id, title, description, risk_score, category, status, detected_date, mitigation_date, software_id) VALUES
    (9001, 'ریسک امنیتی نقص کنترل دسترسی', 'وجود مسیرهای بدون کنترل نقش در برخی سرویس‌های قدیمی.', 0.92, 'security', 'OPEN', DATE '2026-11-15', DATE '2026-12-30', '11111111-0000-0000-0000-000000000001'),
    (9002, 'ریسک فنی وابستگی به نسخه قدیمی جاوا', 'برخی سرویس‌ها هنوز روی Java 8 اجرا می‌شوند و پشتیبانی آن پایان یافته است.', 0.85, 'technical', 'IN_PROGRESS', DATE '2026-11-20', DATE '2027-01-31', '11111111-0000-0000-0000-000000000003'),
    (9003, 'ریسک عملکردی زمان پاسخ گزارش‌ها', 'کندی گزارش‌های مدیریتی در ساعات اوج بار.', 0.78, 'performance', 'OPEN', DATE '2026-11-25', DATE '2027-02-15', '11111111-0000-0000-0000-000000000002'),
    (9004, 'ریسک متوسط کمبود مستندات کاربری', 'مستندات کاربری برخی ماژول‌ها به‌روز نیست.', 0.55, 'governance', 'OPEN', DATE '2026-11-28', DATE '2027-03-01', '11111111-0000-0000-0000-000000000005'),
    (9005, 'ریسک بسته‌شده پشتیبان‌گیری', 'عدم اجرای منظم پشتیبان‌گیری که رفع شده است.', 0.90, 'operations', 'CLOSED', DATE '2026-10-01', DATE '2026-11-01', '11111111-0000-0000-0000-000000000004'),
    (9006, 'ریسک کاهش‌یافته توقف سرویس میدانی', 'ریسک توقف سرویس پشتیبانی میدانی با تصمیم جایگزینی کاهش یافت.', 0.72, 'operations', 'MITIGATED', DATE '2026-10-10', DATE '2026-11-10', '11111111-0000-0000-0000-000000000008')
ON CONFLICT (id) DO UPDATE SET
    title = EXCLUDED.title,
    description = EXCLUDED.description,
    risk_score = EXCLUDED.risk_score,
    category = EXCLUDED.category,
    status = EXCLUDED.status,
    detected_date = EXCLUDED.detected_date,
    mitigation_date = EXCLUDED.mitigation_date,
    software_id = EXCLUDED.software_id;

-- ---------------------------------------------------------------------------
-- Technical debt items
-- ---------------------------------------------------------------------------
INSERT INTO technical_debt (
    id, software_id, title, description, debt_type, technical_impact, estimated_fix_cost,
    priority, owner, plan_date, status, is_active,
    created_by, created_date, last_modified_by, last_modified_date
) VALUES
    ('33333333-0000-0000-0000-000000000001', '11111111-0000-0000-0000-000000000001',
     'ارتقای فریم‌ورک جاوا', 'ارتقای سرویس‌های مالی به Java 17 و Spring Boot 3.', 'UPGRADE',
     'پایان پشتیبانی امنیتی نسخه فعلی و افزایش هزینه نگهداشت.', 850000000.00,
     'HIGH', 'تیم توسعه مالی', DATE '2027-02-01', 'IN_PROGRESS', TRUE,
     'seed', TIMESTAMP '2026-11-15 09:00:00', 'seed', TIMESTAMP '2026-11-15 09:00:00'),
    ('33333333-0000-0000-0000-000000000002', '11111111-0000-0000-0000-000000000002',
     'افزایش پوشش تست خودکار سرویس اسناد', 'پوشش تست یکپارچه سرویس اسناد کمتر از حد هدف است.', 'TESTING',
     'احتمال بروز خطای رگرسیون در تغییرات آینده.', 120000000.00,
     'MEDIUM', 'تیم تضمین کیفیت', DATE '2027-01-15', 'OPEN', TRUE,
     'seed', TIMESTAMP '2026-11-16 09:00:00', 'seed', TIMESTAMP '2026-11-16 09:00:00'),
    ('33333333-0000-0000-0000-000000000003', '11111111-0000-0000-0000-000000000003',
     'حذف کدهای تکراری ماژول حضور و غیاب', 'بازآرایی کدهای تکراری و کاهش پیچیدگی نگهداشت.', 'CODE_QUALITY',
     'کاهش سرعت توسعه و افزایش ریسک خطا در تغییرات.', 80000000.00,
     'LOW', 'تیم منابع انسانی', DATE '2027-03-01', 'OPEN', TRUE,
     'seed', TIMESTAMP '2026-11-17 09:00:00', 'seed', TIMESTAMP '2026-11-17 09:00:00'),
    ('33333333-0000-0000-0000-000000000004', '11111111-0000-0000-0000-000000000004',
     'به‌روزرسانی کتابخانه پایش', 'به‌روزرسانی کتابخانه جمع‌آوری متریک‌ها به نسخه پایدار.', 'SECURITY',
     'رفع آسیب‌پذیری‌های شناخته‌شده کتابخانه.', 45000000.00,
     'HIGH', 'تیم زیرساخت', DATE '2026-12-20', 'OPEN', TRUE,
     'seed', TIMESTAMP '2026-11-18 09:00:00', 'seed', TIMESTAMP '2026-11-18 09:00:00'),
    ('33333333-0000-0000-0000-000000000005', '11111111-0000-0000-0000-000000000006',
     'بازنشستگی سرویس قدیمی حضور و غیاب', 'خاموش‌سازی سرویس قدیمی و آرشیو داده‌های آن.', 'DECOMMISSION',
     'کاهش هزینه زیرساخت و ریسک امنیتی سرویس پشتیبانی‌نشده.', 30000000.00,
     'MEDIUM', 'تیم منابع انسانی', DATE '2026-11-30', 'RESOLVED', TRUE,
     'seed', TIMESTAMP '2026-11-19 09:00:00', 'seed', TIMESTAMP '2026-11-19 09:00:00')
ON CONFLICT (id) DO UPDATE SET
    software_id = EXCLUDED.software_id,
    title = EXCLUDED.title,
    description = EXCLUDED.description,
    debt_type = EXCLUDED.debt_type,
    technical_impact = EXCLUDED.technical_impact,
    estimated_fix_cost = EXCLUDED.estimated_fix_cost,
    priority = EXCLUDED.priority,
    owner = EXCLUDED.owner,
    plan_date = EXCLUDED.plan_date,
    status = EXCLUDED.status,
    is_active = TRUE,
    last_modified_by = EXCLUDED.last_modified_by,
    last_modified_date = EXCLUDED.last_modified_date;

-- Keep sequences ahead of seeded identifiers so new API-created records never collide.
SELECT setval(
    'software_code_seq',
    GREATEST(
        (SELECT COALESCE(MAX(CAST(regexp_replace(code, '[^0-9]', '', 'g') AS BIGINT)), 1) FROM software),
        (SELECT last_value FROM software_code_seq)
    ),
    TRUE
);

SELECT setval(
    pg_get_serial_sequence('risks', 'id'),
    GREATEST(
        (SELECT COALESCE(MAX(id), 1) FROM risks),
        (SELECT last_value FROM risks_id_seq)
    ),
    TRUE
);

COMMIT;
