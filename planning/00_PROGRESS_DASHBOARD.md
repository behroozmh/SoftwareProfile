# 📊 داشبورد پیشرفت اجرا - سامانه شناسانه نرم‌افزار

> **پروژه:** Software Portfolio, Inventory & Governance Management System  
> **استک:** Angular + Java Spring Boot + PostgreSQL  
> **نقش مسئول:** تحلیل‌گر سیستم  
> **نسخه:** 1.0  
> **تاریخ آغاز:** ۱۴۰۵/۰۹/۲۹
>
> **برنامه ساختاری:** [`13_wbs.md`](./13_wbs.md) — هر تسک این داشبورد در پیوست ۱۳.۱۳ به یک کد WBS، نفرروز و بسته کاری نگاشت شده است.

---

##legend

| علامت | معنی |
|:---:|------|
| `[ ]` | تسک انجام نشده (Todo) |
| `[~]` | تسک در حال اجرا (In Progress) |
| `[x]` | تسک انجام شده و کامیت شده (Done) |

> **قاعده:** هر تسک وقتی کلیه條件‌های «تعریف انجام شده» (DoD) را داشته باشد، تیک `[x]` زده می‌شود و یک **کامیت مجزا** در گیت ثبت می‌شود (دراصل conventions در فایل `GIT_COMMIT_CONVENTION.md`).

---

## پیشرفت کلی حسب فاز

| فاز | explain | تسک‌های انجام شده | کل تسک | پیشرفت |
|-----|---------|------------------|--------|---------|
| فاز صفر | تحلیل، طراحی و آماده‌سازی محیط | ۰ / ۱۲ | ۱۲ | ۰٪ |
| فاز اول | هسته بک-André و پایگاه داده | ۰ / ۱۴ | ۱۴ | ۰٪ |
| فاز دوم | هسته فرانت-André و چک‌لیست | ۰ / ۱۲ | ۱۲ | ۰٪ |
| فاز سوم | معماری، ریسک و وابستگی‌ها | ۰ / ۱۰ | ۱۰ | ۰٪ |
| فاز چهارم | داشبورد و گزارش‌ها | ۰ / ۸ | ۸ | ۰٪ |
| فاز پنجم | تست، استقرار و پایلوت | ۰ / ۹ | ۹ | ۰٪ |
| **کل** | | **۰ / ۶۵** | **۶۵** | **۰٪** |

---

## 🗂️ چک‌لیست تسک‌های فاز صفر: تحلیل و استانداردسازی (۳–۴ هفته)

| # | تسک | وضعیت | کامیت پیشنهادی | DoD (تعریف انجام شده) |
|---|-----|:----:|-----------------|----------------------|
| S0-01 | شناسایی ذی‌نفعان و مالک‌های نرم‌افزار | `[ ]` | `feat(scope): identify stakeholders and software owners` | لیست ذی‌نفعان در `01_project_overview.md` تایید شده |
| S0-02 | بررسی فرآیندهای فعلی ثبت شناسانه | `[ ]` | `feat(scope): document current as-is process` | اسناد فرآیند فعلی تهیه شده |
| S0-03 | تدوین الگو شناسانه نرم‌افزار | `[ ]` | `feat(scope): add software passport template` | قالب شناسانه نهایی و تایید شده |
| S0-04 | تدوین چک‌لیست استاندارد تحلیل و طراحی | `[ ]` | `feat(scope): add standard checklist template` | چک‌لیست ۱۱ دسته‌بندی تایید شده |
| S0-05 | تعیین مدل ارزیابی و punteggio | `[ ]` | `feat(scope): define evaluation scoring model` | فرمول امتیازدهی تایید شده |
| S0-06 | تعیین نقش‌ها و سطوح دسترسی (RBAC) | `[ ]` | `feat(scope): define RBAC roles and permissions` | matrica نقش‌ها نهایی شده |
| S0-07 | طراحی مدل داده و ERD PostgreSQL | `[ ]` | `feat(scope): design ERD and data model` | ERD در `04_database_design.md` تایید شده |
| S0-08 | طراحی 계약 APIها (REST) | `[ ]` | `feat(scope): design API contracts` | اسناد API در `07_api_specification.md` تایید شده |
| S0-09 | Determineing استراتژی نسخه‌بندی چک‌لیست و مستندات | `[ ]` | `feat(scope): define versioning strategy` | اصول نسخه‌بندی سند شده |
| S0-10 | تهیه SRS نهایی | `[ ]` | `docs(scope): finalize SRS document` | SRS امضا شده توسط تحلیل‌گر |
| S0-11 | آماده‌سازی environment توسعه (Dev) | `[ ]` | `chore(scope): setup dev environment` | PostgreSQL، Java، Node در Dev نصب شده |
| S0-12 | ایجاد ریپازیتوری کد (بدون CI/CD در این فاز) | `[ ]` | `chore(scope): init git repo (no CI/CD yet)` | ریپازیتوری ساخته شده |

