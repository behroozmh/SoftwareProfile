# گزارش Code Review بک‌اند — فاز یک

> **تسک مرجع:** `B1-13` — Code Review ماژول‌های بک‌اند  
> **دامنه:** تمام ماژول‌های پیاده‌سازی‌شده در فاز یک (`common`، `identity-access`، `software-management`، `technology-management`، `infrastructure-management`، `document-management`، `audit-management`، `checklist-management`، `analysis-design` و `application`)  
> **تاریخ:** ۲۰۲۶-۱۲-۲۲  
> **نوع بازبینی:** خودبازبینی فنی توسط عامل توسعه‌دهنده (Self-review) همراه با تست یکپارچه واقعی روی PostgreSQL

---

## ۱. خلاصه اجرایی

بازبینی کد روی همه ماژول‌های فاز یک انجام شد. معماری Modular Monolith با وابستگی یک‌طرفه بین ماژول‌ها حفظ شده، هیچ وابستگی چرخه‌ای در POMها وجود ندارد و منطق دامنه در لایه `service` با تراکنش‌های مشخص قرار گرفته است. در جریان بازبینی، چند نکته رفتاری و امنیتی اصلاح شد و در پایان، کل مجموعه تست‌های یکپارچه (۱۳ تست در ۶ کلاس) روی PostgreSQL واقعی سبز شد.

| حوزه | نتیجه |
|------|:---:|
| ساختار ماژول‌ها و وابستگی‌ها | قابل قبول |
| امنیت و کنترل دسترسی | قابل قبول (با یادداشت‌های بخش ۵) |
| اعتبارسنجی ورودی و مدیریت خطا | قابل قبول |
| تراکنش‌ها و یکپارچگی داده | قابل قبول |
| پوشش تست یکپارچه | قابل قبول |
| آمادگی اتصال فرانت‌اند | قابل قبول |

---

## ۲. دامنه بازبینی و چک‌لیست

### ۲.۱ معماری و ساختار
- [x] جداسازی ماژول‌ها بر اساس دامنه و عدم دسترسی مستقیم به Repository ماژول‌های دیگر (به‌جز سرویس‌های عمومی `SoftwareLookupService`، `DocumentStorageService` و `AuditService`).
- [x] استفاده از `AuditableEntity` مشترک برای فیلدهای حسابرسی (`createdBy`، `createdDate`، `lastModifiedBy`، `lastModifiedDate`).
- [x] قرار دادن bootstrap اجرایی در ماژول `application` و جلوگیری از قرار گرفتن منطق دامنه در آن.
- [x] استفاده از DTOهای Java Record با اعتبارسنجی Bean Validation در مرز Controller.

### ۲.۲ امنیت
- [x] Security پیش‌فرض stateless، غیرفعال‌سازی CSRF برای API بدون Session، و تنظیم هدرهای امنیتی (`X-Content-Type-Options: nosniff`، `X-Frame-Options: DENY`، `Content-Security-Policy: default-src 'self'`، `Referrer-Policy: no-referrer`).
- [x] کنترل دسترسی متدها با `@EnableMethodSecurity` و `@PreAuthorize` بر اساس نقش‌های `ADMIN`، `SOFTWARE_OWNER`، `ARCHITECT`، `ANALYST`، `SECURITY_EXPERT`، `QA_MANAGER` و `VIEWER`.
- [x] حالت توسعه با `DevAuthFilter` (هدرهای `X-Dev-User` و `X-Dev-Roles`) فقط با `app.security.dev-mode=true` فعال است؛ در حالت تولید `OAuth2` opaque token introspection فعال می‌شود و claim `roles` به authorityهای `ROLE_*` نگاشت می‌شود.
- [x] بررسی شد که endpointهای نوشتن با نقش `VIEWER` پاسخ `403` می‌دهند و endpointهای عمومی Swagger/Health/Login بدون احراز هویت در دسترس‌اند.
- [x] اعتبارسنجی نوع و حجم فایل بارگذاری‌شده در `DocumentStorageService` (پسوندهای مجاز، سقف ۱۰۰ مگابایت، فایل خالی) و رد پسوندهای غیرمجاز با `400`.

