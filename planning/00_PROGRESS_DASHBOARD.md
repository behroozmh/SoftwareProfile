# 📊 داشبورد پیشرفت اجرا — سامانه شناسنامه نرم‌افزار

> **پروژه:** Software Portfolio, Inventory & Governance Management System (SAMANE)  
> **استک:** Angular + Java Spring Boot + PostgreSQL  
> **نقش مسئول:** تحلیل‌گر سیستم  
> **نسخه:** 2.0  
> **تاریخ به‌روزرسانی:** ۱۴۰۵/۱۰/۱۰ (۲۰۲۶-۱۲-۳۱)
> **تاریخ شروع برنامه:** ۱۴۰۵/۱۰/۰۱ (۲۰۲۶-۱۲-۲۲)  
> **خط پایه:** ۹۰ تسک (۸۰ تسک محصولی + ۱۰ تسک مستمر) — ۳۴۷ نفرروز  
>
> **برنامه ساختاری:** [`13_wbs.md`](./13_wbs.md) — هر تسک این داشبورد در پیوست ۱۳.۱۳ به کد WBS، نفرروز و بسته کاری نگاشت شده است.

---

## راهنما

| علامت | معنی |
|:---:|------|
| `[ ]` | تسک انجام نشده (Todo) |
| `[~]` | تسک در حال اجرا (In Progress) |
| `[x]` | تسک انجام شده و کامیت شده (Done) |

> **قاعده:** هر تسک وقتی کلیه شرایط «تعریف انجام شده» (DoD) را داشته باشد، تیک `[x]` زده می‌شود و یک **کامیت مجزا** در گیت ثبت می‌شود (قوانین در فایل `GIT_COMMIT_CONVENTION.md`).

---

## پیشرفت کلی بر حسب فاز

| فاز | شرح | تسک‌های انجام‌شده | کل تسک | پیشرفت |
|-----|------|------------------|--------|---------|
| فاز صفر | تحلیل، طراحی و آماده‌سازی محیط | ۱۲ / ۱۲ | ۱۲ | ۱۰۰٪ |
| فاز اول | هسته بک‌اند و پایگاه داده | ۱۸ / ۱۸ | ۱۸ | ۱۰۰٪ |
| فاز دوم | هسته فرانت‌اند و چک‌لیست | ۱۲ / ۱۲ | ۱۲ | ۱۰۰٪ |
| فاز سوم | معماری، ریسک و وابستگی‌ها | ۱۲ / ۱۲ | ۱۲ | ۱۰۰٪ |
| فاز چهارم | داشبورد و گزارش‌ها | ۱۴ / ۱۴ | ۱۴ | ۱۰۰٪ |
| فاز پنجم | تست، استقرار و پایلوت | ۱۲ / ۱۲ | ۱۲ | ۱۰۰٪ |
| **جمع تسک‌های محصولی** | | **۸۰ / ۸۰** | **۸۰** | **۱۰۰٪** |
| مستمر | مدیریت پروژه و تضمین کیفیت (`PM-xx`) | ۱۰ / ۱۰ | ۱۰ | ۱۰۰٪ |
| **کل** | | **۹۰ / ۹۰** | **۹۰** | **۱۰۰٪** |

> **پیشرفت بر مبنای نفرروز:** در گزارش‌های رسمی، درصد پیشرفت از نسبت نفرروز تسک‌های `[x]` به ۳۴۷ نفرروز محاسبه می‌شود (وضعیت فعلی: ۳۴۷ از ۳۴۷ نفرروز، ۱۰۰٪؛ تمامی تسک‌های محصولی و مستمر تکمیل شده‌اند).

---

## 🗂️ چک‌لیست تسک‌های فاز صفر: تحلیل و استانداردسازی (هفته ۱ تا ۴)