---

## 🗂️ چک‌لیست تسک‌های فاز اول: هسته بک-André و پایگاه داده (۵–۷ هفته)

| # | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|-----|:----:|-----------------|-----|
| B1-01 | پیاده‌سازی ماژول `identity-access` (کاربران، نقش‌ها، SSO) | `[ ]` | `feat(identity): implement user, role, and SSO module` | ورود از طریق SSO قابل تست |
| B1-02 | پیاده‌سازی ماژول `software-management` (CRUD شناسانه) | `[ ]` | `feat(software): implement software CRUD` | ایجاد/خواندن/به‌روزرسانی/حذف منطقی شناسانه کار می‌کند |
| B1-03 | اختصاص کد یکتا به هر نرم‌افزار | `[ ]` | `feat(software): implement unique software code generation` | کد یکتا به صورت خودکار تولید می‌شود |
| B1-04 | پیاده‌سازی مدیریت نسخه‌های نرم‌افزار | `[ ]` | `feat(software): implement software versioning` | نسخه‌بندی شناسانه کار می‌کند |
| B1-05 | پیاده‌سازی ماژول `technology-management` (کاتالوگ فناوری) | `[ ]` | `feat(technology): implement technology catalog` | ثبت و جستجوی فناوری در کاتالوگ امکان‌پذیر |
| B1-06 | پیاده‌سازی ماژول `infrastructure-management` (محیط، سرور) | `[ ]` | `feat(infra): implement environment and server module` | ثبت محیط و سرور قابل انجام |
| B1-07 | پیاده‌سازی ماژول `document-management` (بارگذاری، نسخه‌بندی، ذخیره فایل در دیتابیس) | `[ ]` | `feat(document): implement document upload to DB` | بارگذاری فایل، نسخه‌بندی و دانلود از دیتابیس کار می‌کند |
| B1-08 | پیاده‌سازی ماژول `audit-management` (تاریخچه تغییرات) | `[ ]` | `feat(audit): implement change history tracking` | تمام تغییرات در `software_audit` ثبت می‌شود |
| B1-09 | پیکربندی امنیت Spring Security OAuth2 + RBAC | `[ ]` | `sec(security): configure OAuth2 and RBAC` | endpointها محافظت شده و نقش کار می‌کند |
| B1-10 | ایجاد migrationهای دیتابیس (Flyway/Liquibase) | `[ ]` | `chore(db): add initial database migrations` | تمام جدول‌های ERD در PostgreSQL ایجاد شده |
| B1-11 | تست یکپارچه بک-André با PostgreSQL | `[ ]` | `test(backend): integration tests with PostgreSQL` | تست‌های یکپارچه سبز هستند |
| B1-12 | تولید اسناد Swagger/OpenAPI | `[ ]` | `docs(api): generate Swagger documentation` | Swagger UI در دسترس است |
| B1-13 | Code Review What برای ماژول‌های بک-André | `[ ]` | `chore(backend): code review backend modules` | Review تایید شده |
| B1-14 | tips نهایی و آماده‌سازی برای اتصال فرانت-André | `[ ]` | `chore(backend): prepare for frontend integration` | Postman collection آماده |

---

## 🗂️ چک‌لیست تسک‌های فاز دوم: هسته فرانت-André و چک‌لیست (۴–۵ هفته)

| # | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|-----|:----:|-----------------|-----|
| F2-01 | پیاده‌سازی پایه Angular (Core، Shared، Auth، Routing) | `[ ]` | `feat(frontend): setup Angular core, auth, routing` | برنامه Angular اجرا می‌شود و Routeهای پایه کار می‌کنند |
| F2-02 | اتصال به SSO و مدیریت توکن در فرانت-André | `[ ]` | `feat(frontend): integrate SSO and token management` | ورود از طریق SSO در Angular کار می‌کند |
| F2-03 | پیاده‌سازی صفحات شناسانه (CRUD نرم‌افزار) | `[ ]` | `feat(frontend): implement software profile CRUD pages` | UI ثبت/مشاهده/ویرایش شناسانه کار می‌کند |
| F2-04 | پیاده‌سازی موتور چک‌لیست پویا (قالب و سوال) | `[ ]` | `feat(checklist): implement dynamic checklist engine` | چک‌لیست از دیتابیس لود می‌شود (بدون تغییر کد) |
| F2-05 | پیاده‌سازی فرم پاسخ و بارگذاری شاهد (Evidence) | `[ ]` | `feat(checklist): implement response and evidence upload` | پاسخ و فایل شاهد قابل ثبت است |
| F2-06 | پیاده‌سازی فرم‌های تحلیل و طراحی (۱۱ دسته‌بندی) | `[ ]` | `feat(analysis): implement analysis and design forms` | ۱۱ دسته‌بندی تحلیل و طراحی در UI presence |
| F2-07 | اتصال HttpClient Interceptor به APIهای بک-André | `[ ]` | `chore(frontend): connect HTTP interceptor to backend` | درخواست‌ها با توکن ارسال و خطا مدیریت می‌شود |
| F2-08 | اعتبارسنجی فرم‌ها و مدیریت خطا در فرانت-André | `[ ]` | `fix(frontend): add form validation and error handling` | اعتبارسنجی جانب کلاینت کار می‌کند |
| F2-09 | پیاده‌سازی داشبورد اولیه (tallyهای ساده) | `[ ]` | `feat(dashboard): implement initial dashboard cards` | کارت‌های tally داشبورد نمایش داده می‌شوند |
| F2-10 | تست UI/UX و Responsive | `[ ]` | `test(frontend): UI/UX and responsive tests` | در مرورگرهای هدف نمایش درست دارد |
| F2-11 | Code Review فرانت-André | `[ ]` | `chore(frontend): code review frontend modules` | Review تایید شده |
| F2-12 | بهینه‌سازی Bundle Size و Lazy Loading | `[ ]` | `perf(frontend): optimize bundle and lazy loading` | chunks جداگانه برای ماژول‌ها ایجاد شده |

---

## 🗂️ چک‌لیست تسک‌های فاز سوم: معماری، ریسک و وابستگی‌ها (۳–۴ هفته)

| # | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|-----|:----:|-----------------|-----|
| A3-01 | پیاده‌سازی ماژول `architecture-management` (معماری، ماژول، ADR) | `[ ]` | `feat(architecture): implement architecture module` | ثبت معماری و ADR کار می‌کند |
| A3-02 | پیاده‌سازی ثبت وابستگی بین نرم‌افزارها | `[ ]` | `feat(dependency): implement software dependency registration` | وابستگی مبدأ-مقصد قابل ثبت و مشاهده |
| A3-03 | نمایش نقشه وابستگی نرم‌افزارها (Impact Analysis) | `[ ]` | `feat(dependency): implement dependency graph view` | نقشه گرافیکی وابستگی‌ها نمایش داده می‌شود |
| A3-04 | پیاده‌سازی ماژول `risk-management` (ریسک، Risk Score) | `[ ]` | `feat(risk): implement risk management module` | ریسک و محاسبه Likelihood × Impact کار می‌کند |
| A3-05 | پیاده‌سازی ماژول `technical-debt` (بدهی فنی) | `[ ]` | `feat(risk): implement technical debt module` | ثبت و لیست بدهی‌های فنی قابل انجام |
| A3-06 | پیاده‌سازی گردش کار و وظایف تاییدیه (Workflow) | `[ ]` | `feat(workflow): implement workflow and task assignment` | گردش کار تایید و اصلاح اجرا می‌شود |
| A3-07 | پیاده‌سازی بازبینی و اصلاح (Software Review) | `[ ]` | `feat(workflow): implement review and correction cycle` | 회차 بازبینی و اصلاح کار می‌کند |
| A3-08 | peptideتست یکپارچه بین بک-André و فرانت-André | `[ ]` | `test(integration): end-to-end integration tests` | سناریوهای کلیدی E2E سبز هستند |
| A3-09 | بهینه‌سازی کوئری‌های PostgreSQL و اندیس‌گذاری | `[ ]` | `perf(db): optimize queries and add indexes` | کوئری‌های報告성 سریع می‌شوند |
| A3-10 | رفع باگ‌های بحرانی descofter در فاز سوم | `[ ]` | `fix(all): fix critical bugs from phase 3` | هیچ باگ بحرانی باز نمانده |

---

## 🗂️ چک‌لیست تسک‌های فاز چهارم: داشبورد و گزارش‌ها (۲–۳ هفته)

| # | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|-----|:----:|-----------------|-----|
| R4-01 | پیاده‌سازی داشبورد مدیریتی کامل | `[ ]` | `feat(dashboard): implement full management dashboard` | داشبورد کلان با tallyها نمایش داده می‌شود |
| R4-02 | گزارش‌های تحلیلی (واحد، تکنولوژی، معماری) | `[ ]` | `feat(report): implement analytical reports` | گزارش‌های تحلیلی قابل فیلتر و sort |
| R4-03 | گزارش ریسک و بدهی فنی | `[ ]` | `feat(report): implement risk and debt reports` | گزارش ریسک و بدهی فنی demonstrable |
| R4-04 | خروجی Excel برای گزارش‌ها | `[ ]` | `feat(report): add Excel export` | دکمه Export به Excel کار می‌کند |
| R4-05 | خروجی PDF برای شناسانه و گزارش‌ها | `[ ]` | `feat(report): add PDF export` | دکمه Export به PDF کار می‌کند |
| R4-06 | بهینه‌سازی عملکرد داشبورد (ساختارمدل کوئری) | `[ ]` | `perf(report): optimize dashboard queries` | بارگذاری داشبورد < ۳ ثانیه |
| R4-07 | تست گزارش‌ها و داشبورد | `[ ]` | `test(report): test dashboard and reports` | تست‌های گزارش Spass شده |
| R4-08 | tips نهایی و آماده‌سازی برای UAT | `[ ]` | `chore(report): prepare for UAT` | تمام گزارش‌ها در محیط UAT قابل اجرا |

---

## 🗂️ چک‌لیست تسک‌های فاز پنجم: تست، استقرار و پایلوت (۲–۳ هفته)

| # | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|-----|:----:|-----------------|-----|
| P5-01 | تست واحد (Unit Test) بک-André و فرانت-André | `[ ]` | `test(all): run unit tests` | Coverage هدف با覆され |
| P5-02 | تست یکپارچه (Integration Test) | `[ ]` | `test(all): run integration tests` | تست‌های یکپارچه سبز |
| P5-03 | تست E2E با Cypress (سناریوهای کلیدی) | `[ ]` | `test(e2e): run Cypress E2E tests` | سناریوهای کلیدی E2E سبز |
| P5-04 | تست پذیرش کاربر (UAT) با representing واحدها | `[ ]` | `test(uat): conduct user acceptance testing` | UAT تایید شده و امضا گرفته |
| P5-05 | استقرار در محیط تولید (Production) با PostgreSQL | `[ ]` | `ops(deploy): deploy to production` | سامانه در Production در دسترس |
| P5-06 | آموزش کاربران نهایی و مالکان نرم‌افزارها | `[ ]` | `docs(training): user training completed` | کاربران آموزش دیده‌اند |
| P5-07 | اجرا در پایلوت با ۵–۱۰ نرم‌افزار منتخب | `[ ]` | `ops(pilot): run pilot with 5-10 software` | پایلوت با نرم‌افزارهای elect شده اجرا شده |
| P5-08 | جمع‌آوری بازخورد و اصلاحات نهایی | `[ ]` | `fix(all): apply pilot feedback fixes` | بازخوردها उठا و اصلاح شده |
| P5-09 | گزارش نهایی و امضای تحویل پروژه | `[ ]` | `docs(project): final delivery sign-off` | گزارش نهایی امضا شده |

---

## ✅ نحوه تیک زدن و کامیت زدن

when شما یک تسک را انجام می‌دهید:

1. در جدول مربوطه، `[ ]` را به `[x]` تغییر دهید.
2. یک **کامیت مجزا** در گیت بزنید با قالب دستورالعمل در `GIT_COMMIT_CONVENTION.md`.
3. پیشréftritt در جدول «پیشرفت کلی حسب wins» را به‌روز کنید.

**مثالworkflow برای یک تسک:**

```bash
git checkout -b feature/software-crud
# ... کدنویسی ...
git add .
git commit -m "feat(software): implement software CRUD"
git push origin feature/software-cut
# سپس در فایل 00_PROGRESS_DASHBOARD.md، B1-02 را به [x] تغییر دهید
```

---

## 📁 منظره فایل‌ها

| فایل | explain |
|------|---------|
| `README.md` | ایndex اصلی پروژه |
| `00_PROGRESS_DASHBOARD.md` | داشبورد پیشرفت و چک‌لیست تسک‌ها (این فایل) |
| `GIT_COMMIT_CONVENTION.md` | conventions کامیت و استراتژیBranch |
| `01_project_overview.md` | مرور پروژه، هدف، دامنه، ذی‌نفعان |
| `02_requirements_analysis.md` | نیازمندی‌ها، User Stories، ACها |
| `03_system_architecture.md` | معماری سیستم و ماژول‌ها |
| `04_database_design.md` | طراحی PostgreSQL، ERD، DDL |
| `05_backend_implementation_plan.md` | برنامه بک-André Java |
| `06_frontend_implementation_plan.md` | برنامه فرانت-André Angular |
| `07_api_specification.md` | تخصیص REST APIها |
| `08_implementation_phases.md` | فازهای اجرایی و زمان‌بندی |
| `09_testing_qa_plan.md` | استراتژی تست و QA |
| `10_deployment_devops.md` | استقرار، Docker (بدون CI/CD در این فاز) |
| `11_risk_management.md` | matrica ریسک‌ها |
| `12_timeline_milestones.md` | گانت چارت و Mile-stone‌ها |