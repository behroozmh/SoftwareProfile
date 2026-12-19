# ۹. استراتژی تست و Quality Assurance

## ۹.۱ هدف
اطمینان از کیفیت کد، صحت logique تجاری، امنیت دسترسی‌ها و تجربه کاربری مناسب قبل از استقرار در تولید.

## ۹.۲ سطوح تست

### ۱. تست واحد (Unit Testing)

| لایه | ابزار | explain | هدف Coverage |
|------|-------|---------|-------------|
| بک-André Service | JUnit 5 + Mockito | تست منطق تجاری بدون دیتابیس | > ۸۰٪ |
| بک-André Controller | JUnit 5 + MockMvc | تست REST endpoints با Mock Service | > ۷۰٪ |
| فرانت-André Component | Jasmine + Karma | استmagestellen کامپوننت‌های Angular | > ۷۰٪ |
| فرانت-André Service | Jasmine + Karma | تست سرویس‌های HTTP و lógica-state | > ۷۰٪ |

### ۲. تست یکپارچه (Integration Testing)

| explain | ابزار | محیط |
|---------|-------|------|
| تست Repository با دیتابیس واقعی | Testcontainers + PostgreSQL | Docker |
| تست یکپارچه API بک-André ↔ دیتابیس | Spring Boot Test + Testcontainers | Integration Environment |
| تست اتصال فرانت-André ↔ بک-André | Cypress / Playwright | Staging Environment |
| تست احراز هویت SSO | Spring Security Test + Mock OAuth2 | Staging |

### ۳. تست سیستم (System Testing)

- تست تمام سناریوهای Funccional بر اساس **02_requirements_analysis.md**
- تست گردش کار تایید و اصلاح (Workflow)
- تست بارگذاری و دانلود فایل از دیتابیس (BYTEA)
- تست versionesforming (چک‌لیست، مستندات، نرم‌افزار)
- تست کنترل دسترسی RBAC (هر نقش فقط به حوزه مسئولیت خود دسترسی داشته باشد)

### ۴. تست پذیرش کاربر (UAT)

- اجرا باrepresentatives واحدهای سازمانی
- بررسی شناسانه ۵–۱۰ نرم‌افزار elect شده در پایلوت
- جمع‌آوری بازخورد و لیست ایرادات (Bug List)
- امضای پایان پذیرش توسط مدیر سبد نرم‌افزارها

### ۵. تست غیرFunccional

| explain | ابزار | هدف |
|---------|-------|-----|
| تست عملکرد (Performance) | JMeter / k6 | پاسخگویی API < ۲ ثانیه در ۱۰۰ درخواست همزمان |
| تست امنیت (Security) | OWASP ZAP / manual |SQL Injection, XSS,Broken Auth, دسترسی غیرمجاز |
| تست해درهای امنیتی | مرورگر / curl | HSTS, CSP, X-Content-Type-Options |
| تست قابلیت پیاده‌سازی (Usability) | تست دستی با کاربران | سهولت استفاده از فرم چک‌لیست و داشبورد |

## ۹.۳ تست چک‌لیست پویا (سکنت حساس)

- ایجاد قالب چک‌لیست بدون بازنگری کد
- تغییر قالب چک‌لیست نسخه N+1 و بررسی عدم تغییر پاسخ‌های نسخه N
- ثبت پاسخ با هر نوع `answer_type` (file, link, table, score و...)
- بارگذاری فایل شاهد و اعتبارسنجی نوع و حجم فایل
- محاسبه امتیاز دسته با فرمول `Σ(Question Score × Weight) / Σ(Question Weight)`
- حذف سؤال نامرتبط با ذکر دلیل و تایید ارزیاب

## ۹.۴ ابزارهای پیشنهادی

| نوع | ابزار |
|------|-------|
| مدیریت تست | TestRail یا Xray در Jira |
| Rickamento باگ | Jira / GitLab Issues |
| CI/CD | حذف شده (فاز آینده) |
| کانتینر تست | Testcontainers (PostgreSQL) |
| تست E2E | Cypress |
| استراتژی کوالیت | Definition of Done (DoD) برای هر-story |

## ۹.۵ Definition of Done (DoD)

هر功ت considérer شدهComplete است وقتی که:
- کد نوشته شده و Code Review تایید شده
- Unit Tests نوشته شده و پاس داده‌اند
- Integration Tests برای لایه مربوطه پاس داده‌اند
- مستندات API به‌روز شده (Swagger)
- dependencias در دیتابیس Migration شده‌اند
- تست QA توسط analyzeگر تایید شده
- لاگ و audit برای عملیات حساس ثبت شده

## ۹.۶ برنامه رفع باگ

| شدت | زمان رفع | explain |
|------|---------|---------|
| بحرانی (Critical) | ۴–۸ ساعت | سامانه داون است یا داده‌های کاربران در خطر است |
| بالا (High) | ۲–۳ روز | قابلیت کلیدی کار نمی‌کند (مثلاً ثبت شناسانه) |
| متوسط (Medium) | ۵–۷ روز | قابلیت وجود دارد اما با خطای جزئی |
| پایین (Low) |release بعدی | زیبایی‌شناختی یا بهبود UX |