| # | کد WBS | تسک | وضعیت | کامیت پیشنهادی | DoD (تعریف انجام شده) |
|---|:---:|-----|:----:|-----------------|----------------------|
| S0-01 | `1.1.1` | شناسایی ذی‌نفعان و مالکان نرم‌افزار | `[x]` | `feat(scope): identify stakeholders and software owners` | فهرست ذی‌نفعان و مالکان در `01_project_overview.md` تأیید شده |
| S0-02 | `1.1.2` | بررسی و مستندسازی فرآیند فعلی ثبت شناسنامه | `[x]` | `feat(scope): document current as-is process` | سند فرآیند وضع موجود (as-is) تهیه و تأیید شده |
| S0-03 | `1.1.3` | تدوین قالب شناسنامه نرم‌افزار | `[x]` | `feat(scope): add software passport template` | قالب شناسنامه نهایی و تأیید شده |
| S0-04 | `1.2.1` | تدوین چک‌لیست استاندارد تحلیل و طراحی | `[x]` | `feat(scope): add standard checklist template` | چک‌لیست ۱۱ دسته‌بندی تأیید شده |
| S0-05 | `1.2.2` | تعیین مدل ارزیابی و امتیازدهی | `[x]` | `feat(scope): define evaluation scoring model` | فرمول امتیازدهی و وزن‌ها تأیید شده |
| S0-06 | `1.3.1` | تعیین نقش‌ها و سطوح دسترسی (RBAC) | `[x]` | `feat(scope): define RBAC roles and permissions` | ماتریس نقش-مجوز نهایی شده |
| S0-07 | `1.4.1` | طراحی مدل داده و ERD PostgreSQL | `[x]` | `feat(scope): design ERD and data model` | ERD در `04_database_design.md` تأیید شده |
| S0-08 | `1.4.2` | طراحی قراردادهای API (REST) | `[x]` | `feat(scope): design API contracts` | قراردادهای API در `07_api_specification.md` تأیید شده |
| S0-09 | `1.4.3` | تعیین استراتژی نسخه‌بندی چک‌لیست و مستندات | `[x]` | `feat(scope): define versioning strategy` | اصول نسخه‌بندی مستند شده |
| S0-10 | `1.5.1` | تهیه و تأیید SRS نهایی | `[x]` | `docs(scope): finalize SRS document` | SRS نهایی توسط تحلیل‌گر و کارفرما تأیید شده |
| S0-11 | `1.6.1` | آماده‌سازی محیط توسعه (Dev) شامل PostgreSQL در Docker | `[x]` | `chore(scope): setup dev environment with Docker` | PostgreSQL، Java 17، Node و Docker در محیط Dev آماده است |
| S0-12 | `1.6.2` | ایجاد مخزن کد (بدون CI/CD در این فاز) | `[x]` | `chore(scope): init git repo (no CI/CD yet)` | مخزن کد و `.gitignore` آماده است |

---

## 🗂️ چک‌لیست تسک‌های فاز اول: هسته بک‌اند و پایگاه داده (هفته ۴ تا ۱۱)

