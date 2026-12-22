# SoftwareProfile

سامانه شناسنامه و مدیریت دارایی‌های نرم‌افزاری سازمان  
(Software Portfolio, Inventory & Governance Management System)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
[![Spring Boot 3.x](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![Angular 16+](https://img.shields.io/badge/Angular-16%2B-red.svg)](https://angular.io/)
[![PostgreSQL 15](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://www.postgresql.org/)
[![OAuth2 Opaque Token](https://img.shields.io/badge/Auth-OAuth2%20Opaque-purple.svg)](https://oauth.net/2/)

---

## مروری بر پروژه

این سامانه یک مرجع اطلاعاتی متمرکز و قابل اتکا برای ثبت، نگهداری، ارزیابی و مدیریت چرخه عمر نرم‌افزارهای تولیدشده در سازمان است. هدف ایجاد سه خروجی اصلی:

1. **کاتالوگ جامع نرم‌افزارها:** مرجع رسمی مشخصات عمومی، فنی، معماری، زیرساختی و عملیاتی نرم‌افزارهای سازمان.
2. **نظام ارزیابی تحلیل و طراحی:** چارچوب استاندارد برای کنترل وجود مستندات و ارزیابی کیفیت فرآیند تولید نرم‌افزار.
3. **ابزار مدیریت سبد نرم‌افزارها:** امکان تحلیل ریسک، بدهی فنی، وابستگی‌ها، وضعیت فناوری‌ها و برنامه‌ریزی برای ارتقای نرم‌افزارها.

---

## استک فنی

| لایه | فناوری | نسخه |
|------|--------|------|
| فرانت‌اند | Angular | 16+ |
| بک‌اند | Java + Spring Boot | 17 LTS + 3.x |
| احراز هویت | OAuth2 (توکن Opaque) + SSO سازمان | introspection endpoint |
| پایگاه داده | PostgreSQL | 15+ (در Docker) |
| ذخیره فایل‌ها | دیتابیس PostgreSQL (جدول واحد `document_version`، نوع داده `BYTEA`) | — |
| ORM | Spring Data JPA + Hibernate | 6.x |
| اسناد API | OpenAPI 3 (Swagger UI) | — |
| ساخت | Maven | 3.9+ |
| استقرار | Docker + Docker Compose | — |

---

## معماری سامانه

الگوی معماری: **Modular Monolith**  
سامانه از ۱۰ زیرسیستم اصلی و ۱۲ ماژول بک‌اند تشکیل شده است:

| کد | زیرسیستم | توضیح مختصر |
|----|-----------|---------------|
| MOD-01 | مدیریت نرم‌افزارها | ثبت شناسنامه، کد یکتا، مالک، تیم، چرخه عمر |
| MOD-02 | مدیریت تحلیل و طراحی | ثبت اطلاعات تحلیلی و طراحی در قالب فرم استاندارد |
| MOD-03 | مدیریت چک‌لیست | تعریف قالب، سؤال، وزن، معیار پذیرش و وابستگی (پویا) |
| MOD-04 | مدیریت معماری | ثبت معماری، ماژول‌ها و ارتباطات |
| MOD-05 | مدیریت تکنولوژی | کاتالوگ فناوری‌ها و نسخه‌ها |
| MOD-06 | مدیریت زیرساخت | سرور، محیط و استقرار |
| MOD-07 | مدیریت مستندات | بارگذاری، نسخه‌بندی و تأیید (فایل در دیتابیس) |
| MOD-08 | مدیریت ریسک و بدهی فنی | ارزیابی ریسک و مشکلات فنی |
| MOD-09 | مدیریت گردش کار | بازبینی، تأیید و اصلاح |
| MOD-10 | داشبورد و گزارش‌ها | گزارش‌های مدیریتی و تحلیلی |

### لایه‌بندی معماری

```
Client Layer (Angular)
      │
      ▼
API Gateway / Controller Layer (Spring Boot)
      │
      ▼
Application / Service Layer (business logic)
      │
      ▼
Domain Layer (Entities, Domain Services)
      │
      ▼
Infrastructure Layer (JPA, PostgreSQL, File Storage in DB, Security)
```

### اتصال به SSO

- سامانه از **توکن Opaque** در OAuth2 استفاده می‌کند.
- اعتبارسنجی توکن از طریق `introspection endpoint` سرور Authorization انجام می‌شود (نتیجه JWT نیست).
- تمام کاربران داخلی سازمان در SSO موجودند (بدون کاربر محلی).

---

## اسناد برنامه‌ریزی (Planning)

تمام اسناد تحلیل، طراحی، برنامه‌ریزی و پیشرفت در پوشه `planning/` قرار دارند:

| فایل | توضیح |
|------|---------|
| `planning/README.md` | ایندکس اسناد برنامه‌ریزی |
| `planning/00_PROGRESS_DASHBOARD.md` | داشبورد پیشرفت با ۹۰ تسک و تیک چک‌باکس (هر تسک = یک کامیت) |
| `planning/GIT_COMMIT_CONVENTION.md` | کنوانسیون کامیت گیت و استراتژی شاخه‌ها |
| `planning/01_project_overview.md` | هدف، دامنه، ذی‌نفعان، KPI، محدودیت‌ها |
| `planning/02_requirements_analysis.md` | نیازمندی‌های عملکردی/غیرعملکردی، User Stories، معیارهای پذیرش (AC) |
| `planning/03_system_architecture.md` | معماری سیستم، لایه‌ها، ماژول‌ها، یکپارچه‌سازی‌ها |
| `planning/04_database_design.md` | ERD، جداول PostgreSQL، DDL، استراتژی نسخه‌سازی |
| `planning/05_backend_implementation_plan.md` | برنامه پیاده‌سازی بک‌اند (Java) |
| `planning/06_frontend_implementation_plan.md` | برنامه پیاده‌سازی فرانت‌اند (Angular) |
| `planning/07_api_specification.md` | مشخصات REST APIها (v1) |
| `planning/08_implementation_phases.md` | ۶ فاز اجرایی و بسته‌های مستمر با لیست تسک‌های چک‌باکس‌دار |
| `planning/09_testing_qa_plan.md` | استراتژی تست و QA |
| `planning/10_deployment_devops.md` | استقرار، Docker، بکاپ، مانیتورینگ |
| `planning/11_risk_management.md` | ماتریس ریسک‌ها |
| `planning/12_timeline_milestones.md` | گانت چارت و Milestoneها |
| `planning/13_wbs.md` | ساختار شکست کار (WBS)، فازبندی، وابستگی‌ها، برآورد نفرروز، RACI و ردیابی تسک‌ها |

---

## شروع سریع

### پیش‌نیازها
- Java 17 LTS
- Maven 3.9+
- Node.js 18+ و Angular CLI
- Docker و Docker Compose
- دسترسی به SSO سازمان (OAuth2 Opaque Token)

### ۰. تنظیم ابزارهای توسعه (ویندوز)
```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
. .\scripts\dev-env.ps1
```
این اسکریپت JDK 17 و Maven را در نشست جاری PowerShell فعال می‌کند (بدون تغییر دائمی تنظیمات سیستم).

### ۱. کلون کردن مخزن
```bash
git clone https://github.com/behroozmh/SoftwareProfile.git
cd SoftwareProfile
```

### ۲. آماده‌سازی متغیرهای محیطی و اجرای PostgreSQL در Docker
```powershell
Copy-Item .env.example .env
# مقدار DB_PASSWORD را در فایل .env تنظیم کنید
docker compose up -d postgres
docker compose ps
```
پس از اجرا، PostgreSQL روی `localhost:5432` در دسترس است و داده‌ها در Volume با نام `pgdata` نگهداری می‌شوند.

### ۳. اجرای بک‌اند
> ساختار چندماژولی `backend/` در تسک `B1-00` ایجاد شده و ماژول اجرایی آن `backend/application` است.
```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
. .\scripts\dev-env.ps1
cd backend
mvn -pl application -am spring-boot:run
```
برای اجرای کل استک (PostgreSQL + بک‌اند) در Docker (ایمیج بک‌اند به‌صورت چندمرحله‌ای از سورس Build می‌شود و به Build محلی Maven نیاز ندارد):
```powershell
docker compose --profile app up -d --build
```

### ۴. اجرای فرانت‌اند
> ساختار اولیه `frontend/` در فاز دو (تسک `F2-01`) ایجاد می‌شود.
```bash
cd frontend
npm install
ng serve
```

### ۵. دسترسی
- بک‌اند: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api/v3/api-docs`
- Health Check: `http://localhost:8080/api/actuator/health`
- فرانت‌اند: `http://localhost:4200`

> در حالت توسعه (`SECURITY_DEV_MODE=true`، پیش‌فرض محلی) احراز هویت با هدرهای `X-Dev-User` و `X-Dev-Roles` انجام می‌شود. در تولید با `SECURITY_DEV_MODE=false` توکن Opaque از طریق OAuth2 introspection سازمان اعتبارسنجی می‌شود.

### ۶. مستندات بک‌اند فاز یک
- [`docs/FRONTEND_INTEGRATION_GUIDE.md`](docs/FRONTEND_INTEGRATION_GUIDE.md) — راهنمای کامل اتصال فرانت‌اند، فهرست endpointها، قالب پاسخ/خطا و نقش‌ها
- [`docs/CODE_REVIEW_PHASE1.md`](docs/CODE_REVIEW_PHASE1.md) — گزارش Code Review، یافته‌های اصلاح‌شده و محدودیت‌ها
- [`docs/postman/SoftwareProfile-Phase1.postman_collection.json`](docs/postman/SoftwareProfile-Phase1.postman_collection.json) — مجموعه Postman فاز یک
- [`docs/postman/SoftwareProfile-local.postman_environment.json`](docs/postman/SoftwareProfile-local.postman_environment.json) — Environment محلی Postman
- Swagger UI هنگام اجرای بک‌اند در `http://localhost:8080/api/swagger-ui.html` در دسترس است.

---

## برنامه اجرای کار

بر اساس `planning/08_implementation_phases.md` و `planning/12_timeline_milestones.md`، پروژه در ۶ فاز به‌همراه بسته‌های مستمر مدیریت و تضمین کیفیت اجرا می‌شود. شروع برنامه ۱۴۰۵/۱۰/۰۱ (۲۰۲۶-۱۲-۲۲) و افق زمانی آن ۲۶ هفته تا ۱۴۰۶/۰۳/۳۱ (۲۰۲۷-۰۶-۲۱) است.

| فاز | توضیح | بازه هفته | زمان تقریبی |
|------|---------|:---:|-------------|
| فاز صفر | تحلیل، طراحی و آماده‌سازی محیط | ۱ تا ۴ | ۴ هفته |
| فاز یک | هسته بک‌اند و پایگاه داده | ۴ تا ۱۱ | ۸ هفته |
| فاز دو | هسته فرانت‌اند و چک‌لیست | ۸ تا ۱۵ | ۸ هفته |
| فاز سه | معماری، ریسک و وابستگی‌ها | ۱۲ تا ۱۹ | ۸ هفته |
| فاز چهار | داشبورد و گزارش‌ها | ۱۶ تا ۲۲ | ۷ هفته |
| فاز پنج | تست، استقرار و پایلوت | ۱۹ تا ۲۶ | ۸ هفته |
| مستمر | مدیریت پروژه و تضمین کیفیت | ۱ تا ۲۶ | سراسر برنامه |
| **کل** | **۸۰ تسک محصولی + ۱۰ تسک مستمر** | **۱ تا ۲۶** | **۲۶ هفته / ۳۴۷ نفرروز** |

> **هشدار ظرفیت:** با تیم تأییدشده ۴٫۵ نفره و بهره‌وری ۶۰٪، ظرفیت مفید ۲٫۷ FTE (حدود ۳۵۱ نفرروز) است؛ یعنی نرخ اشغال حدود ۹۹٪ و حاشیه تنها ۴ نفرروز. توصیه می‌شود ۰٫۵ تا ۱٫۰ FTE به نقش‌های بک‌اند/QA افزوده شود. جزئیات در `planning/13_wbs.md` بخش ۱۳.۸ آمده است.

---

## داشبورد پیشرفت (تکمیل تسک‌ها)

هر تسک در `planning/00_PROGRESS_DASHBOARD.md` دارای تیک چک‌باکس است:

| علامت | معنی |
|:---:|------|
| `[ ]` | انجام نشده |
| `[~]` | در حال اجرا |
| `[x]` | انجام شده و کامیت شده |

### قاعده کامیت
هر تسک وقتی کامل شد:
1. تیک `[x]` در داشبورد زده می‌شود.
2. یک کامیت مجزا در گیت ثبت می‌شود بر اساس `planning/GIT_COMMIT_CONVENTION.md`.

مثال:
```bash
git commit -m "feat(software): implement software CRUD"
```

---

## معیارهای پذیرش (Acceptance Criteria)

پروژه زمانی قابل تحویل است که ۱۵ معیار زیر برقرار باشند (AC-01 تا AC-15)، از جمله:
- امکان ثبت تمام انواع نرم‌افزارهای سازمان
- کد یکتا برای هر نرم‌افزار
- تعریف چک‌لیست بدون تغییر کد
- نسخه‌بندی چک‌لیست و مستندات (سوابق قبلی تغییر نمی‌کنند)
- کنترل دسترسی در سطح نقش و نرم‌افزار
- داشبوردهای مدیریتی و خروجی Excel/PDF
- امکان بازبینی دوره‌ای اطلاعات

لیست کامل در `planning/02_requirements_analysis.md` موجود است و نگاشت آن به بسته‌های کاری در `planning/13_wbs.md` بخش ۱۳.۱۰ آمده است.

---

## مدیریت ریسک

لیست ریسک‌های اجرا و راهکارهای کاهش آن‌ها در `planning/11_risk_management.md` ثبت شده است. مهم‌ترین ریسک‌ها شامل همکاری تیم‌های توسعه، ناقص بودن اطلاعات Legacy، پیچیدگی چک‌لیست، قدیمی شدن اطلاعات و ریسک ظرفیت تیم (اشغال ۹۹٪) می‌باشد.

---

## مشارکت (Contributing)

1. یک شاخه از نوع `feature/` ایجاد کنید.
2. کد را بنویسید و تست‌های مربوطه را اجرا کنید.
3. یک کامیت مجزا بزنید (بر اساس کنوانسیون در `planning/GIT_COMMIT_CONVENTION.md`).
4. یک Pull Request باز کنید و منتظر Code Review بمانید.
5. پس از تأیید، ادغام به `develop` و در نهایت `main`.

---

## لایسنس

این پروژه تحت لایسنس MIT منتشر شده است. برای اطلاعات بیشتر فایل `LICENSE` را مراجعه کنید.

---

## تماس

تحلیل‌گر سیستم: تیم تحلیل نیازمندی‌های SAMANE  
پروژه: SAMANE — Software Portfolio, Inventory & Governance Management System  
نسخه: 2.0  
تاریخ: ۱۴۰۵/۰۹/۳۰
