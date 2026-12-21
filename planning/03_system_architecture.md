# ۳. معماری سیستم

## ۳.۱ الگوی معماری
برای این سامانه از الگوی **Modular Monolith** استفاده می‌شود. دلیل انتخاب این الگو:
- سادگی در استقرار و نگهداری در ابتدا
- امکان جداسازی منطقی ماژول‌ها برای آینده (حرکت به سمت Microservices)
- کاهش سربار شبکه‌ای بین سرویس‌ها
- هم‌راستایی با دیتابیس واحد PostgreSQL

## ۳.۲ لایه‌بندی معماری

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

### توضیح لایه‌ها

| لایه | توضیح | فناوری |
|------|---------|---------|
| Presentation | رابط کاربری و مصرف API | Angular, TypeScript, HTML/CSS |
| API Layer | نقاط انتهایی REST، اعتبارسنجی ورودی، مدیریت خطا | Spring Boot Controllers, DTO, Validation |
| Service Layer | منطق تجاری، هماهنگ‌سازی، محاسبه امتیاز و ریسک | Spring @Service, Business Logic |
| Domain Layer | موجودیت‌ها و قوانین دامنه | Java Entities, Domain Services |
| Infrastructure | دسترسی به داده، ذخیره فایل در DB، احراز هویت، لاگ | Spring Data JPA, Hibernate, PostgreSQL, Spring Security |

## ۳.۳ ماژول‌های بک‌اند (Backend Modules)

هر ماژول مرز مسئولیت مشخص دارد و دسترسی مستقیم به جداول سایر ماژول‌ها از طریق Interface محدود شده است.

1. `software-management` — شناسنامه نرم‌افزار، مالک، تیم، نسخه
2. `checklist-management` — قالب چک‌لیست، سؤال، پاسخ، شاهد، امتیاز
3. `analysis-design` — اطلاعات تحلیلی و طراحی (۱۱ دسته‌بندی)
4. `architecture-management` — معماری، ماژول، ADR
5. `technology-management` — کاتالوگ فناوری، نسخه، پشتیبانی
6. `infrastructure-management` — محیط، سرور، استقرار
7. `document-management` — بارگذاری، نسخه‌بندی، تأیید مستندات (فایل در دیتابیس)
8. `risk-management` — ریسک، بدهی فنی، چرخه عمر فناوری
9. `workflow-management` — گردش کار، وظایف (Tasks)، تأییدیه‌ها
10. `reporting` — داشبورد، گزارش‌های تحلیلی، خروجی Excel/PDF
11. `identity-access` — کاربران، نقش‌ها، دسترسی‌ها، SSO
12. `audit-management` — تاریخچه تغییرات، لاگ عملیات حساس

## ۳.۴ یکپارچه‌سازی‌ها (Integrations)

| سامانه خارجی | نوع اتصال | توضیح |
|-------------|-----------|---------|
| SSO سازمان | OAuth2 (Opaque Token) | احراز هویت با introspection endpoint و استخراج اطلاعات کاربر |
| PostgreSQL | Docker | دیتابیس اصلی و ذخیره فایل‌های مستندات (BYTEA در یک جدول واحد) |
| CI/CD | حذف شده (فاز آینده) | — |
| Monitoring | REST / Prometheus (در نسخه‌های آینده) | نمایش وضعیت عملیاتی نرم‌افزارها |

## ۳.۵ نمودار معماری (متنی)

```
[ Angular Frontend ]
      │ HTTPS / JSON
      ▼
[ Spring Boot Backend ]  <--->  [ PostgreSQL Database ]
      │                              ▲
      ▼                              │
[ SSO (Opaque Token Introspection) ]   [ فایل‌ها در جدول document_version ]
```

## ۳.۶ الزامات امنیتی معماری

- اتصال به SSO سازمان از طریق Spring Security OAuth2 Resource Server با **توکن Opaque**
- اعتبارسنجی توکن از طریق `introspection endpoint` (نتیجه JWT نیست)
- کنترل دسترسی در سطح متد با `@PreAuthorize` و نقش‌های سفارشی
- ثبت تاریخچه تغییرات برای همه موجودیت‌های اصلی (CreatedBy, CreatedDate, LastModifiedBy, LastModifiedDate)
- اعتبارسنجی فایل‌های بارگذاری‌شده (نوع و حجم)
- ذخیره فایل‌ها در دیتابیس PostgreSQL (جدول `document_version`، نوع داده BYTEA)
- عدم ذخیره Secret/رمز عبور در جداول زیرساخت (فقط مرجع امن)
- لاگ ساختارمند و متمرکز برای عملیات حساس (تأیید، حذف، تغییر وضعیت)

## ۳.۷ استراتژی نسخه‌بندی

- هر تغییر در قالب چک‌لیست ← نسخه جدید (Template Version)
- پاسخ‌ها به نسخه مربوطه متصل می‌مانند (Versioning)
- مستندات: نسخه‌بندی فایل (Document Version)
- نرم‌افزار: نسخه‌بندی شناسنامه (Software Version)
- تغییر قالب سوابق قبلی را تغییر نمی‌دهد (Immutable History)