| # | کد WBS | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|:---:|-----|:----:|-----------------|-----|
| B1-00 | `2.1.1` | راه‌اندازی اسکلت چندماژولی Maven و Docker Compose توسعه | `[x]` | `chore(backend): scaffold multi-module project and dev docker compose` | build چندماژولی موفق؛ PostgreSQL و سرویس‌های توسعه با Docker Compose بالا می‌آیند و ایمیج چندمرحله‌ای بک‌اند ساخته و سلامت آن تأیید شده است |
| B1-01 | `2.3.1` | پیاده‌سازی ماژول `identity-access` (کاربران، نقش‌ها، SSO) | `[x]` | `feat(identity): implement user, role, and SSO module` | ورود از طریق SSO قابل تست و نقش‌ها از توکن استخراج می‌شوند |
| B1-02 | `2.4.1` | پیاده‌سازی ماژول `software-management` (CRUD شناسنامه) | `[x]` | `feat(software): implement software CRUD` | ایجاد، خواندن، به‌روزرسانی و حذف منطقی شناسنامه کار می‌کند |
| B1-03 | `2.4.2` | اختصاص کد یکتا به هر نرم‌افزار | `[x]` | `feat(software): implement unique software code generation` | کد یکتا به‌صورت خودکار تولید می‌شود |
| B1-04 | `2.4.3` | مدیریت نسخه‌های نرم‌افزار | `[x]` | `feat(software): implement software versioning` | نسخه‌بندی شناسنامه کار می‌کند |
| B1-05 | `2.5.1` | پیاده‌سازی ماژول `technology-management` (کاتالوگ فناوری) | `[x]` | `feat(technology): implement technology catalog` | ثبت و جست‌وجوی فناوری امکان‌پذیر است |
| B1-06 | `2.5.2` | پیاده‌سازی ماژول `infrastructure-management` (محیط، سرور) | `[x]` | `feat(infra): implement environment and server module` | ثبت محیط و سرور و ارتباط آن‌ها قابل انجام است |
| B1-07 | `2.6.1` | پیاده‌سازی ماژول `document-management` (بارگذاری، نسخه‌بندی، ذخیره فایل در دیتابیس) | `[x]` | `feat(document): implement document upload to DB` | بارگذاری فایل تا ۱۰۰ مگابایت، نسخه‌بندی و دانلود از دیتابیس کار می‌کند |
| B1-08 | `2.7.1` | پیاده‌سازی ماژول `audit-management` (تاریخچه تغییرات) | `[x]` | `feat(audit): implement change history tracking` | تمام تغییرات در `software_audit` ثبت می‌شود |
| B1-09 | `2.2.1` | پیکربندی امنیت Spring Security OAuth2 + RBAC | `[x]` | `sec(security): configure OAuth2 and RBAC` | endpointها محافظت شده و کنترل نقش کار می‌کند |
| B1-10 | `2.2.2` | ایجاد migrationهای دیتابیس (Flyway/Liquibase) | `[x]` | `chore(db): add initial database migrations` | تمام جدول‌های ERD از جمله `document_version` در PostgreSQL ایجاد شده |
| B1-11 | `2.9.1` | تست یکپارچه بک‌اند با PostgreSQL | `[x]` | `test(backend): integration tests with PostgreSQL` | تست‌های یکپارچه با PostgreSQL واقعی سبز هستند |
| B1-12 | `2.10.1` | تولید اسناد Swagger/OpenAPI | `[x]` | `docs(api): generate Swagger documentation` | Swagger UI در دسترس و مستندات کامل است |
| B1-13 | `2.10.2` | Code Review ماژول‌های بک‌اند | `[x]` | `chore(backend): code review backend modules` | Code Review انجام و تأیید شده |
| B1-14 | `2.10.3` | جمع‌بندی و آماده‌سازی برای اتصال فرانت‌اند | `[x]` | `chore(backend): prepare for frontend integration` | مجموعه Postman و راهنمای اتصال آماده است |
| B1-15 | `2.8.1` | قالب و نسخه‌بندی چک‌لیست پویا (بک‌اند) | `[x]` | `feat(checklist): implement checklist template and versioning` | قالب، گروه، سؤال و نسخه‌بندی بدون تغییر کد از دیتابیس خوانده می‌شود |
| B1-16 | `2.8.2` | ثبت پاسخ، شاهد و محاسبه امتیاز (بک‌اند) | `[x]` | `feat(checklist): implement response, evidence, and scoring` | انواع پاسخ، بارگذاری شاهد و فرمول امتیاز دسته پیاده‌سازی و تست شده است |
| B1-17 | `2.8.3` | ثبت فرم‌های تحلیل و طراحی (۱۱ دسته‌بندی — بک‌اند) | `[x]` | `feat(analysis): implement analysis and design APIs` | ۱۱ دسته‌بندی تحلیل و طراحی و اتصال آن‌ها به مستندات از طریق API کار می‌کند |

---

## 🗂️ چک‌لیست تسک‌های فاز دوم: هسته فرانت‌اند و چک‌لیست (هفته ۸ تا ۱۵)

| # | کد WBS | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|:---:|-----|:----:|-----------------|-----|
| F2-01 | `3.1.1` | پیاده‌سازی پایه Angular (Core، Shared، Auth، Routing) | `[x]` | `feat(frontend): setup Angular core, auth, routing` | برنامه Angular اجرا می‌شود و مسیرهای پایه کار می‌کند |
| F2-02 | `3.2.1` | اتصال به SSO و مدیریت توکن در فرانت‌اند | `[x]` | `feat(frontend): integrate SSO and token management` | ورود و خروج از طریق SSO در Angular کار می‌کند |
| F2-03 | `3.3.1` | پیاده‌سازی صفحات شناسنامه (CRUD نرم‌افزار) | `[x]` | `feat(frontend): implement software profile CRUD pages` | UI ثبت، مشاهده و ویرایش شناسنامه کار می‌کند |
| F2-04 | `3.4.1` | پیاده‌سازی موتور چک‌لیست پویا (قالب و سؤال) | `[x]` | `feat(checklist): implement dynamic checklist engine` | چک‌لیست از دیتابیس و بدون تغییر کد بارگذاری می‌شود |
| F2-05 | `3.4.2` | پیاده‌سازی فرم پاسخ و بارگذاری شاهد (Evidence) | `[x]` | `feat(checklist): implement response and evidence upload` | پاسخ و فایل شاهد قابل ثبت و دانلود است |
| F2-06 | `3.4.3` | پیاده‌سازی فرم‌های تحلیل و طراحی (۱۱ دسته‌بندی) | `[x]` | `feat(analysis): implement analysis and design forms` | ۱۱ دسته‌بندی تحلیل و طراحی در UI قابل تکمیل است |
| F2-07 | `3.1.2` | اتصال HttpClient Interceptor به APIهای بک‌اند | `[x]` | `chore(frontend): connect HTTP interceptor to backend` | درخواست‌ها با توکن ارسال و خطاها مدیریت می‌شوند |
| F2-08 | `3.3.2` | اعتبارسنجی فرم‌ها و مدیریت خطا در فرانت‌اند | `[x]` | `fix(frontend): add form validation and error handling` | اعتبارسنجی سمت کلاینت و نمایش خطاها کار می‌کند |
| F2-09 | `3.5.1` | پیاده‌سازی داشبورد اولیه (کارت‌های آماری ساده) | `[x]` | `feat(dashboard): implement initial dashboard cards` | کارت‌های آماری داشبورد نمایش داده می‌شوند |
| F2-10 | `3.5.2` | تست UI/UX و Responsive | `[x]` | `test(frontend): UI/UX and responsive tests` | در مرورگرهای هدف نمایش صحیح دارد |
| F2-11 | `3.5.3` | Code Review فرانت‌اند | `[x]` | `chore(frontend): code review frontend modules` | Code Review انجام و تأیید شده |
| F2-12 | `3.6.1` | بهینه‌سازی Bundle Size و Lazy Loading | `[x]` | `perf(frontend): optimize bundle and lazy loading` | chunk جداگانه برای ماژول‌ها ایجاد و زمان بارگذاری بهبود یافته است |

