# ۶. برنامه پیاده‌سازی فرانت‌اند (Angular)

## ۶.۱ استک فنی

| لایه | فناوری | نسخه پیشنهادی |
|------|--------|--------------|
| فریم‌ورک | Angular | 16 یا 17 |
| زبان | TypeScript | 5.x |
| مدیریت حالتها | Angular Services + RxJS (یا Ngrz برای داشبورد پیچیده) | - |
| UI Library | Angular Material یا PrimeNG | - |
| فرم‌ها | Reactive Forms + FormArray (برای چک‌لیست پویا) | - |
| HTTP | HttpClient + Interceptors (توکن SSO، مدیریت خطا) | - |
| مسیریابی | Angular Router (Lazy Loading ماژول‌ها) | - |
| diagrams/چارت‌ها | ng2-charts / Chart.js (داشبورد) | - |
| آپلود فایل | ngx-file-drop یاwedge | - |
| Build | Angular CLI / Webpack | - |
| تست | Jasmine + Karma (Unit), Cypress (E2E) | - |

## ۶.۲ ساختار پوشه‌ها

```
software-portfolio-frontend/
├── src/
│   ├── app/
│   │   ├── core/                 (Singleton services, interceptors, guards)
│   │   ├── shared/               (Components, pipes, directives مشترک)
│   │   ├── modules/
│   │   │   ├── dashboard/        (MOD-10 داشبورد و گزارش‌ها)
│   │   │   ├── software-catalog/ (کاتالوگ نرم‌افزارها)
│   │   │   ├── software-profile/ (MOD-01 شناسنامه نرم‌افزار)
│   │   │   ├── analysis-design/  (MOD-02 تحلیل و طراحی)
│   │   │   ├── checklist/        (MOD-03 چک‌لیست پویا)
│   │   │   ├── architecture/     (MOD-04 معماری و ارتباطات)
│   │   │   ├── technology/       (MOD-05 تکنولوژی‌ها)
│   │   │   ├── infrastructure/   (MOD-06 زیرساخت و استقرار)
│   │   │   ├── documents/        (MOD-07 مستندات)
│   │   │   ├── risk-debt/        (MOD-08 ریسک و بدهی فنی)
│   │   │   ├── workflow/         (MOD-09 گردش کار و تأییدها)
│   │   │   └── settings/         (تنظیمات و مدیریت کاربران)
│   │   ├── auth/                 (اتصال به SSO، توکن، شناسایی کاربر)
│   │   └── app.component.ts
│   ├── assets/
│   └── environments/
├── angular.json
├── tsconfig.json
└── package.json
```

## ۶.۳ ماژول‌ها و Lazy Loading

هر زیرسیستم (MOD-01 تا MOD-10) یک Angular Module جداگانه است و با Lazy Loading بارگذاری می‌شود تا حجم Initial Bundle کاهش یابد.

```typescript
const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', loadChildren: () => import('./modules/dashboard/dashboard.module').then(m => m.DashboardModule) },
  { path: 'software', loadChildren: () => import('./modules/software-profile/software-profile.module').then(m => m.SoftwareProfileModule) },
  { path: 'checklist', loadChildren: () => import('./modules/checklist/checklist.module').then(m => m.ChecklistModule) },
  // ... سایر ماژول‌ها
  { path: 'admin', loadChildren: () => import('./modules/settings/settings.module').then(m => m.SettingsModule), canActivate: [AdminGuard] }
];
```

## ۶.۴ صفحه جزئیات نرم‌افزار (Tabs)

 طبق سندطرح جامع، صفحه جزئیات هر نرم‌افزار به صورت Tab طراحی می‌شود:

| Tab | ماژول responsibilities |
|-----|----------------------|
| اطلاعات عمومی | software-management (CRUD شناسنامه) |
| تحلیل کسب‌وکار | analysis-design (BA-01 تا BA-10) |
| نیازمندی‌ها | analysis-design (RE-01 تا RE-08) |
| معماری | architecture-management (ار components) |
| ماژول‌ها | software-module (فهرست ماژول و مسئولیت) |
| تکنولوژی‌ها | technology-management (کاتالوگ، نسخه) |
| پایگاه داده | software-database (ERD، جداول، Backup) |
| API و ارتباطات | software-api و software-dependency |
| زیرساخت | infrastructure-management (محیط، سرور) |
| امنیت | risk-management (متغیرهای امنیتی) |
| تست | analysis-design (تست و تضمین کیفیت) |
| مستندات | document-management (بارگذاری، نسخه‌بندی) |
| ریسک و بدهی فنی | risk-management (ریسک، بدهی) |
| تاریخچه تغییرات | audit-management (noaudit log) |

## ۶.۵ چک‌لیست پویا (فرانت‌اند)

- فرم چک‌لیست با `FormArray` ساخته می‌شود تا تعداد سؤالات پویا باشد.
- هر سوال بر اساس `answer_type` componente ورودی متفاوتی نمایش می‌دهد:
  - boolean -> Toggle / Radio بله-خیر
  - choice -> Select / Radio گروه گزینه‌ها
  - text_short / text_long -> Input / Textarea
  - number -> Input type number
  - date -> Datepicker
  - file -> File Upload با اعتبارسنجی نوع و حجم
  - link -> Input URL
  - table -> Dynamic Table (جدول تکرارشونده)
  - score -> نumeric input (۰ تا ۱۰۰)
- نمایش وضعیت پاسخ: رنگ‌بندی بر اساس وضعیت (تکمیل شده، نیازمند اصلاح، تأیید شده، نامرتبط)
- بارگذاری فایل شواهد (Evidence) و نمایش لینک دانلود

## ۶.۶ داشبورد و گزارش‌ها

- کارت‌های tally (تعداد نرم‌افزارها، tally rotary، tally ریسک بالا و...)
- نمودارهایريطی و دایره‌ای برای توزیع تکنولوژی‌ها و معماری‌ها
- جدول قابل فیلتر و sort برای گزارش‌های تحلیلی
- دکمه Export به Excel (ور해 ngx-exporter یا استفاده از API بک‌اند) و PDF

## ۶.۷ Guards و Security

- `AuthGuard`: بررسی توکن معتبر SSO
- `RoleGuard`: بررسی دسترسی نقش به ماژول (مثلاً فقط architected می‌تواند ADR را تایید کند)
- `SoftwareAccessGuard`: بررسی دسترسی بهidentified نرم‌افزار بر اساس `software_access`
- Interceptor برای افزودن `Authorization: Bearer <token>` به همه درخواست‌ها

## ۶.۸ استراتژی تست فرانت-André

- Unit Tests: Jasmine + Karma برای Components و Services (Target Coverage > 70%)
- E2E Tests: Cypress برای سناریوهای کلیدی (ثبت شناسنامه، تکمیل چک‌لیست، تایید گردش کار)
- تست UI/UX: بررسی responsive و دسترسی (WCAG AA به صورت جزئی)

## ۶.۹ متغیرهای محیطی (environment.ts)

```typescript
export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080/api',
  sso: {
    type: 'oauth2-opaque-token',
    authority: 'https://sso.organization.ir',
    clientId: 'software-portfolio-client',
    redirectUri: 'http://localhost:4200/auth/callback',
    scope: 'openid profile email',
    introspectionEndpoint: 'https://sso.organization.ir/oauth/introspect'
  },
  fileMaxSizeMB: 100,
  allowedFileTypes: ['pdf','doc','docx','xls','xlsx','png','jpg','vsd','vsdx'],
  fileStorage: 'database' // فایل‌ها در دیتابیس PostgreSQL ذخیره می‌شوند
};