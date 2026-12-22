# راهنمای اتصال فرانت‌اند به بک‌اند — فاز یک

> **تسک مرجع:** `B1-14` — جمع‌بندی و آماده‌سازی برای اتصال فرانت‌اند  
> **مخاطب:** تیم فرانت‌اند Angular (فاز دو)  
> **Base URL محلی:** `http://localhost:8080/api`

---

## ۱. اطلاعات کلی

| مورد | مقدار |
|------|-------|
| Context Path | `/api` |
| نسخه API | `/v1` |
| Swagger UI | `http://localhost:8080/api/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/api/v3/api-docs` |
| Health | `http://localhost:8080/api/actuator/health` |
| مجموعه Postman | `docs/postman/SoftwareProfile-Phase1.postman_collection.json` |
| Environment Postman | `docs/postman/SoftwareProfile-local.postman_environment.json` |

---

## ۲. احراز هویت

### ۲.۱ حالت توسعه (پیش‌فرض محلی)

با `app.security.dev-mode=true` (پیش‌فرض `application.yml`) احراز هویت شبیه‌سازی می‌شود. هدرهای زیر را به درخواست‌ها اضافه کنید:

```http
X-Dev-User: dev-admin
X-Dev-Roles: ADMIN
```

نقش‌های مجاز: `ADMIN`، `SOFTWARE_OWNER`، `ARCHITECT`، `ANALYST`، `SECURITY_EXPERT`، `QA_MANAGER`، `VIEWER`.  
برای چند نقش، مقادیر را با کاما جدا کنید: `X-Dev-Roles: ANALYST,VIEWER`.

ورود آزمایشی:

```http
POST /api/v1/auth/login
Content-Type: application/json

{ "username": "dev-admin" }
```

### ۲.۲ حالت تولید (SSO Opaque Token)

با `SECURITY_DEV_MODE=false` بک‌اند توکن `Authorization: Bearer <opaque-token>` را از `introspection-uri` سازمان اعتبارسنجی می‌کند و نقش‌ها را از claim `roles` استخراج می‌کند. فرانت‌اند باید توکن opaque را در حافظه امن نگه دارد و در هر درخواست ارسال کند:

```http
Authorization: Bearer <opaque-token>
```

Endpoint `POST /api/v1/auth/login` در این حالت می‌تواند برای اعتبارسنجی اولیه توکن با بدنه `{ "token": "<opaque-token>" }` استفاده شود. `POST /api/v1/auth/logout` نیز برای پایان نشست در دسترس است.

---

## ۳. قالب پاسخ و خطا

### موفقیت

```json
{
  "success": true,
  "timestamp": "2026-12-22T12:00:00Z",
  "traceId": "a1b2c3d4",
  "data": { },
  "pagination": {
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8
  },
  "errors": null
}
```

`pagination` فقط در پاسخ‌های صفحه‌بندی‌شده (`GET /v1/software` و `GET /v1/checklist/templates`) برگردانده می‌شود.

### خطا

```json
{
  "success": false,
  "timestamp": "2026-12-22T12:00:00Z",
  "traceId": "a1b2c3d4",
  "data": null,
  "errors": ["پیام خطا"]
}
```

| کد HTTP | معنی | رفتار پیشنهادی Angular |
|---------|------|------------------------|
| 400 | اعتبارسنجی ورودی/فایل نامعتبر | نمایش `errors` در فرم |
| 401 | توکن نامعتبر/غایب | هدایت به صفحه ورود |
| 403 | نداشتن نقش کافی | نمایش پیام عدم دسترسی |
| 404 | منبع یافت نشد | نمایش پیام «یافت نشد» |
| 409 | تضاد (نام فناوری/نسخه تکراری) | نمایش خطای تکراری‌بودن |
| 500 | خطای سرور | نمایش پیام عمومی و لاگ خطا |

---

## ۴. نقش‌ها و دسترسی خلاصه