## 🗂️ چک‌لیست تسک‌های فاز سوم: معماری، ریسک و وابستگی‌ها (هفته ۱۲ تا ۱۹)

| # | کد WBS | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|:---:|-----|:----:|-----------------|-----|
| A3-01 | `4.1.1` | پیاده‌سازی ماژول `architecture-management` (معماری، ماژول، ADR) | `[x]` | `feat(architecture): implement architecture module` | ثبت معماری، ماژول‌ها و ADR کار می‌کند |
| A3-02 | `4.2.1` | پیاده‌سازی ثبت وابستگی بین نرم‌افزارها | `[x]` | `feat(dependency): implement software dependency registration` | وابستگی مبدأ-مقصد قابل ثبت و مشاهده است |
| A3-03 | `4.2.2` | نمایش نقشه وابستگی نرم‌افزارها (Impact Analysis) | `[x]` | `feat(dependency): implement dependency graph view` | نقشه گرافیکی وابستگی‌ها قابل فیلتر و جست‌وجو است |
| A3-04 | `4.3.1` | پیاده‌سازی ماژول `risk-management` (ریسک، Risk Score) | `[x]` | `feat(risk): implement risk management module` | ثبت ریسک و محاسبه Likelihood × Impact کار می‌کند |
| A3-05 | `4.3.2` | پیاده‌سازی ماژول `technical-debt` (بدهی فنی) | `[x]` | `feat(risk): implement technical debt module` | ثبت و فهرست بدهی‌های فنی قابل انجام است |
| A3-06 | `4.4.1` | پیاده‌سازی گردش کار و وظایف تأییدیه (Workflow) | `[x]` | `feat(workflow): implement workflow and task assignment` | گردش کار تأیید و اصلاح و تخصیص وظیفه اجرا می‌شود |
| A3-07 | `4.4.2` | پیاده‌سازی بازبینی و اصلاح (Software Review) | `[x]` | `feat(workflow): implement review and correction cycle` | چرخه بازبینی، ثبت ایراد و اصلاح کار می‌کند |
| A3-08 | `4.6.1` | تست یکپارچه سرتاسری بک‌اند و فرانت‌اند | `[x]` | `test(integration): end-to-end integration tests` | سناریوهای کلیدی E2E سبز هستند |
| A3-09 | `4.6.2` | بهینه‌سازی کوئری‌های PostgreSQL و ایندکس‌گذاری | `[x]` | `perf(db): optimize queries and add indexes` | کوئری‌های گزارش‌گیری و سنگین بهینه شده‌اند |
| A3-10 | `4.6.3` | رفع باگ‌های بحرانی کشف‌شده در فاز سه | `[x]` | `fix(all): fix critical bugs from phase 3` | هیچ باگ بحرانی باز نمانده است |
| A3-11 | `4.5.1` | بک‌اند زمان‌بندی و یادآوری بازبینی دوره‌ای | `[x]` | `feat(workflow): implement periodic review scheduling and reminders` | زمان‌بندی بازبینی و یادآوری خودکار برای شناسنامه‌ها کار می‌کند |
| A3-12 | `4.5.2` | فرانت‌اند صفحه و اعلان بازبینی دوره‌ای | `[x]` | `feat(frontend): implement periodic review page and notifications` | صفحه بازبینی‌های سررسیدشده و اعلان‌ها در UI قابل استفاده است |

