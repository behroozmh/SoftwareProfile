# SoftwareProfile

سامانه شناسانه و مدیریت دارایی‌های نرم‌افزاری سازمان  
(Software Portfolio, Inventory & Governance Management System)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
[![Spring Boot 3.x](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![Angular 16+](https://img.shields.io/badge/Angular-16%2B-red.svg)](https://angular.io/)
[![PostgreSQL 15](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://www.postgresql.org/)
[![OAuth2 Opaque Token](https://img.shields.io/badge/Auth-OAuth2%20Opaque-purple.svg)](https://oauth.net/2/)

---

## مروری بر پروژه

این سامانه یک مرجع اطلاعاتی متمرکز و قابل اتکا برای ثبت، نگهداری، ارزیابی و مدیریت چرخه عمر نرم‌افزارهای تولیدشده در سازمان است. الهدف ایجاد سه خروجی اصلی:

1. **کاتالوگ جامع نرم‌افزارها:** مرجع رسمی مشخصات عمومی، فنی، معماری، زیرساختی و عملیاتی نرم‌افزارهای سازمان.
2. **نظام ارزیابی تحلیل و طراحی:** چارچوب استاندارد برای کنترل وجود مستندات و ارزیابی کیفیت فرآیند تولید نرم‌افزار.
3. **ابزار مدیریت سبد نرم‌افزارها:** امکان تحلیل ریسک، بدهی فنی، وابستگی‌ها، وضعیت فناوری‌ها و برنامه‌ریزی برای ارتقای نرم‌افزارها.

---

## استک فنی

| لایه | فناوری | نسخه |
|------|--------|------|
| فرانت‌اند | Angular | 16+ |
| بک-André | Java + Spring Boot | 17 LTS + 3.x |
| احراز هویت | OAuth2 (توکن Opaque) + SSO سازمان | introspection endpoint |
| پایگاه داده | PostgreSQL | 15+ (در Docker) |
| ذخیره فایل‌ها | دیتابیس PostgreSQL (جدول واحد `document_version`, نوع داده `BYTEA`) | — |
|ORM | Spring Data JPA + Hibernate | 6.x |
| اسناد API | OpenAPI 3 (Swagger UI) | — |
| ساخت | Maven | 3.9+ |
| استقرار | Docker + Docker Compose | — |

---

## معماری سامانه

الگو معماری: **Modular Monolith**  
سامانه از ۱۰ زیرسیستم اصلی و ۱۲ ماژول بک-André تشکیل شده است:

| کد | زیرسیستم | explain مختصر |
|----|-----------|---------------|
| MOD-01 | مدیریت نرم‌افزارها | ثبت شناسانه، کد یکتا، مالک، team، چرخه عمر |
| MOD-02 | مدیریت تحلیل و طراحی | ثبت اطلاعات تحلیلی و طراحی در قالب فرم استاندارد |
| MOD-03 | مدیریت چک‌لیست | تعریف قالب، سوال، وزن، معیار پذیرش و وابستگی (پویا) |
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
- تمام کاربران داخلی سازمان در SSO موجودند (بدون کاربر لوکال).

---

## داکیومنت‌های برنامه‌ریزی (Planning)

تمام اسناد تحلیل، طراحی، برنامه‌ریزی و پیشرفت در پوشه `planning/` قرار دارند:

| فایل | explain |
|------|---------|
| `planning/README.md` | ایندex داکیومنت‌های برنامه‌ریزی |
| `planning/00_PROGRESS_DASHBOARD.md` | داشبورد پیشرفت با ۶۵ تسک و تیک چک‌باکس ( chaque تسک = یک کامیت) |
| `planning/GIT_COMMIT_CONVENTION.md` | کنوانسیون کامیت گیت و استراتژیBranch |
| `planning/01_project_overview.md` | هدف، دامنه، ذی‌نفعان، KPI، محدودیت‌ها |
| `planning/02_requirements_analysis.md` | نیازمندی‌های Funccional/غیرفunccional، User Stories، معیارهای پذیرش (AC) |
| `planning/03_system_architecture.md` | معماری سیستم، لایه‌ها، ماژول‌ها، integrateها |
| `planning/04_database_design.md` | ERD، جداول PostgreSQL، DDL، استراتژی نسخه‌سازی |
| `planning/05_backend_implementation_plan.md` | برنامه پیاده‌سازی بک-André (Java) |
| `planning/06_frontend_implementation_plan.md` | برنامه پیاده‌سازی فرانت-André (Angular) |
| `planning/07_api_specification.md` | تخصیص REST APIها (v1) |
| `planning/08_implementation_phases.md` | ۶ فاز اجرایی با لیست تسک‌های چک‌باکس‌دار |
| `planning/09_testing_qa_plan.md` | استراتژی تست و QA |
| `planning/10_deployment_devops.md` | استقرار، Docker، Bکاپ، مانیتورینگ |
| `planning/11_risk_management.md` | matrica ریسک‌ها |
| `planning/12_timeline_milestones.md` | گانت چارت و Mile-stone‌ها |
| `planning/13_wbs.md` | ساختار شکست کار (WBS)، فازبندی، وابستگی‌ها، برآورد نفرروز، RACI و ردیابی تسک‌ها |

---

## راهlaufbeginn (شروع سریع)

### پیش‌نیازها
- Java 17 LTS
- Maven 3.9+
- Node.js 18+ و Angular CLI
- Docker و Docker Compose
- دسترسی به SSO سازمان (OAuth2 Opaque Token)

### ۱. کلoning ریپازیتوری
```bash
git clone https://github.com/behroozmh/SoftwareProfile.git
cd SoftwareProfile
```

### ۲. اجرای دیتابیس PostgreSQL در Docker
```bash
docker-compose up -d postgres
```

### ۳. اجرای بک-André
```bash
cd backend
mvn spring-boot:run
```

### ۴. اجرای فرانت-André
```bash
cd frontend
npm install
ng serve
```

### ۵. دسترسی
- بک-André: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- فرانت-André: `http://localhost:4200`

---

##ielten проведения کار (برنامه اجرا)

بر اساس `planning/08_implementation_phases.md` پروژه در ۶ فاز اجرا می‌شود:

| فاز | explain | زمان تخمینی |
|------|---------|-------------|
| فاز صفر | تحلیل، طراحی و آماده‌سازی محیط | ۳–۴ هفته |
| فاز اول | هسته بک-André و پایگاه داده | ۵–۷ هفته |
| فاز دوم | هسته فرانت-André و چک‌لیست | ۴–۵ هفته |
| فاز سوم | معماری، ریسک و وابستگی‌ها | ۳–۴ هفته |
| فاز چهارم | داشبورد و گزارش‌ها | ۲–۳ هفته |
| فاز پنجم | تست، استقرار و پایلوت | ۲–۳ هفته |
| **کل** | | **۱۹–۲۶ هفته** |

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

لیست کامل در `planning/02_requirements_analysis.md` و `planning/08_implementation_phases.md` موجود است.

---

## مدیریت ریسک

لیست ریسک‌های اجرا و راهکارهای کاهش آن‌ها در `planning/11_risk_management.md` ثبت شده است. مهم‌ترین ریسک‌ها شامل همکاری تیم‌های توسعه، ناقص بودن اطلاعات Legacy، پیچیدگی چک‌لیست، و قدیمی شدن اطلاعات می‌باشد.

---

## مشارکت (Contributing)

1. یک branch از نوع `feature/` ایجاد کنید.
2. کد را بنویسید و تست‌های مربوطه را اجرا کنید.
3. یک کامیت مجزا بزنید (بر اساس کنوانسیون در `planning/GIT_COMMIT_CONVENTION.md`).
4. یک Pull Request باز کنید و منتظر Code Review بمانید.
5. پس از تایید، merge به `develop` و در نهایت `main`.

---

## لایسنس

این پروژه تحت لایسنس MIT منتشر شده است. برای اطلاعات بیشتر فایل `LICENSE` را مراجعه کنید.

---

## تماس

تحلیلگر سیستم: تیم تحلیل نیازمندی‌های SAMANE  
پروژه: SAMANE — Software Portfolio, Inventory & Governance Management System  
نسخه: 1.0  
تاریخ: ۱۴۰۵/۰۹/۲۹