| عملیات | نقش‌های مجاز |
|--------|--------------|
| مشاهده شناسنامه، فناوری‌ها، زیرساخت، مستندات، چک‌لیست، تحلیل و audit | هر کاربر احراز هویت‌شده |
| ایجاد/ویرایش نرم‌افزار و نسخه | `ADMIN`، `SOFTWARE_OWNER`، `ANALYST`، `ARCHITECT` |
| حذف منطقی نرم‌افزار | `ADMIN`، `SOFTWARE_OWNER` |
| مدیریت کاتالوگ فناوری | ایجاد/ویرایش: `ADMIN`، `ARCHITECT`، `ANALYST` — حذف: `ADMIN`، `ARCHITECT` |
| مدیریت سرور | `ADMIN`، `ARCHITECT` |
| ایجاد محیط/دیتابیس/API | `ADMIN`، `ARCHITECT`، `SOFTWARE_OWNER` |
| بارگذاری مستند/نسخه | `ADMIN`، `SOFTWARE_OWNER`، `ANALYST`، `ARCHITECT`، `SECURITY_EXPERT` |
| تأیید مستند | `ADMIN`، `SOFTWARE_OWNER`، `ARCHITECT`، `QA_MANAGER` |
| مدیریت کاربران/نقش‌ها | `ADMIN` |
| تخصیص دسترسی نرم‌افزار | `ADMIN`، `SOFTWARE_OWNER` |
| ایجاد قالب چک‌لیست و نسخه جدید | `ADMIN`، `ANALYST`، `QA_MANAGER` |
| ثبت پاسخ/شاهد و ویرایش تحلیل | `ADMIN`، `SOFTWARE_OWNER`، `ANALYST`، `ARCHITECT`، `SECURITY_EXPERT`، `QA_MANAGER` |

---

## ۵. فهرست Endpointهای فاز یک

### احراز هویت و کاربران
| متد | مسیر | توضیح |
|-----|------|-------|
| POST | `/v1/auth/login` | ورود (عمومی) |
| POST | `/v1/auth/logout` | خروج |
| GET | `/v1/users/me` | کاربر جاری و نقش‌ها |
| GET | `/v1/users` | لیست کاربران (`ADMIN`) |
| GET | `/v1/roles` | لیست نقش‌ها (`ADMIN`) |
| POST | `/v1/roles` | ایجاد نقش (`ADMIN`) — بدنه: `{ "code", "nameFa", "description" }` |
| PUT | `/v1/software/{softwareId}/access` | تخصیص دسترسی — بدنه: `{ "grants": [{ "userId", "accessLevel": "READ|WRITE|ADMIN" }] }` |

### شناسنامه نرم‌افزار
| متد | مسیر | توضیح |
|-----|------|-------|
| POST | `/v1/software` | ایجاد نرم‌افزار؛ کد یکتا `SW-000001` خودکار تولید می‌شود |
| GET | `/v1/software?name=&ownerUnit=&lifecycleStatus=&page=0&size=20` | لیست با فیلتر و صفحه‌بندی |
| GET | `/v1/software/{id}` | جزئیات |
| PUT | `/v1/software/{id}` | به‌روزرسانی (شامل فیلدهای `lifecycleStatus`، `importanceLevel`، `sensitivityLevel`، `ownerUnit` و...) |
| DELETE | `/v1/software/{id}` | حذف منطقی (`204`) |
| GET | `/v1/software/{id}/versions` | لیست نسخه‌ها |
| POST | `/v1/software/{id}/versions` | افزودن نسخه — بدنه: `{ "versionNumber": "1.0.0", "releaseDate": "2026-12-22", "changesSummary": "...", "lifecycleStatus": "..." }` |

نمونه ایجاد:

```json
{
  "nameFa": "سامانه مدیریت اسناد",
  "nameEn": "Document Management System",
  "description": "توضیح کوتاه",
  "ownerUnit": "واحد فناوری اطلاعات",
  "productOwner": "نام مالک محصول",
  "projectManager": "نام مدیر پروژه",
  "technicalManager": "نام مدیر فنی",
  "productionTeam": "تیم تولید",
  "startDate": "2026-01-01",
  "goLiveDate": "2026-06-01",
  "lifecycleStatus": "در حال توسعه",
  "importanceLevel": "HIGH",
  "sensitivityLevel": "MEDIUM",
  "businessGroup": "فناوری"
}
```

> مقادیر پیش‌فرض: `lifecycleStatus = "پیشنهادی"`. مقادیر مجاز چرخه حیات در `LifecycleStatuses` تعریف شده‌اند (مثلاً «پیشنهادی»، «در حال توسعه»، «عملیاتی»، «بازنشسته»).

### کاتالوگ فناوری
| متد | مسیر | توضیح |
|-----|------|-------|
| GET | `/v1/technology/catalog?name=&category=` | جست‌وجو در کاتالوگ |
| GET | `/v1/technology/catalog/{id}` | جزئیات |
| POST | `/v1/technology/catalog` | ایجاد — `{ "name", "category", "recommendedVersion", "supportStatus", "endOfSupportDate" }` |
| PUT | `/v1/technology/catalog/{id}` | ویرایش |
| DELETE | `/v1/technology/catalog/{id}` | حذف منطقی (`204`) |
| GET | `/v1/software/{softwareId}/technologies` | فناوری‌های یک نرم‌افزار |
| POST | `/v1/software/{softwareId}/technologies` | تخصیص — `{ "technologyId", "versionUsed", "usageDescription", "targetUpgradeVersion" }` |