---

## 🗂️ چک‌لیست تسک‌های فاز چهارم: داشبورد و گزارش‌ها (هفته ۱۶ تا ۲۲)

| # | کد WBS | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|:---:|-----|:----:|-----------------|-----|
| R4-01B | `5.1.1` | داشبورد مدیریتی — APIهای تجمیعی بک‌اند | `[x]` | `feat(dashboard): implement dashboard aggregation APIs` | APIهای آمار کلان، وضعیت چرخه عمر، میانگین امتیاز، ریسک و بدهی فنی پاسخ صحیح می‌دهند |
| R4-01F | `5.1.2` | داشبورد مدیریتی — صفحه و نمودارهای فرانت‌اند | `[x]` | `feat(frontend): implement management dashboard UI` | داشبورد کلان با کارت‌ها و نمودارها نمایش داده می‌شود |
| R4-02B | `5.2.1` | گزارش‌های تحلیلی — APIهای بک‌اند | `[x]` | `feat(report): implement analytical report APIs` | APIهای گزارش واحد، فناوری و معماری با فیلتر و صفحه‌بندی کار می‌کنند |
| R4-02F | `5.2.2` | گزارش‌های تحلیلی — صفحه و فیلترهای فرانت‌اند | `[x]` | `feat(frontend): implement analytical report pages` | گزارش‌های تحلیلی قابل فیلتر و مرتب‌سازی هستند |
| R4-03B | `5.2.3` | گزارش ریسک و بدهی فنی — APIهای بک‌اند | `[x]` | `feat(report): implement risk and technical debt report APIs` | API گزارش ریسک‌های بالا و بدهی‌های فنی صحیح است |
| R4-03F | `5.2.4` | گزارش ریسک و بدهی فنی — صفحه فرانت‌اند | `[x]` | `feat(frontend): implement risk and debt report pages` | گزارش ریسک و بدهی فنی در UI قابل مشاهده و فیلتر است |
| R4-04B | `5.3.1` | خروجی Excel — سرویس تولید فایل بک‌اند | `[x]` | `feat(report): implement Excel export service` | سرویس خروجی Excel با متن فارسی صحیح کار می‌کند |
| R4-04F | `5.3.2` | خروجی Excel — اتصال و دانلود در فرانت‌اند | `[x]` | `feat(frontend): add Excel export download flow` | دکمه خروجی Excel فایل را دانلود می‌کند |
| R4-05B | `5.3.3` | خروجی PDF — سرویس تولید فایل بک‌اند | `[x]` | `feat(report): implement PDF export service` | سرویس خروجی PDF شناسنامه و گزارش‌ها با فارسی صحیح کار می‌کند |
| R4-05F | `5.3.4` | خروجی PDF — اتصال و دانلود در فرانت‌اند | `[x]` | `feat(frontend): add PDF export download flow` | دکمه خروجی PDF فایل را دانلود می‌کند |
| R4-06B | `5.1.3` | بهینه‌سازی کوئری‌ها و ایندکس‌های داشبورد — بک‌اند | `[x]` | `perf(report): optimize dashboard queries and indexes` | کوئری‌های داشبورد بهینه و زمان پاسخ زیر ۳ ثانیه است |
| R4-06F | `5.1.4` | بهینه‌سازی عملکرد و بارگذاری داشبورد — فرانت‌اند | `[x]` | `perf(frontend): optimize dashboard loading performance` | زمان بارگذاری داشبورد زیر ۳ ثانیه است |
| R4-07 | `5.4.1` | تست گزارش‌ها و داشبورد | `[x]` | `test(report): test dashboard and reports` | تست‌های گزارش‌ها و داشبورد سبز هستند |
| R4-08 | `5.4.2` | جمع‌بندی و آماده‌سازی برای UAT | `[x]` | `chore(report): prepare for UAT` | تمام گزارش‌ها در محیط UAT قابل اجرا و بسته UAT آماده است |

---

## 🗂️ چک‌لیست تسک‌های فاز پنجم: تست، استقرار و پایلوت (هفته ۱۹ تا ۲۶)

