# ۸. فازهای اجرایی

بر اساس تحلیل نیازمندی‌ها و استک Angular + Java + PostgreSQL، پروژه در ۶ فاز اصلی به‌همراه بسته‌های مستمر مدیریت و تضمین کیفیت اجرا می‌شود. خط پایه نسخه ۲٫۰ شامل ۹۰ تسک (۸۰ تسک محصولی و ۱۰ تسک مستمر) و ۳۴۷ نفرروز است و تاریخ شروع آن ۱۴۰۵/۱۰/۰۱ (۲۰۲۶-۱۲-۲۲) است.

> **نکته مهم:** هر تسک در زیر مربوط به یک فاز است. وقتی تسک انجام شد:
> 1. تیک `[x]` را در `00_PROGRESS_DASHBOARD.md` بزنید.
> 2. یک کامیت مجزا در گیت مطابق `GIT_COMMIT_CONVENTION.md` بزنید.
> 3. وضعیت را در گزارش هفتگی (`PM-01`) به‌روز کنید.
>
> **نمای ساختاری:** تجزیه فازها به بسته‌های کاری، وابستگی‌ها، برآورد نفرروز، ماتریس مسئولیت و تحلیل شکاف در [`13_wbs.md`](./13_wbs.md) آمده است. نگاشت کامل هر ۹۰ تسک در پیوست ۱۳.۱۳ همان سند قرار دارد.

---

## فاز صفر: تحلیل، طراحی و آماده‌سازی محیط (هفته ۱ تا ۴ — ۴۱ نفرروز)

### فعالیت‌ها
- [x] S0-01 شناسایی ذی‌نفعان و مالکان نرم‌افزار → `feat(scope): identify stakeholders and software owners`
- [x] S0-02 بررسی و مستندسازی فرآیند فعلی ثبت شناسنامه → `feat(scope): document current as-is process`
- [x] S0-03 تدوین قالب شناسنامه نرم‌افزار → `feat(scope): add software passport template`
- [x] S0-04 تدوین چک‌لیست استاندارد تحلیل و طراحی → `feat(scope): add standard checklist template`
- [x] S0-05 تعیین مدل ارزیابی و امتیازدهی → `feat(scope): define evaluation scoring model`
- [x] S0-06 تعیین نقش‌ها و سطوح دسترسی (RBAC) → `feat(scope): define RBAC roles and permissions`
- [x] S0-07 طراحی مدل داده و ERD PostgreSQL → `feat(scope): design ERD and data model`
- [x] S0-08 طراحی قراردادهای API (REST) → `feat(scope): design API contracts`
- [x] S0-09 تعیین استراتژی نسخه‌بندی چک‌لیست و مستندات → `feat(scope): define versioning strategy`
- [x] S0-10 تهیه و تأیید SRS نهایی → `docs(scope): finalize SRS document`
- [x] S0-11 آماده‌سازی محیط توسعه (Dev) شامل PostgreSQL در Docker → `chore(scope): setup dev environment with Docker`
- [x] S0-12 ایجاد مخزن کد (بدون CI/CD در این فاز) → `chore(scope): init git repo (no CI/CD yet)`

### خروجی
SRS، ERD، قراردادهای API، مدل گردش کار، قالب شناسنامه، قالب چک‌لیست و استاندارد ارزیابی. دروازه خروج: `G0 / MS-01`.

---

## فاز اول: هسته بک‌اند و پایگاه داده (هفته ۴ تا ۱۱ — ۸۳ نفرروز)