### زیرساخت
| متد | مسیر | توضیح |
|-----|------|-------|
| GET | `/v1/infrastructure/{softwareId}` | نمای کامل محیط‌ها، سرورها، دیتابیس‌ها و APIها |
| POST | `/v1/infrastructure/environments` | ایجاد محیط — `{ "softwareId", "environmentName", "environmentType", "deploymentMethod", "serviceStatus", "description" }` |
| POST | `/v1/infrastructure/servers` | ایجاد سرور — `{ "hostname", "ipAddress", "cpu", "ram", "storage", "operatingSystem", "port", "domain" }` |
| POST | `/v1/infrastructure/environments/{environmentId}/servers` | اتصال سرور — `{ "serverId", "roleInEnvironment" }` |
| POST | `/v1/infrastructure/databases` | ثبت دیتابیس — `{ "softwareId", "dbName", "dbType", "dbVersion", "serverId" }` |
| POST | `/v1/infrastructure/apis` | ثبت API — `{ "softwareId", "apiName", "direction", "protocol", "endpoint", "description" }` |

### مستندات (ذخیره فایل در دیتابیس)
| متد | مسیر | توضیح |
|-----|------|-------|
| GET | `/v1/documents?softwareId={id}` | لیست مستندات نرم‌افزار |
| POST | `/v1/documents/upload` | بارگذاری (`multipart/form-data`) با فیلدهای `file`، `softwareId`، `title`، `documentType` |
| POST | `/v1/documents/{id}/versions` | افزودن نسخه (`multipart/form-data`، فیلد `file`) |
| GET | `/v1/documents/{id}/versions` | تاریخچه نسخه‌ها |
| GET | `/v1/documents/{id}/download?version=1` | دانلود باینری آخرین نسخه یا نسخه مشخص |
| PUT | `/v1/documents/{id}/approve` | تأیید مستند |

پسوندهای مجاز: `pdf, doc, docx, xls, xlsx, png, jpg, jpeg, vsd, vsdx` — حداکثر ۱۰۰ مگابایت.  
در Angular هنگام دانلود، `responseType: 'blob'` و خواندن نام فایل از هدر `Content-Disposition` توصیه می‌شود.

### تاریخچه تغییرات (Audit)
| متد | مسیر | توضیح |
|-----|------|-------|
| GET | `/v1/audit?entityType=&entityId=&changedBy=&page=0&size=20` | جست‌وجوی audit |
| GET | `/v1/software/{softwareId}/audit` | تاریخچه تغییرات یک نرم‌افزار |

### چک‌لیست پویا
| متد | مسیر | توضیح |
|-----|------|-------|
| GET | `/v1/checklist/templates?page=0&size=20` | لیست قالب‌ها |
| POST | `/v1/checklist/templates` | ایجاد قالب و نسخه ۱ با دسته‌ها، سؤالات و گزینه‌ها |
| GET | `/v1/checklist/templates/{id}` | جزئیات قالب فعال (آخرین نسخه) |
| GET | `/v1/checklist/templates/{id}/versions` | همه نسخه‌ها با ساختار کامل |
| POST | `/v1/checklist/templates/{id}/versions` | ایجاد نسخه جدید با کپی کامل ساختار — `{ "description": "..." }` |
| GET | `/v1/checklist/instances?softwareId={id}` | نمونه‌های چک‌لیست نرم‌افزار |
| POST | `/v1/checklist/instances` | ایجاد نمونه — `{ "softwareId", "templateId" }` یا `{ "softwareId", "templateVersionId" }` |
| GET | `/v1/checklist/instances/{id}/responses` | پاسخ‌های ثبت‌شده |
| POST | `/v1/checklist/instances/{id}/responses` | ثبت/به‌روزرسانی پاسخ — `{ "questionId", "answerText", "status", "score" }` |
| POST | `/v1/checklist/responses/{id}/evidence` | بارگذاری شاهد (`multipart/form-data`: `file`، `description`) |
| GET | `/v1/checklist/evidence/{id}/download` | دانلود فایل شاهد |
| GET | `/v1/checklist/instances/{id}/score` | امتیاز کل و امتیاز هر دسته |

ساختار قالب:

```json
{
  "title": "چک‌لیست تحلیل و طراحی",
  "description": "نسخه ۱",
  "categories": [
    {
      "code": "RE",
      "title": "تحلیل نیازمندی‌ها",
      "description": "دسته نیازمندی‌ها",
      "displayOrder": 0,
      "questions": [
        {
          "questionText": "آیا نیازمندی‌ها مستند شده‌اند؟",
          "answerType": "boolean",
          "isRequired": true,
          "weight": 2,
          "acceptanceCriteria": "سند تأییدشده موجود باشد",
          "responsibleRole": "ANALYST",
          "displayOrder": 0
        },
        {
          "questionText": "میزان پوشش نیازمندی‌ها",
          "answerType": "choice",
          "isRequired": true,
          "weight": 1,
          "displayOrder": 1,
          "options": [
            { "optionText": "کامل", "score": 100, "displayOrder": 0 },
            { "optionText": "ناقص", "score": 50, "displayOrder": 1 },
            { "optionText": "بدون پوشش", "score": 0, "displayOrder": 2 }
          ]
        }
      ]
    }
  ]
}
```

