# ۸. فازهای اجرایی

بر اساس تحلیل نیازمندی‌ها و استک Angular + Java + PostgreSQL، پروژه در ۶ فاز اصلی اجرا می‌شود.

> **نکته مهم:** هر تسک در زیر مربوط به یک فاز است. وقتی تسک انجام شد:
> 1. تیک `[x]` را در `00_PROGRESS_DASHBOARD.md` بزنید.
> 2. یک کامیت مجزا در گیت بزنید (در `GIT_COMMIT_CONVENTION.md` بخوانید).
>
> **نمای ساختاری:** تجزیه فازها به بسته‌های کاری، وابستگی‌ها، برآورد نفرروز و ماتریس مسئولیت در [`13_wbs.md`](./13_wbs.md) آمده است.

---

## فاز صفر: تحلیل، طراحی و آماده‌سازی محیط (۳–۴ هفته)

### فعالیت‌ها
- [ ] S0-01 شناسایی ذی‌نفعان و مالک‌های نرم‌افزار → `feat(scope): identify stakeholders`
- [ ] S0-02 بررسی فرآیندهای فعلی ثبت شناسانه → `feat(scope): document current as-is process`
- [ ] S0-03 تدوین الگو شناسانه نرم‌افزار → `feat(scope): add software passport template`
- [ ] S0-04 تدوین چک‌لیست استاندارد تحلیل و طراحی → `feat(scope): add standard checklist template`
- [ ] S0-05 تعیین مدل ارزیابی و امتیازدهی → `feat(scope): define evaluation scoring model`
- [ ] S0-06 تعیین نقش‌ها و سطوح دسترسی (RBAC) → `feat(scope): define RBAC roles`
- [ ] S0-07 طراحی مدل داده و ERD PostgreSQL → `feat(scope): design ERD`
- [ ] S0-08 طراحی 계약 APIها (REST) → `feat(scope): design API contracts`
- [ ] S0-09 تعیین استراتژی نسخه‌بندی چک‌لیست و مستندات → `feat(scope): define versioning strategy`
- [ ] S0-10 تهیه SRS نهایی → `docs(scope): finalize SRS document`
- [ ] S0-11 آماده‌سازی environment توسعه (Dev) + PostgreSQL در Docker → `chore(scope): setup dev environment with Docker PostgreSQL`
- [ ] S0-12 ایجاد ریپازیتوری کد (بدون CI/CD در این فاز) → `chore(scope): init git repo (no CI/CD yet)`

### خروجی
SRS، ERD، مدل گردش کار، قالب شناسانه، قالب چک‌لیست، استاندارد ارزیابی.

---

## فاز اول: هسته بک-André و پایگاه داده (۵–۷ هفته)

### فعالیت‌ها
- [ ] B1-01 پیاده‌سازی ماژول `identity-access` (کاربران، نقش‌ها، SSO) → `feat(identity): implement user, role, SSO`
- [ ] B1-02 پیاده‌سازی ماژول `software-management` (CRUD شناسانه) → `feat(software): implement software CRUD`
- [ ] B1-03 اختصاص کد یکتا به هر نرم‌افزار → `feat(software): implement unique software code`
- [ ] B1-04 پیاده‌سازی مدیریت نسخه‌های نرم‌افزار → `feat(software): implement software versioning`
- [ ] B1-05 پیاده‌سازی ماژول `technology-management` (کاتالوگ فناوری) → `feat(technology): implement tech catalog`
- [ ] B1-06 پیاده‌سازی ماژول `infrastructure-management` (محیط، سرور) → `feat(infra): implement environment/server`
- [ ] B1-07 پیاده‌سازی ماژول `document-management` (بارگذاری، نسخه‌بندی، ذخیره فایل در دیتابیس) → `feat(document): implement document upload to DB`
- [ ] B1-08 پیاده‌سازی ماژول `audit-management` (تاریخچه تغییرات) → `feat(audit): implement change history`
- [ ] B1-09 پیکربندی امنیت Spring Security OAuth2 + RBAC → `sec(security): configure OAuth2 and RBAC`
- [ ] B1-10 ایجاد migrationهای دیتابیس (Flyway/Liquibase) شامل جدول `document_version` برای ذخیره فایل در DB → `chore(db): add initial migrations incl. document_version`
- [ ] B1-11 تست یکپارچه بک-André با PostgreSQL → `test(backend): integration tests with PostgreSQL`
- [ ] B1-12 تولید اسناد Swagger/OpenAPI → `docs(api): generate Swagger documentation`
- [ ] B1-13 Code Review ماژول‌های بک-André → `chore(backend): code review`
- [ ] B1-14 tips نهایی و آماده‌سازی برای اتصال فرانت-André → `chore(backend): prepare frontend integration`

### خروجی
نسخه اولیه قابل استفاده برای ثبت شناسانه‌ها (Backend API) و دیتابیس PostgreSQL.

---

## فاز دوم: هسته فرانت-André و چک‌لیست (۴–۵ هفته)