### فعالیت‌ها
- [x] B1-00 راه‌اندازی اسکلت چندماژولی Maven و Docker Compose توسعه → `chore(backend): scaffold multi-module project and dev docker compose`
- [x] B1-01 پیاده‌سازی ماژول `identity-access` (کاربران، نقش‌ها، SSO) → `feat(identity): implement user, role, and SSO module`
- [x] B1-02 پیاده‌سازی ماژول `software-management` (CRUD شناسنامه) → `feat(software): implement software CRUD`
- [x] B1-03 اختصاص کد یکتا به هر نرم‌افزار → `feat(software): implement unique software code generation`
- [x] B1-04 مدیریت نسخه‌های نرم‌افزار → `feat(software): implement software versioning`
- [x] B1-05 پیاده‌سازی ماژول `technology-management` (کاتالوگ فناوری) → `feat(technology): implement technology catalog`
- [x] B1-06 پیاده‌سازی ماژول `infrastructure-management` (محیط، سرور) → `feat(infra): implement environment and server module`
- [x] B1-07 پیاده‌سازی ماژول `document-management` (بارگذاری، نسخه‌بندی، ذخیره فایل در دیتابیس) → `feat(document): implement document upload to DB`
- [x] B1-08 پیاده‌سازی ماژول `audit-management` (تاریخچه تغییرات) → `feat(audit): implement change history tracking`
- [x] B1-09 پیکربندی امنیت Spring Security OAuth2 + RBAC → `sec(security): configure OAuth2 and RBAC`
- [x] B1-10 ایجاد migrationهای دیتابیس (Flyway/Liquibase) شامل جدول `document_version` → `chore(db): add initial database migrations`
- [x] B1-11 تست یکپارچه بک‌اند با PostgreSQL → `test(backend): integration tests with PostgreSQL`
- [x] B1-12 تولید اسناد Swagger/OpenAPI → `docs(api): generate Swagger documentation`
- [x] B1-13 Code Review ماژول‌های بک‌اند → `chore(backend): code review backend modules`
- [x] B1-14 جمع‌بندی و آماده‌سازی برای اتصال فرانت‌اند → `chore(backend): prepare for frontend integration`
- [x] B1-15 قالب و نسخه‌بندی چک‌لیست پویا (بک‌اند) → `feat(checklist): implement checklist template and versioning`
- [x] B1-16 ثبت پاسخ، شاهد و محاسبه امتیاز (بک‌اند) → `feat(checklist): implement response, evidence, and scoring`
- [x] B1-17 ثبت فرم‌های تحلیل و طراحی (۱۱ دسته‌بندی — بک‌اند) → `feat(analysis): implement analysis and design APIs`

### خروجی
نسخه اولیه قابل استفاده بک‌اند برای ثبت شناسنامه‌ها، چک‌لیست، تحلیل و طراحی و پایگاه داده PostgreSQL. دروازه خروج: `G1 / MS-02`.

---

## فاز دوم: هسته فرانت‌اند و چک‌لیست (هفته ۸ تا ۱۵ — ۴۴ نفرروز)

### فعالیت‌ها
- [x] F2-01 پیاده‌سازی پایه Angular (Core، Shared، Auth، Routing) → `feat(frontend): setup Angular core, auth, routing`
- [x] F2-02 اتصال به SSO و مدیریت توکن در فرانت‌اند → `feat(frontend): integrate SSO and token management`
- [x] F2-03 پیاده‌سازی صفحات شناسنامه (CRUD نرم‌افزار) → `feat(frontend): implement software profile CRUD pages`
- [x] F2-04 پیاده‌سازی موتور چک‌لیست پویا (قالب و سؤال) → `feat(checklist): implement dynamic checklist engine`
- [x] F2-05 پیاده‌سازی فرم پاسخ و بارگذاری شاهد (Evidence) → `feat(checklist): implement response and evidence upload`
- [x] F2-06 پیاده‌سازی فرم‌های تحلیل و طراحی (۱۱ دسته‌بندی) → `feat(analysis): implement analysis and design forms`
- [x] F2-07 اتصال HttpClient Interceptor به APIهای بک‌اند → `chore(frontend): connect HTTP interceptor to backend`
- [x] F2-08 اعتبارسنجی فرم‌ها و مدیریت خطا → `fix(frontend): add form validation and error handling`
- [x] F2-09 پیاده‌سازی داشبورد اولیه (کارت‌های آماری ساده) → `feat(dashboard): implement initial dashboard cards`
- [x] F2-10 تست UI/UX و Responsive → `test(frontend): UI/UX and responsive tests`
- [x] F2-11 Code Review فرانت‌اند → `chore(frontend): code review frontend modules`
- [x] F2-12 بهینه‌سازی Bundle Size و Lazy Loading → `perf(frontend): optimize bundle and lazy loading`

