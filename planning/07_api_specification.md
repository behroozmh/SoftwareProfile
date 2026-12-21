# ۷. مشخصات API

در این فایل نقاط انتهایی (Endpoints) REST کلیدی سامانه برای بک‌اند Java و فرانت‌اند Angular تعریف شده است. تمام APIها تحت مسیر `/api/v1` قرار می‌گیرند و پاسخ در قالب JSON بازگردانده می‌شود.

## ۷.۱ احراز هویت و کاربران

| متد | مسیر | توضیح | دسترسی |
|------|------|---------|----------|
| POST | `/api/v1/auth/login` | ورود از طریق SSO با توکن Opaque | Public |
| POST | `/api/v1/auth/logout` | خروج از سامانه | Authenticated |
| GET  | `/api/v1/users/me` | اطلاعات کاربر جاری (از طریق introspection SSO) | Authenticated |
| GET  | `/api/v1/users` | لیست کاربران | Admin |
| GET  | `/api/v1/roles` | لیست نقش‌ها | Admin |
| POST | `/api/v1/roles` | ایجاد نقش جدید | Admin |
| PUT  | `/api/v1/software/{id}/access` | تعریف دسترسی کاربران به یک نرم‌افزار | Software Owner / Admin |

## ۷.۲ مدیریت نرم‌افزارها (MOD-01)

| متد | مسیر | توضیح | Body |
|------|------|---------|------|
| POST | `/api/v1/software` | ایجاد شناسنامه جدید | SoftwareCreateDTO |
| GET  | `/api/v1/software` | لیست نرم‌افزارها (فیلتر، pagination) | Query Params |
| GET  | `/api/v1/software/{id}` | جزئیات شناسنامه | - |
| PUT  | `/api/v1/software/{id}` | به‌روزرسانی شناسنامه | SoftwareUpdateDTO |
| DELETE | `/api/v1/software/{id}` | حذف منطقی (is_active=false) | - |
| GET  | `/api/v1/software/{id}/versions` | لیست نسخه‌ها | - |
| POST | `/api/v1/software/{id}/versions` | افزودن نسخه جدید | SoftwareVersionDTO |

## ۷.۳ مدیریت چک‌لیست (MOD-03)

| متد | مسیر | توضیح |
|------|------|---------|
| GET  | `/api/v1/checklist/templates` | لیست قالب‌های چک‌لیست |
| POST | `/api/v1/checklist/templates` | ایجاد قالب جدید (بدون تغییر کد) |
| GET  | `/api/v1/checklist/templates/{id}/versions` | نسخه‌های قالب |
| GET  | `/api/v1/checklist/instances?softwareId={id}` | نمونه چک‌لیست یک نرم‌افزار |
| POST | `/api/v1/checklist/instances` | ایجاد نمونه چک‌لیست برای نرم‌افزار |
| GET  | `/api/v1/checklist/instances/{id}/responses` | پاسخ‌های یک نمونه |
| POST | `/api/v1/checklist/instances/{id}/responses` | ثبت/به‌روزرسانی پاسخ‌ها |
| POST | `/api/v1/checklist/responses/{id}/evidence` | بارگذاری فایل شاهد |
| GET  | `/api/v1/checklist/instances/{id}/score` | محاسبه و دریافت امتیاز دسته |

## ۷.۴ تحلیل و طراحی (MOD-02)

| متد | مسیر | توضیح |
|------|------|---------|
| GET  | `/api/v1/analysis/{softwareId}` | دریافت همه دسته‌بندی‌های تحلیل و طراحی |
| PUT  | `/api/v1/analysis/{softwareId}/{category}` | به‌روزرسانی یک دسته‌بندی (مثلاً BA, RE, AR) |
| POST | `/api/v1/analysis/{softwareId}/documents` | لینک مستند به دسته‌بندی تحلیل |

## ۷.۵ معماری، وابستگی‌ها و زیرساخت (MOD-04, MOD-05, MOD-06)

| متد | مسیر | توضیح |
|------|------|---------|
| GET  | `/api/v1/architecture/{softwareId}` | اهمیت معماری، ماژول‌ها، ADR |
| POST | `/api/v1/architecture/{softwareId}/modules` | افزودن ماژول جدید |
| GET  | `/api/v1/technology/catalog` | کاتالوگ فناوری‌های سازمان |
| POST | `/api/v1/software/{id}/technologies` | ثبت فناوری استفاده‌شده |
| GET  | `/api/v1/infrastructure/{softwareId}` | محیط‌ها و سرورهای استقرار |
| POST | `/api/v1/infrastructure/environments` | ایجاد محیط جدید |
| GET  | `/api/v1/dependencies?sourceId={id}&targetId={id}` | بررسی وابستگی بین دو نرم‌افزار |
| POST | `/api/v1/dependencies` | ثبت وابستگی جدید |