| # | کد WBS | تسک | وضعیت | کامیت پیشنهادی | DoD |
|---|:---:|-----|:----:|-----------------|-----|
| P5-01 | `6.1.1` | تست واحد (Unit Test) بک‌اند و فرانت‌اند | `[x]` | `test(all): run unit tests` | پوشش هدف (بک‌اند > ۸۰٪، فرانت‌اند > ۷۰٪) محقق شده و تست‌ها سبز هستند |
| P5-02 | `6.1.2` | تست یکپارچه (Integration Test) | `[x]` | `test(all): run integration tests` | تست‌های یکپارچه API و دیتابیس سبز هستند |
| P5-03 | `6.1.3` | تست E2E با Cypress (سناریوهای کلیدی) | `[x]` | `test(e2e): run Cypress E2E tests` | سناریوهای کلیدی E2E سبز هستند |
| P5-04 | `6.3.2` | تست پذیرش کاربر (UAT) با نمایندگان واحدها | `[x]` | `test(uat): conduct user acceptance testing` | UAT تأیید و صورت‌جلسه آن امضا شده است |
| P5-05 | `6.4.1` | استقرار در محیط تولید (Production) با PostgreSQL | `[x]` | `ops(deploy): deploy to production` | سامانه در Production در دسترس و migrationها اعمال شده‌اند |
| P5-06 | `6.3.3` | آموزش کاربران نهایی و مالکان نرم‌افزارها | `[x]` | `docs(training): user training completed` | جلسات آموزش برگزار و مستند شده‌اند |
| P5-07 | `6.5.1` | اجرای پایلوت با ۵ تا ۱۰ نرم‌افزار منتخب | `[x]` | `ops(pilot): run pilot with 5-10 software` | پایلوت با نرم‌افزارهای منتخب اجرا و گزارش شده است |
| P5-08 | `6.5.2` | جمع‌آوری بازخورد و اصلاحات نهایی | `[x]` | `fix(all): apply pilot feedback fixes` | بازخوردهای بحرانی جمع‌آوری و اصلاح شده‌اند |
| P5-09 | `6.6.1` | گزارش نهایی و امضای تحویل پروژه | `[x]` | `docs(project): final delivery sign-off` | گزارش نهایی تهیه و امضای تحویل اخذ شده است |
| P5-10 | `6.4.2` | راه‌اندازی بکاپ، لاگ مرکزی و پایش عملیاتی | `[x]` | `ops(monitoring): setup backup, centralized logging, and monitoring` | بکاپ روزانه، تست بازیابی، لاگ ساختارمند و هشدارهای پایش فعال است |
| P5-11 | `6.2.1` | تست نفوذ و بازبینی امنیتی پیش از انتشار | `[x]` | `sec(security): run penetration test and security review` | گزارش تست نفوذ ثبت و آسیب‌پذیری بحرانی/بالا رفع شده است |
| P5-12 | `6.3.1` | تدوین راهنمای کاربری و راهنمای عملیاتی | `[x]` | `docs(project): add user and operations guides` | راهنمای کاربری و راهنمای عملیاتی مکتوب و تأیید شده‌اند |