### خروجی
نسخه اولیه فرانت‌اند قابل اجرا در محیط توسعه شامل UI شناسنامه، چک‌لیست پویا و فرم‌های تحلیل. دروازه خروج: `G2 / MS-03`.

## فاز سوم: معماری، ریسک و وابستگی‌ها (هفته ۱۲ تا ۱۹ — ۵۸ نفرروز)

### فعالیت‌ها
- [x] A3-01 پیاده‌سازی ماژول `architecture-management` (معماری، ماژول، ADR) → `feat(architecture): implement architecture module`
- [x] A3-02 پیاده‌سازی ثبت وابستگی بین نرم‌افزارها → `feat(dependency): implement software dependency registration`
- [x] A3-03 نمایش نقشه وابستگی نرم‌افزارها (Impact Analysis) → `feat(dependency): implement dependency graph view`
- [x] A3-04 پیاده‌سازی ماژول `risk-management` (ریسک، Risk Score) → `feat(risk): implement risk management module`
- [x] A3-05 پیاده‌سازی ماژول `technical-debt` (بدهی فنی) → `feat(risk): implement technical debt module`
- [x] A3-06 پیاده‌سازی گردش کار و وظایف تأییدیه (Workflow) → `feat(workflow): implement workflow and task assignment`
- [x] A3-07 پیاده‌سازی بازبینی و اصلاح (Software Review) → `feat(workflow): implement review and correction cycle`
- [x] A3-08 تست یکپارچه سرتاسری بک‌اند و فرانت‌اند → `test(integration): end-to-end integration tests`
- [x] A3-09 بهینه‌سازی کوئری‌های PostgreSQL و ایندکس‌گذاری → `perf(db): optimize queries and add indexes`
- [x] A3-10 رفع باگ‌های بحرانی کشف‌شده در فاز سه → `fix(all): fix critical bugs from phase 3`
- [x] A3-11 بک‌اند زمان‌بندی و یادآوری بازبینی دوره‌ای → `feat(workflow): implement periodic review scheduling and reminders`
- [x] A3-12 فرانت‌اند صفحه و اعلان بازبینی دوره‌ای → `feat(frontend): implement periodic review page and notifications`

### خروجی
ابزار تحلیل فنی سبد نرم‌افزارها، گردش کار تأیید و اصلاح و قابلیت بازبینی دوره‌ای. دروازه خروج: `G3 / MS-04`.

---

## فاز چهارم: داشبورد و گزارش‌ها (هفته ۱۶ تا ۲۲ — ۳۴ نفرروز)