## ۷.۶ مستندات (MOD-07)

| متد | مسیر | توضیح |
|------|------|---------|
| GET  | `/api/v1/documents?softwareId={id}` | لیست مستندات یک نرم‌افزار |
| POST | `/api/v1/documents/upload` | بارگذاری فایل مستند (Multipart) |
| GET  | `/api/v1/documents/{id}/download` | دانلود نسخه فایل (فایل باینری از دیتابیس) |
| GET  | `/api/v1/documents/{id}/versions` | تاریخچه نسخه‌های فایل |
| PUT  | `/api/v1/documents/{id}/approve` | تأیید مستند توسط مسئول |

## ۷.۷ ریسک و بدهی فنی (MOD-08)

| متد | مسیر | توضیح |
|------|------|---------|
| GET  | `/api/v1/risks?softwareId={id}` | لیست ریسک‌ها |
| POST | `/api/v1/risks` | ثبت ریسک جدید |
| PUT  | `/api/v1/risks/{id}` | به‌روزرسانی وضعیت رسیدگی |
| GET  | `/api/v1/technical-debts?softwareId={id}` | لیست بدهی‌های فنی |
| POST | `/api/v1/technical-debts` | ثبت بدهی فنی جدید |

## ۷.۸ گردش کار و بازبینی دوره‌ای (MOD-09)

| متد | مسیر | توضیح |
|------|------|---------|
| GET  | `/api/v1/workflow/instances?softwareId={id}` | نمونه‌های گردش کار |
| POST | `/api/v1/workflow/instances` | ایجاد گردش کار تأیید شناسنامه |
| GET  | `/api/v1/workflow/tasks?userId={id}` | وظایف منتظر تأیید کاربر |
| POST | `/api/v1/workflow/tasks/{id}/approve` | تأیید وظیفه |
| POST | `/api/v1/workflow/tasks/{id}/reject` | رد و درخواست اصلاح |
| GET  | `/api/v1/workflow/reviews/due` | لیست بازبینی‌های دوره‌ای سررسیدشده |
| POST | `/api/v1/workflow/reviews/{softwareId}/schedule` | زمان‌بندی بازبینی دوره‌ای شناسنامه |
| PUT  | `/api/v1/workflow/reviews/{id}/complete` | ثبت نتیجه بازبینی دوره‌ای |

## ۷.۹ داشبورد و گزارش‌ها (MOD-10)

| متد | مسیر | توضیح |
|------|------|---------|
| GET  | `/api/v1/reports/dashboard` | داده‌های داشبورد کلان (شمارش‌ها) |
| GET  | `/api/v1/reports/software-by-unit` | شمارش نرم‌افزارها به تفکیک واحد |
| GET  | `/api/v1/reports/technology-distribution` | توزیع فناوری‌ها |
| GET  | `/api/v1/reports/high-risks` | شمارش ریسک‌های بالا |
| GET  | `/api/v1/reports/technical-debts` | شمارش بدهی‌های فنی |
| GET  | `/api/v1/reports/export/excel?reportType={type}` | خروجی Excel |
| GET  | `/api/v1/reports/export/pdf?reportType={type}` | خروجی PDF |

## ۷.۱۰ قالب پاسخ API

```json
{
  "success": true,
  "timestamp": "2026-09-29T16:30:00Z",
  "traceId": "a1b2c3d4",
  "data": { ... },
  "pagination": {
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8
  },
  "errors": null
}
```

## ۷.۱۱ کدهای خطا استاندارد

| کد HTTP | توضیح |
|---------|---------|
| 200 | موفقیت |
| 201 | ایجاد با موفقیت |
| 204 | محتوای خالی (حذف موفق) |
| 400 | خطای اعتبارسنجی ورودی |
| 401 | غیرمجاز (توکن نامعتبر) |
| 403 | دسترسی کافی نیست |
| 404 | منبع یافت نشد |
| 409 | تضاد (مثلاً کد نرم‌افزار تکراری) |
| 500 | خطای سرور داخلی |

## ۷.۱۲ Security Headers

تمام پاسخ‌های API باید شامل هدرهای امنیتی زیر باشند:
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `Content-Security-Policy`
- `Strict-Transport-Security` (در محیط Production)