نکات امتیازدهی:
- انواع پاسخ پشتیبانی‌شده: `boolean` (بله/خیر)، `choice` (انتخاب گزینه و امتیاز گزینه)، `score`/`number` (عدد)، و انواع متنی/تاریخ/فایل که امتیاز آن‌ها دستی در فیلد `score` ارسال می‌شود.
- فرمول امتیاز: `Σ(Question Score × Weight) / Σ(Question Weight)`.
- پاسخ با وضعیت `"نامرتبط"` (یا `IRRELEVANT`) از صورت و مخرج کسر حذف می‌شود.
- وضعیت‌های مجاز پاسخ: `"تکمیل نشده"`، `"در حال تکمیل"`، `"تکمیل شده"`، `"نیازمند اصلاح"`، `"تأیید شده"`، `"نامرتبط"`.
- وضعیت نمونه زمانی `"تکمیل شده"` می‌شود که همه سؤالات اجباری وضعیت `تکمیل شده`/`تأیید شده`/`نامرتبط` داشته باشند.

### تحلیل و طراحی (۱۱ دسته‌بندی)
| متد | مسیر | توضیح |
|-----|------|-------|
| GET | `/v1/analysis/{softwareId}` | دریافت همه ۱۱ دسته به ترتیب `BA, RE, PR, AR, MD, DB, AP, SE, UI, TS, DE` |
| PUT | `/v1/analysis/{softwareId}/{category}` | به‌روزرسانی محتوا — `{ "content": "..." }` |
| POST | `/v1/analysis/{softwareId}/documents` | لینک مستند موجود همان نرم‌افزار — `{ "category": "BA", "documentId": "..." }` |

---

## ۶. نکات پیاده‌سازی در Angular

1. **Interceptor:** یک `HttpInterceptor` برای افزودن `Authorization` (حالت تولید) و هدرهای `X-Dev-User`/`X-Dev-Roles` (حالت توسعه) و ثبت `traceId` در لاگ خطاها.
2. **مدیریت خطا:** پاسخ‌های خطا همگی در قالب `ApiResponse` هستند؛ `errors` آرایه پیام‌هاست. برای `401` خروج/هدایت به لاگین و برای `403` صفحه عدم دسترسی.
3. **آپلود فایل:** از `FormData` استفاده کنید و هدر `Content-Type` را دستی تنظیم نکنید تا مرورگر boundary را اضافه کند.
4. **دانلود فایل:** درخواست با `{ responseType: 'blob', observe: 'response' }` و استخراج نام فایل از `Content-Disposition`.
5. **صفحه‌بندی:** پارامترها ۰-پایه هستند (`page=0` اولین صفحه). اطلاعات صفحه‌بندی در `pagination` پاسخ است.
6. **قالب چک‌لیست:** ساختار قالب را از `GET /v1/checklist/templates/{id}` بخوانید و فرم را به‌صورت داینامیک بر اساس `categories`، `questions`، `answerType` و `options` بسازید؛ هیچ دسته یا سؤالی را در فرانت‌اند hardcode نکنید.
7. **شاهد چک‌لیست:** پس از `POST /responses/{id}/evidence`، فایل در دیتابیس ذخیره و از طریق `GET /v1/checklist/evidence/{id}/download` قابل دریافت است.
8. **OpenAPI:** برای تولید کلاینت یا بازبینی مدل‌ها می‌توان از `/api/v3/api-docs` استفاده کرد.

---

## ۷. راه‌اندازی محلی سریع

```powershell
Copy-Item .env.example .env
# DB_PASSWORD را در .env تنظیم کنید
docker compose up -d postgres
Set-ExecutionPolicy -Scope Process Bypass -Force
. .\scripts\dev-env.ps1
cd backend
mvn -pl application -am spring-boot:run
```

سپس در Postman مجموعه `docs/postman/SoftwareProfile-Phase1.postman_collection.json` و Environment `docs/postman/SoftwareProfile-local.postman_environment.json` را Import کنید و درخواست‌ها را به ترتیب اجرا کنید. متغیرهای `softwareId`، `documentId`، `templateId`، `instanceId`، `questionId`، `responseId` و ... به‌صورت خودکار از پاسخ‌ها ذخیره می‌شوند.
