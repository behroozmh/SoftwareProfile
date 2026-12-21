# 🔧 کنوانسیون کامیت و استراتژی گیت

> فایل مکمل `00_PROGRESS_DASHBOARD.md`  
> هر تسک در چک‌لیست پیشرفت باید با یک **کامیت مجزا** در گیت ثبت شود.

---

## ۱. استراتژی شاخه (Branch)

| نوع شاخه | توضیح | مثال |
|------------|---------|------|
| `main` | کد پایدار و قابل استقرار (Production) | `main` |
| `develop` | کد در حال یکپارچه‌سازی (Integration) | `develop` |
| `feature/xyz` | ویژگی جدید یا تسک از چک‌لیست | `feature/software-crud` |
| `fix/xyz` | رفع باگ | `fix/login-token-issue` |
| `release/xyz` | آماده‌سازی برای نسخه تولیدی | `release/v1.0` |

**قاعده:** هر تسک از `00_PROGRESS_DASHBOARD.md` در یک شاخه مجزا از نوع `feature/` انجام می‌شود و پس از تأیید Code Review به `develop` ادغام می‌شود.

---

## ۲. قالب پیام کامیت (Commit Message)

```
<type>(<scope>): <subject>

[optional body]

[optional footer]
```

### نوع (Type)

| type | توضیح |
|------|---------|
| `feat` | ویژگی جدید (تسک عملکردی) |
| `fix` | رفع باگ |
| `docs` | تغییر در اسناد (Markdown) |
| `style` | فرمت‌بندی کد، semicolon و... (بدون تغییر منطق) |
| `refactor` | بازسازی کد بدون تغییر رفتار |
| `perf` | بهینه‌سازی عملکرد |
| `test` | اضافه یا اصلاح تست |
| `chore` | کارهای جانبی (build, CI, dependencies) |
| `ops` | عملیات استقرار و DevOps |
| `sec` | تغییرات امنیتی |

### Scope (حوزه)

معمولاً نام ماژول یا بخش مربوطه است:

* `software` — مدیریت شناسنامه
* `checklist` — چک‌لیست
* `analysis` — تحلیل و طراحی
* `architecture` — معماری
* `technology` — کاتالوگ فناوری
* `infra` — زیرساخت و محیط
* `document` — مستندات
* `risk` — ریسک و بدهی فنی
* `workflow` — گردش کار
* `dashboard` — داشبورد و گزارش‌ها
* `report` — گزارش‌ها و خروجی‌ها
* `identity` — کاربران و نقش‌ها و SSO
* `audit` — تاریخچه تغییرات
* `api` — قرارداد API / Swagger
* `db` — migration دیتابیس
* `frontend` — Angular
* `backend` — Java Spring Boot
* `security` — امنیت
* `all` — تأثیر بر کل سامانه
* `scope` — تحلیل دامنه و مستندات فاز صفر
* `pm` — مدیریت پروژه
* `qa` — ممیزی و تضمین کیفیت

### مثال‌های کامیت با نگاشت به تسک‌های چک‌لیست

| تسک در Dashboard | دستور کامیت |
|------------------|-------------|
| S0-01 شناسایی ذی‌نفعان | `git commit -m "feat(scope): identify stakeholders and software owners"` |
| B1-00 اسکلت بک‌اند | `git commit -m "chore(backend): scaffold multi-module project and dev docker compose"` |
| B1-02 CRUD شناسنامه | `git commit -m "feat(software): implement software CRUD"` |
| B1-05 کاتالوگ فناوری | `git commit -m "feat(technology): implement technology catalog"` |
| B1-15 قالب چک‌لیست پویا | `git commit -m "feat(checklist): implement checklist template and versioning"` |
| F2-04 چک‌لیست پویا | `git commit -m "feat(checklist): implement dynamic checklist engine"` |
| A3-04 مدیریت ریسک | `git commit -m "feat(risk): implement risk management module"` |
| A3-11 بازبینی دوره‌ای (بک‌اند) | `git commit -m "feat(workflow): implement periodic review scheduling and reminders"` |
| R4-04B خروجی Excel (بک‌اند) | `git commit -m "feat(report): implement Excel export service"` |
| P5-02 تست یکپارچه | `git commit -m "test(all): run integration tests"` |
| P5-10 بکاپ و پایش | `git commit -m "ops(monitoring): setup backup, centralized logging, and monitoring"` |
| commit فقط اسناد | `git commit -m "docs(readme): update project overview"` |

---

## ۳. Definition of Done (DoD) برای تیک زدن

یک تسک فقط وقتی `[x]` می‌شود که:

1. کد نوشته شده و در شاخه مربوطه commit شده است.
2. Unit Testها برای آن بخش‌ها نوشته و پاس داده‌اند.
3. Code Review توسط تحلیل‌گر یا تیم فنی تأیید شده است.
4. ادغام (merge) به `develop` انجام شده (اگر لازم باشد).
5. در `00_PROGRESS_DASHBOARD.md` چک‌باکس مربوطه به `[x]` تغییر یافته است.
6. (اختیاری) مستندات مربوطه در فایل‌های planning به‌روزرسانی شده است.

---

## ۴. دستورات گیت پیشنهادی (Workflow روزانه)

```bash
# ۱. به‌روزرسانی develop
git checkout develop
git pull origin develop

# ۲. ایجاد شاخه برای تسک
git checkout -b feature/software-crud

# ۳. کار روی تسک و commit
git add .
git commit -m "feat(software): implement software CRUD"

# ۴. push و ایجاد Merge Request
git push origin feature/software-crud

# ۵. پس از Code Review و تأیید، ادغام به develop
# ۶. تیک زدن در 00_PROGRESS_DASHBOARD.md
```

---

## ۵. مجوزها و محدودیت‌ها

* فقط مدیر پروژه اجازه ادغام به `main` را دارد.
* هر commit باید به یک تسک یا مسئله در `00_PROGRESS_DASHBOARD.md` ارجاع داشته باشد.
* قبل از ادغام به `develop`، تست‌ها باید سبز باشند.