### فعالیت‌ها
- [x] R4-01B داشبورد مدیریتی — APIهای تجمیعی بک‌اند → `feat(dashboard): implement dashboard aggregation APIs`
- [x] R4-01F داشبورد مدیریتی — صفحه و نمودارهای فرانت‌اند → `feat(frontend): implement management dashboard UI`
- [x] R4-02B گزارش‌های تحلیلی — APIهای بک‌اند → `feat(report): implement analytical report APIs`
- [x] R4-02F گزارش‌های تحلیلی — صفحه و فیلترهای فرانت‌اند → `feat(frontend): implement analytical report pages`
- [x] R4-03B گزارش ریسک و بدهی فنی — APIهای بک‌اند → `feat(report): implement risk and technical debt report APIs`
- [x] R4-03F گزارش ریسک و بدهی فنی — صفحه فرانت‌اند → `feat(frontend): implement risk and debt report pages`
- [x] R4-04B خروجی Excel — سرویس تولید فایل بک‌اند → `feat(report): implement Excel export service`
- [x] R4-04F خروجی Excel — اتصال و دانلود در فرانت‌اند → `feat(frontend): add Excel export download flow`
- [x] R4-05B خروجی PDF — سرویس تولید فایل بک‌اند → `feat(report): implement PDF export service`
- [x] R4-05F خروجی PDF — اتصال و دانلود در فرانت‌اند → `feat(frontend): add PDF export download flow`
- [x] R4-06B بهینه‌سازی کوئری‌ها و ایندکس‌های داشبورد — بک‌اند → `perf(report): optimize dashboard queries and indexes`
- [x] R4-06F بهینه‌سازی عملکرد و بارگذاری داشبورد — فرانت‌اند → `perf(frontend): optimize dashboard loading performance`
- [x] R4-07 تست گزارش‌ها و داشبورد → `test(report): test dashboard and reports`
- [x] R4-08 جمع‌بندی و آماده‌سازی برای UAT → `chore(report): prepare for UAT`

### خروجی
نسخه عملیاتی کامل (MVP) با داشبوردها و گزارش‌های مدیریتی و خروجی Excel/PDF. دروازه خروج: `G4 / MS-05`.

---

## فاز پنجم: تست، استقرار و پایلوت (هفته ۱۹ تا ۲۶ — ۵۵ نفرروز)

### فعالیت‌ها
- [x] P5-01 تست واحد (Unit Test) بک‌اند و فرانت‌اند → `test(all): run unit tests`
- [x] P5-02 تست یکپارچه (Integration Test) → `test(all): run integration tests`
- [x] P5-03 تست E2E با Cypress → `test(e2e): run Cypress E2E tests`
- [x] P5-04 تست پذیرش کاربر (UAT) با نمایندگان واحدها → `test(uat): conduct user acceptance testing`
- [x] P5-05 استقرار در محیط تولید (Production) با PostgreSQL → `ops(deploy): deploy to production`
- [x] P5-06 آموزش کاربران نهایی و مالکان نرم‌افزارها → `docs(training): user training completed`
- [x] P5-07 اجرای پایلوت با ۵ تا ۱۰ نرم‌افزار منتخب → `ops(pilot): run pilot with 5-10 software`
- [x] P5-08 جمع‌آوری بازخورد و اصلاحات نهایی → `fix(all): apply pilot feedback fixes`
- [x] P5-09 گزارش نهایی و امضای تحویل پروژه → `docs(project): final delivery sign-off`
- [x] P5-10 راه‌اندازی بکاپ، لاگ مرکزی و پایش عملیاتی → `ops(monitoring): setup backup, centralized logging, and monitoring`
- [x] P5-11 تست نفوذ و بازبینی امنیتی پیش از انتشار → `sec(security): run penetration test and security review`
- [x] P5-12 تدوین راهنمای کاربری و راهنمای عملیاتی → `docs(project): add user and operations guides`

### خروجی
سامانه در Production اجراشده، گزارش تست نفوذ، صورت‌جلسه UAT، راهنمای کاربری و عملیاتی، بکاپ و پایش فعال و گزارش پایلوت. دروازه خروج: `G5 / MS-06`.

---

## بسته‌های مستمر: مدیریت پروژه و تضمین کیفیت (هفته ۱ تا ۲۶ — ۳۲ نفرروز)