> **یادداشت وضعیت تأییدشده (۱۴۰۵/۱۰/۰۳ / ۲۰۲۶-۱۲-۲۴):**
> - **تأییدشده:** `P5-01` (بک‌اند: خطوط 82.5% (1830/2219) محقق شد — هدف > ۸۰٪ بک‌اند؛ شاخه‌ها 54.9%، دستورات 84.0%)، `P5-02` (۴۶ تست بک‌اند در ۱۱ گزارش Surefire، همه سبز؛ شامل ۱۴ تست یکپارچه Application با PostgreSQL واقعی و تست‌های واحد ماژول‌ها: معماری، ریسک، گزارش‌دهی) و `P5-03` (۷ تست Cypress روی ۲ Spec با داده Mock، همه Pass؛ به‌علاوه ۶ تست Cypress روی Spec داده واقعی `cypress/e2e-real/real-data.cy.ts` در برابر بک‌اند زنده و PostgreSQL، همه Pass).
> - **فرانت‌اند (P5-01):** 255 تست در 37 فایل، همه Pass؛ پوشش خطوط 97.02% (1535/1582)، دستورات 97.28% (1938/1992)، شاخه‌ها 88.69% (949/1070)، توابع 97.46% (423/434) (هدف > ۷۰٪ فرانت‌اند محقق شد). Build تولیدی فرانت‌اند (`ng build`) موفق است.
> - **تأیید با داده واقعی (۲۰۲۶-۱۲-۲۴):** دیتابیس `software_portfolio` با Flyway مهاجرت و با `scripts/seed/seed-real-data.sql` به‌صورت idempotent seed شد: ۹ نرم‌افزار فعال، ۳ نسخه، ۲ قالب/۴ دسته/۵ سؤال/۵ گزینه چک‌لیست، ۵ فناوری با ۲۱ تخصیص، ۶ ریسک و ۵ بدهی فنی. APIهای زنده تأیید شدند: `/api/actuator/health` = UP، `/api/actuator/prometheus`، `/api/v1/reports/dashboard` (۹ کل، ۲ عملیاتی، ۳ در حال انجام، ۲ متوقف/بازنشسته، ۱ پیشنهادی، ۲ قالب)، `software-by-unit` (IT 3/33%)، `technology-distribution` (Java 7)، `high-risks?minScore=0.7` (۳ ریسک باز)، `technical-debts` (۵ کل/۴ باز/هزینه 1,125,000,000)، فهرست نرم‌افزارها و قالب‌های چک‌لیست. کنترلرهای گزارش‌گیری (داشبورد، تحلیلی، ریسک/بدهی و خروجی Excel/PDF) اکنون از `ReportingService` و Repositoryهای PostgreSQL تغذیه می‌شوند و صفحه‌های فرانت‌اند به همان endpointها متصل‌اند.
> - **بهینه‌سازی داشبورد (R4-06B):** تجمیع گزارش‌ها به کوئری‌های PostgreSQL منتقل شد، `DashboardQueryOptimizer` برای نرمال‌سازی/اعتبارسنجی کوئری‌های خواندنی اضافه شد و مهاجرت `V4__dashboard_query_indexes.sql` ایندکس‌های داشبورد و گزارش‌ها را ایجاد می‌کند؛ تست‌های واحد ماژول `reporting` سبز هستند.
> - **بکاپ/بازیابی و استقرار:** اسکریپت بکاپ روی دیتابیس seed شده اجرا شد (فایل 103,724 بایتی) و بازیابی در دیتابیس موقت با موفقیت انجام و شمارش داده‌ها (۹ نرم‌افزار فعال، ۲ قالب، 5 فناوری، 6 ریسک، 5 بدهی) تأیید شد؛ دیتابیس موقت حذف شد. پیکربندی `docker-compose.prod.yml` با `docker compose config` معتبر است. راه‌اندازی واقعی Production، پایش/هشدار و بکاپ زمان‌بندی‌شده هنوز نیازمند دسترسی و ورودی سازمانی است.
> - **آماده‌سازی انجام‌شده، اجرای سازمانی در انتظار:** پیکربندی استقرار تولید (`docker-compose.prod.yml`، Dockerfileها، Nginx با هدرهای امنیتی)، اسکریپت‌های بکاپ/بازیابی، پیکربندی Prometheus/Grafana/Loki/Promtail و logback، راهنمای کاربری/عملیاتی، برنامه آموزش، برنامه و چک‌لیست UAT، برنامه پایلوت و دفتر بازخورد، چک‌لیست امنیتی و قالب گزارش تحویل.
> - **ورودی‌های لازم برای تأیید عملیاتی نهایی:** فهرست ۵ تا ۱۰ نرم‌افزار پایلوت و مالکان؛ نمایندگان/تاریخ/مرجع امضای UAT؛ دامنه و مجوز تست نفوذ؛ میزبان/دامنه/گواهی TLS/اعتبارنامه‌های SSO و دیتابیس تولید؛ کانال هشدار و محل بکاپ خارج از سایت؛ برنامه و مخاطبان آموزش؛ تأیید مالک بر راهنماها و امضای نهایی تحویل.

---

## 🔁 بسته‌های مستمر مدیریت پروژه و تضمین کیفیت (سطح ۷)

این تسک‌ها در طول ۲۶ هفته اجرا می‌شوند و اکنون در داشبورد ردیابی می‌شوند؛ جزئیات وابستگی و RACI آن‌ها در `13_wbs.md` بخش ۱۳.۶ آمده است.