### فعالیت‌ها
- [ ] F2-01 پیاده‌سازی پایه Angular (Core، Shared، Auth، Routing) → `feat(frontend): setup Angular core`
- [ ] F2-02 اتصال به SSO و مدیریت توکن در فرانت-André → `feat(frontend): integrate SSO`
- [ ] F2-03 پیاده‌سازی صفحات شناسانه (CRUD نرم‌افزار) → `feat(frontend): implement software profile CRUD`
- [ ] F2-04 پیاده‌سازی موتور چک‌لیست پویا (قالب و سوال) → `feat(checklist): implement dynamic engine`
- [ ] F2-05 پیاده‌سازی فرم پاسخ و بارگذاری شاهد (Evidence) → `feat(checklist): implement response/upload`
- [ ] F2-06 پیاده‌سازی فرم‌های تحلیل و طراحی (۱۱ دسته‌بندی) → `feat(analysis): implement analysis forms`
- [ ] F2-07 اتصال HttpClient Interceptor به APIهای بک-André → `chore(frontend): connect HTTP interceptor`
- [ ] F2-08 اعتبارسنجی فرم‌ها و مدیریت خطا → `fix(frontend): form validation`
- [ ] F2-09 پیاده‌سازی داشبورد اولیه (tallyهای ساده) → `feat(dashboard): initial cards`
- [ ] F2-10 تست UI/UX و Responsive → `test(frontend): UI/UX tests`
- [ ] F2-11 Code Review فرانت-André → `chore(frontend): code review`
- [ ] F2-12 بهینه‌سازی Bundle Size و Lazy Loading → `perf(frontend): optimize bundle`

### خروجی
نسخه اولیه فرانت-André قابل اجرا در محیط توسعه.

---

## فاز سوم: معماری، ریسک و وابستگی‌ها (۳–۴ هفته)

### فعالیت‌ها
- [ ] A3-01 پیاده‌سازی ماژول `architecture-management` → `feat(architecture): implement architecture module`
- [ ] A3-02 پیاده‌سازی ثبت وابستگی بین نرم‌افزارها → `feat(dependency): implement dependency registration`
- [ ] A3-03 نمایش نقشه وابستگی نرم‌افزارها (Impact Analysis) → `feat(dependency): implement dependency graph`
- [ ] A3-04 پیاده‌سازی ماژول `risk-management` → `feat(risk): implement risk module`
- [ ] A3-05 پیاده‌سازی ماژول `technical-debt` → `feat(risk): implement technical debt module`
- [ ] A3-06 پیاده‌سازی گردش کار و وظایف تاییدیه (Workflow) → `feat(workflow): implement workflow`
- [ ] A3-07 پیاده‌سازی بازبینی و اصلاح (Software Review) → `feat(workflow): implement review cycle`
- [ ] A3-08 peptideتست یکپارچه بین بک-André و فرانت-André → `test(integration): e2e tests`
- [ ] A3-09 بهینه‌سازی کوئری‌های PostgreSQL و اندیس‌گذاری → `perf(db): optimize queries`
- [ ] A3-10 رفع باگ‌های بحرانی descofter در فاز سوم → `fix(all): fix critical bugs`

### خروجی
ابزار تحلیل فنی سبد نرم‌افزارها و گردش کار تایید و اصلاح.

---

## فاز چهارم: داشبورد و گزارش‌ها (۲–۳ هفته)

### فعالیت‌ها
- [ ] R4-01 پیاده‌سازی داشبورد مدیریتی کامل → `feat(dashboard): full dashboard`
- [ ] R4-02 گزارش‌های تحلیلی (واحد، تکنولوژی، معماری) → `feat(report): analytical reports`
- [ ] R4-03 گزارش ریسک و بدهی فنی → `feat(report): risk/debt reports`
- [ ] R4-04 خروجی Excel → `feat(report): Excel export`
- [ ] R4-05 خروجی PDF → `feat(report): PDF export`
- [ ] R4-06 بهینه‌سازی عملکرد داشبورد → `perf(report): optimize queries`
- [ ] R4-07 تست گزارش‌ها و داشبورد → `test(report): dashboard tests`
- [ ] R4-08 tips نهایی و آماده‌سازی برای UAT → `chore(report): prepare UAT`

### خروجی
نسخه عملیاتی کامل (MVP) با داشبوردها و گزارش‌های مدیریتی.

---

## فاز پنجم: تست، استقرار و پایلوت (۲–۳ هفته)

### فعالیت‌ها
- [ ] P5-01 تست واحد (Unit Test) بک-André و فرانت-André → `test(all): unit tests`
- [ ] P5-02 تست یکپارچه (Integration Test) → `test(all): integration tests`
- [ ] P5-03 تست E2E با Cypress → `test(e2e): Cypress E2E`
- [ ] P5-04 تست پذیرش کاربر (UAT) → `test(uat): user acceptance testing`
- [ ] P5-05 استقرار در محیط تولید (Production) → `ops(deploy): deploy to prod`
- [ ] P5-06 آموزش کاربران نهایی و مالکان نرم‌افزارها → `docs(training): user training`
- [ ] P5-07 اجرا در پایلوت با ۵–۱۰ نرم‌افزار منتخب → `ops(pilot): run pilot`
- [ ] P5-08 جمع‌آوری بازخورد و اصلاحات نهایی → `fix(all): pilot feedback fixes`
- [ ] P5-09 گزارش نهایی و امضای تحویل پروژه → `docs(project): final sign-off`

### خروجی
سامانه در Production اجرا شده، گزارش UAT، راهنمای کاربری.

---

## خلاصه زمان‌بندی

| فاز | زمان تخمینی |状ت |
|------|-------------|-----|
| فاز صفر | ۳–۴ هفته | `[ ]` شروع نشده |
| فاز اول | ۵–۷ هفته | `[ ]` شروع نشده |
| فاز دوم | ۴–۵ هفته | `[ ]` شروع نشده |
| فاز سوم | ۳–۴ هفته | `[ ]` شروع نشده |
| فاز چهارم | ۲–۳ هفته | `[ ]` شروع نشده |
| فاز پنجم | ۲–۳ هفته | `[ ]` شروع نشده |
| **کل** | **۱۹–۲۶ هفته** | **۰٪ پیشرفت** |

> زمان‌بندی تخمینی است و بستگی به تعداد نیروی توسعه، پیچیدگی SSO، حجم مهاجرت اطلاعات و تست دارد.