### فعالیت‌ها
- [x] PM-01 گزارش هفتگی وضعیت به مدیر پروژه → `docs(pm): publish weekly status report`
- [x] PM-02 گزارش ماهانه به مدیر سبد و مدیر فناوری اطلاعات → `docs(pm): publish monthly portfolio report`
- [x] PM-03 گزارش پایان فاز و برگزاری دروازه فاز → `docs(pm): hold phase gate review`
- [x] PM-04 نگهداشت و به‌روزرسانی رجیستر ریسک → `docs(pm): update risk register`
- [x] PM-05 ثبت و پیگیری مسائل باز (Issues) → `docs(pm): update open issues log`
- [x] PM-06 مدیریت درخواست‌های تغییر دامنه → `docs(pm): process change request`
- [x] PM-07 مدیریت نسخه اسناد و برچسب‌های انتشار → `docs(pm): release document version`
- [x] PM-08 بازبینی دوره‌ای خروجی‌های فازها → `docs(qa): review phase deliverables`
- [x] PM-09 ممیزی انطباق با DoD و کنوانسیون کامیت → `docs(qa): audit DoD and commit compliance`
- [x] PM-10 به‌روزرسانی داشبورد پیشرفت و WBS → `docs(pm): update progress dashboard and WBS`

### خروجی
گزارش‌های دوره‌ای، رجیستر ریسک به‌روز، سوابق کنترل تغییر و ممیزی انطباق DoD در تمام دروازه‌های فاز.

---

## خلاصه زمان‌بندی

| فاز | بازه هفته | تاریخ شمسی | نفرروز | تعداد تسک | وضعیت |
|------|:---:|:---:|:---:|:---:|------|
| فاز صفر | ۱ تا ۴ | ۱۴۰۵/۱۰/۰۱ تا ۱۰/۲۸ | ۴۱ | ۱۲ | `[x]` تکمیل شده |
| فاز اول | ۴ تا ۱۱ | ۱۴۰۵/۱۰/۲۲ تا ۱۲/۱۸ | ۸۳ | ۱۸ | `[x]` تکمیل شده |
| فاز دوم | ۸ تا ۱۵ | ۱۴۰۵/۱۱/۲۰ تا ۱۴۰۶/۰۱/۱۶ | ۴۴ | ۱۲ | `[x]` تکمیل شده |
| فاز سوم | ۱۲ تا ۱۹ | ۱۴۰۵/۱۲/۱۹ تا ۱۴۰۶/۰۲/۱۳ | ۵۸ | ۱۲ | `[x]` تکمیل شده |
| فاز چهارم | ۱۶ تا ۲۲ | ۱۴۰۶/۰۱/۱۷ تا ۰۳/۰۳ | ۳۴ | ۱۴ | `[x]` تکمیل شده |
| فاز پنجم | ۱۹ تا ۲۶ | ۱۴۰۶/۰۲/۰۷ تا ۱۴۰۶/۰۳/۳۱ | ۵۵ | ۱۲ | `[x]` تکمیل شده (۱۲ از ۱۲) |
| مستمر | ۱ تا ۲۶ | ۱۴۰۵/۱۰/۰۱ تا ۱۴۰۶/۰۳/۳۱ | ۳۲ | ۱۰ | `[x]` تکمیل شده (۱۰ از ۱۰) |
| **کل** | **۱ تا ۲۶** | **۱۴۰۵/۱۰/۰۱ تا ۱۴۰۶/۰۳/۳۱** | **۳۴۷** | **۹۰** | **۹۰ تسک از ۹۰ (۱۰۰٪ تسک؛ ۳۴۷ از ۳۴۷ نفرروز، ۱۰۰٪)** |

> **توجه ظرفیت:** با تیم تأییدشده ۴٫۵ نفره و بهره‌وری ۶۰٪، ظرفیت مفید ۲٫۷ FTE (۳۵۱ نفرروز) است و نرخ اشغال ۹۹٪ خواهد بود. توصیه می‌شود برای حفظ تاریخ‌های Milestone، ۰٫۵ تا ۱ FTE به نقش‌های بک‌اند/QA اضافه شود یا شکاف‌های `G-07` و `G-09` فعلاً در دامنه نمانند. جزئیات در `13_wbs.md` بخش ۱۳.۸ آمده است.