### ۲.۳ داده و تراکنش
- [x] Migrationهای Flyway شامل کل جداول ERD، کلیدهای خارجی، ایندکس‌های اصلی، توالی کد نرم‌افزار و داده اولیه نقش‌ها.
- [x] ذخیره محتوای فایل‌ها در `document_version.file_data` از نوع `BYTEA` (بدون ذخیره روی فایل‌سیستم).
- [x] استفاده از `saveAndFlush` در به‌روزرسانی نرم‌افزار برای تضمین ثبت مقادیر واقعی در audit.
- [x] ثبت audit در همان تراکنش عملیات دامنه؛ در صورت rollback تراکنش، رکورد audit نیز باقی نمی‌ماند.

### ۲.۴ کیفیت کد و خطاها
- [x] مدیریت متمرکز خطاها در `GlobalExceptionHandler` با قالب یکسان `ApiResponse` و کدهای وضعیت استاندارد (۴۰۰، ۴۰۴، ۴۰۹، ۴۰۳، ۵۰۰).
- [x] افزودن هندلر برای `MaxUploadSizeExceededException`، `MultipartException` و `MissingServletRequestPartException`.
- [x] بررسی نام‌گذاری‌ها، عدم وجود کد مرده و حذف فایل‌های marker بی‌استفاده (مانند `InfrastructureRepositories.java`).

---

## ۳. یافته‌ها و اصلاحات انجام‌شده در جریان بازبینی

| # | شدت | ماژول | یافته | اقدام |
|:---:|:---:|------|------|------|
| ۱ | متوسط | `checklist-management` | فراخوانی `GET /instances/{id}/score` باعث ذخیره مجدد نمونه، تغییر `assessedBy/assessedDate` و ثبت رکورد audit در یک عملیات خواندنی می‌شد. | محاسبه امتیاز به دو مسیر تقسیم شد: `getScore` فقط‌خواندنی است و ذخیره‌سازی/audit فقط پس از ثبت پاسخ انجام می‌شود. |
| ۲ | متوسط | `software-management` | در `PUT /software/{id}` ممکن بود مقادیر audit پیش از flush شدن تغییرات خوانده شوند. | استفاده از `saveAndFlush` پیش از ساخت `newValues` برای audit. |
| ۳ | متوسط | `checklist-management` | ارسال پاسخ با `status` نامعتبر (خارج از وضعیت‌های FR-04) پذیرفته می‌شد. | افزودن مجموعه `ALLOWED` در `ChecklistStatuses` و رد وضعیت نامعتبر با `400`. |
| ۴ | کم | `runtime` | خطاهای مربوط به بخش فایل multipart پیام عمومی نداشتند و ممکن بود پاسخ خام Spring برگردد. | افزودن هندلرهای `MaxUploadSizeExceededException`، `MultipartException` و `MissingServletRequestPartException`. |
| ۵ | کم | `checklist-management` | ساخت نمونه با `templateVersionId` غیرفعال با خطای مبهم رد می‌شد. | واکشی نسخه بدون شرط فعال بودن و سپس کنترل فعال بودن قالب در `createInstance`؛ امکان استفاده از نسخه‌های قدیمی برای نمونه‌های جدید/بازتولید آسان‌تر شد. |
| ۶ | کم | `document-management` / `checklist-management` | منطق نگاشت MIME در چند نقطه تکرار شده بود. | تجمیع در `DocumentStorageService.mimeType` و استفاده در Controllerهای مستندات و شاهد چک‌لیست. |
| ۷ | کم | `checklist-management` | امکان دانلود فایل شاهد چک‌لیست از طریق API وجود نداشت. | افزودن `GET /v1/checklist/evidence/{id}/download` با خروجی باینری و هدرهای مناسب. |

