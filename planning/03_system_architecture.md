# ۳. معماری سیستم

## ۳.۱ الگو معماری
برای این سامانه از الگو **Modular Monolith** استفاده می‌شود. دلیل انتخاب این الگو:
- سادگی در استقرار و نگهداری در ابتدا
- امکان جداسازی منطقی ماژول‌ها برای آینده (Micro-servicesization)
- کاهش سربارNetworkی بین سرویس‌ها
- همگامیت با دیتابیس واحد PostgreSQL

## ۳.۲ لایه‌بندی archesitektura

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

###توضیح لایه‌ها

| لایه | explain | فناوری |
|------|---------|---------|
| Presentation | رابط کاربری و consume API | Angular, TypeScript, HTML/CSS |
| API Layer | نقاط اینترسیح REST، اعتبارسنجی ورودی، مدیریت خطا | Spring Boot Controllers, DTO, Validation |
| Service Layer | منطق تجاری، оркеstrاسیون، محاسبه امتیاز و ریسک | Spring @Service, Business Logic |
| Domain Layer | موجودیتها و قوانین penicilliniz | Java Entities, Domain Services |
| Infrastructure | دسترسی به داده، ذخیره فایل در DB، احراز هویت، لاگ | Spring Data JPA, Hibernate, PostgreSQL, Spring Security |

## ۳.۳ ماژول‌های بک-André (Backend Modules)

هر ماژول مرز مسئولیت مشخص دارد و دسترسی مستقیم به جداول سایر ماژول‌ها از طریق Interface محدود شده است.

1. `software-management` — شناسانه نرم‌افزار، مالک، team، نسخه
2. `checklist-management` — قالب چک‌لیست، سوال، پاسخ، شاهد، امتیاز
3. `analysis-design` — اطلاعات تحلیلی و طراحی (۱۱ دسته‌بندی)
4. `architecture-management` — معماری، ماژول، ADR
5. `technology-management` — کاتالوگ فناوری، نسخه، پشتیبانی
6. `infrastructure-management` — محیط، سرور، استقرار
7. `document-management` — بارگذاری، نسخه‌بندی، تأیید مستندات (فایل در دیتابیس)
8. `risk-management` — ریسک، بدهی فنی، چرخه عمر فناوری
9. `workflow-management` — گردش کار، taskها، تاییدیه‌ها
10. `reporting` — داشبورد، گزارش‌های تحلیلی، خروجی Excel/PDF
11. `identity-access` — کاربران، نقش‌ها، دسترسی‌ها، SSO
12. `audit-management` — تاریخچه تغییرات، لاگ عملیات حساس

## ۳.۴integrations

| سامانه خارجی | نوع اتصال | explain |
|-------------|-----------|---------|
| SSO سازمان | OAuth2 (Opaque Token) | احراز هویت با introspection endpoint و استخراج اطلاعات کاربر |
| PostgreSQL | Docker | دیتابیس اصلی و ذخیره فایل‌های مستندات (BYTEA در یک جدول واحد) |
| CI/CD | حذف شده (فاز آینده) | — |
| Monitoring | REST / Prometheus (در نسخه‌های آینده) | نمایش وضعیت عملیاتی نرم‌افزارها |

## ۳.۵ رسم یا diagram تولیدی (متنی)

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
- ثبت تاریخچه تغییرات برای همه موجودیت‌های pivol (CreatedBy, CreatedDate, LastModifiedBy, LastModifiedDate)
- اعتبارسنجی فایل‌های بارگذاری‌شده (نوع و حجم)
- ذخیره فایل‌ها در دیتابیس PostgreSQL (جدول `document_version`، نوع داده BYTEA)
- عدم ذخیره Symbol/ رمز عبور در جداول زیرساخت (فقط مرجع امن)
- لاگ ساختارمند و متمرکز برای عملیات حساس (تأیید، حذف، تغییر وضعیت)

## ۳.۷ استراتژی نسخه‌بندی

- هر تغییر در قالب چک‌لیست → نسخه جدید (Template Version)
- پاسخ‌ها به نسخه مربوطه متصل می‌مانند (Versioning)
- مستندات: نسخه‌بندی فایل (Document Version)
- نرم‌افزار: نسخه‌بندی شناسانه (Software Version)
- تغییر قالب سوابق قبلی را تغییر نمی‌دهد (Immutable History)