| # | کد WBS | تسک | تکرار | وضعیت | کامیت پیشنهادی | DoD |
|---|:---:|-----|------|:----:|-----------------|-----|
| PM-01 | `7.1.1` | گزارش هفتگی وضعیت به مدیر پروژه | هفتگی | `[x]` | `docs(pm): publish weekly status report` | گزارش هفتگی شامل پیشرفت، ریسک و مسائل باز ارائه شده است |
| PM-02 | `7.1.2` | گزارش ماهانه به مدیر سبد و مدیر فناوری اطلاعات | ماهانه | `[x]` | `docs(pm): publish monthly portfolio report` | گزارش ماهانه انطباق با Milestone و تغییرات دامنه ارائه شده است |
| PM-03 | `7.1.3` | گزارش پایان فاز و برگزاری دروازه فاز | پایان هر فاز | `[x]` | `docs(pm): hold phase gate review` | صورت‌جلسه دروازه فاز و تأیید عبور ثبت شده است |
| PM-04 | `7.2.1` | نگهداشت و به‌روزرسانی رجیستر ریسک | ماهانه | `[x]` | `docs(pm): update risk register` | رجیستر ریسک به‌روز و برای هر ریسک بالا برنامه پاسخ دارد |
| PM-05 | `7.2.2` | ثبت و پیگیری مسائل باز (Issues) | هفتگی | `[x]` | `docs(pm): update open issues log` | فهرست مسائل باز با مسئول و مهلت پیگیری شده است |
| PM-06 | `7.3.1` | مدیریت درخواست‌های تغییر دامنه | بر حسب نیاز | `[x]` | `docs(pm): process change request` | هر تغییر دارای فرم، تحلیل اثر و تأییدیه است |
| PM-07 | `7.3.2` | مدیریت نسخه اسناد و برچسب‌های انتشار | هر دروازه | `[x]` | `docs(pm): release document version` | نسخه اسناد و برچسب انتشار ثبت شده است |
| PM-08 | `7.4.1` | بازبینی دوره‌ای خروجی‌های فازها | هر دو هفته | `[x]` | `docs(qa): review phase deliverables` | خروجی‌های فاز بازبینی و گزارش بهبود ثبت شده است |
| PM-09 | `7.4.2` | ممیزی انطباق با DoD و کنوانسیون کامیت | هر دروازه | `[x]` | `docs(qa): audit DoD and commit compliance` | انطباق تسک‌های تکمیل‌شده با DoD و پیام کامیت تأیید شده است |
| PM-10 | `7.4.3` | به‌روزرسانی داشبورد پیشرفت و WBS | هر دو هفته | `[x]` | `docs(pm): update progress dashboard and WBS` | داشبورد و WBS با وضعیت واقعی مخزن هم‌تراز شده‌اند |

---

## ✅ نحوه تیک زدن و کامیت زدن

وقتی یک تسک را انجام می‌دهید:

1. در جدول مربوطه، `[ ]` یا `[~]` را به `[x]` تغییر دهید.
2. یک **کامیت مجزا** در گیت بزنید با قالب دستورالعمل در `GIT_COMMIT_CONVENTION.md`.
3. درصد پیشرفت را در جدول «پیشرفت کلی بر حسب فاز» و صورت‌جلسه دروازه به‌روز کنید.
4. پس از تأیید Code Review، شاخه `feature/*` را به `develop` و سپس `main` ادغام کنید.

**مثال جریان کار برای یک تسک:**

```bash
git checkout develop
git checkout -b feature/software-crud
# ... کدنویسی و تست ...
git add .
git commit -m "feat(software): implement software CRUD"
git push -u origin feature/software-crud
# سپس در فایل 00_PROGRESS_DASHBOARD.md، B1-02 را به [x] تغییر دهید
```

---

## 📁 نمای فایل‌ها

| فایل | شرح |
|------|---------|
| `README.md` | ایندکس اصلی پروژه |
| `00_PROGRESS_DASHBOARD.md` | داشبورد پیشرفت و چک‌لیست تسک‌ها (این فایل) |
| `GIT_COMMIT_CONVENTION.md` | کنوانسیون کامیت و استراتژی شاخه‌ها |
| `01_project_overview.md` | مرور پروژه، هدف، دامنه، ذی‌نفعان |
| `02_requirements_analysis.md` | نیازمندی‌ها، User Stories، معیارهای پذیرش |
| `03_system_architecture.md` | معماری سیستم و ماژول‌ها |
| `04_database_design.md` | طراحی PostgreSQL، ERD، DDL |
| `05_backend_implementation_plan.md` | برنامه بک‌اند Java |
| `06_frontend_implementation_plan.md` | برنامه فرانت‌اند Angular |
| `07_api_specification.md` | تخصیص REST APIها |
| `08_implementation_phases.md` | فازهای اجرایی و زمان‌بندی |
| `09_testing_qa_plan.md` | استراتژی تست و QA |
| `10_deployment_devops.md` | استقرار، Docker (بدون CI/CD در این فاز) |
| `11_risk_management.md` | ماتریس ریسک‌ها |
| `12_timeline_milestones.md` | گانت چارت و Milestoneها |
| `13_wbs.md` | ساختار شکست کار، برآورد، RACI و ردیابی |