---

## ۴. اعتبارسنجی و تست

- اجرای `mvn -f backend/pom.xml -B clean verify` روی JDK 17 و Maven 3.10.
- تست‌های یکپارچه با `@SpringBootTest` + `MockMvc` + `@Transactional` روی PostgreSQL واقعی (پایگاه‌داده `software_portfolio_test`).
- پوشش تست‌ها:

| کلاس تست | سناریوهای کلیدی |
|----------|------------------|
| `SoftwarePortfolioApplicationTests` | بارگذاری Context، اجرای Flyway و validate اسکیما |
| `SoftwareApiIntegrationTest` | CRUD نرم‌افزار، کد یکتا `SW-xxxxxx`، نسخه‌بندی، حذف منطقی، audit، RBAC، هدرهای امنیتی، OpenAPI، ورود/خروج و مدیریت نقش/دسترسی |
| `TechnologyAndInfrastructureIntegrationTest` | کاتالوگ فناوری، یکتایی نام، تخصیص فناوری به نرم‌افزار، محیط/سرور/دیتابیس/API و نمای زیرساخت |
| `DocumentApiIntegrationTest` | بارگذاری چندبخشی، ذخیره در `BYTEA`، نسخه‌بندی، دانلود نسخه‌ها، تأیید، رد پسوند/فایل خالی و کنترل دسترسی |
| `ChecklistApiIntegrationTest` | قالب پویا و نسخه‌بندی، نمونه چک‌لیست، انواع پاسخ، شاهد در `document_version` با `document_id=NULL`، دانلود شاهد، فرمول امتیاز وزن‌دار، حذف سؤال «نامرتبط» و اعتبارسنجی نوع فایل |
| `AnalysisDesignIntegrationTest` | ۱۱ دسته تحلیل و طراحی، به‌روزرسانی دسته، اتصال مستند با کنترل مالکیت نرم‌افزار و کنترل دسترسی |

- نتیجه نهایی: **۱۳ تست، صفر شکست، صفر خطا**.

---

## ۵. نکات باقی‌مانده و توصیه‌های پیش از تولید

1. **تأیید انسانی:** این گزارش یک خودبازبینی فنی است؛ پیش از استقرار تولید، تأیید مستقل تحلیل‌گر/تیم فنی مطابق DoD توصیه می‌شود.
2. **Build ایمیج Docker:** به دلیل خطای `403 Forbidden` رجیستری Docker Hub در محیط اجرای فعلی، Build ایمیج `backend` (پایه `eclipse-temurin:17-jdk-alpine`) قابل آزمایش نبود؛ پیکربندی Compose و اجرای محلی JAR تأیید شده است. در محیط دارای دسترسی رجیستری باید `docker compose --profile app up -d --build` اجرا و سلامت کانتینر بررسی شود.
3. **محدودیت فعلی سطح دسترسی در سطح نرم‌افزار:** جدول `software_access` و endpoint تخصیص دسترسی پیاده‌سازی شده است، اما اعمال محدودیت رکوردی بر اساس `software_access` در `@PreAuthorize` فعلاً فقط در سطح نقش انجام می‌شود؛ اعمال کامل در فازهای بعدی یا در صورت نیاز امنیتی قابل تکمیل است.
4. **حالت تولید SSO:** حالت `dev-mode=false` از opaque token introspection استفاده می‌کند؛ تست خودکار با SSO واقعی نیازمند محیط سازمانی و اعتبارنامه معتبر است و در این محیط انجام نشده است.
5. **حجم فایل:** تنظیمات Spring Multipart و سرویس ذخیره‌سازی سقف ۱۰۰ مگابایت را اعمال می‌کنند؛ تست بار/حجم واقعی ۱۰۰ مگابایتی در محیط CI توصیه می‌شود.
