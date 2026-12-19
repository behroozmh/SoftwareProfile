# 🔧 کنوانسیون کامیت و استراتژی گیت

> فایل ergänزنده به `00_PROGRESS_DASHBOARD.md`  
> هر تسک در چک‌لیست پیشرفت باید با یک **کامیت مجزا** در گیت ثبت شود.

---

## ۱. استراتژی Branch

| نوع Branch | explain | مثال |
|------------|---------|------|
| `main` | کد پایدار و قابل استقرار (Production) | `main` |
| `develop` | کد در حال یکپارچه‌سازی (Integration) | `develop` |
| `feature/xyz` | ویژگی جدید یا تسک از چک‌لیست | `feature/software-crud` |
| `fix/xyz` | رفع باگ | `fix/login-token-issue` |
| `release/xyz` | آماده‌سازی برای نسخه 생산ی | `release/v1.0` |

**قاعده:** هر تسک از `00_PROGRESS_DASHBOARD.md` در یک branch مجزا از نوع `feature/` انجام می‌شود و پس از تایید Code Review به `develop` merge می‌شود.

---

## ۲. قالب پیام کامیت (Commit Message)

```
<type>(<scope>): <subject>

[optional body]

[optional footer]
```

### نوع (Type)

| type | explain |
|------|---------|
| `feat` | ویژگی جدید (تسک Funccional) |
| `fix` | رفع باگ |
| `docs` | تغییر در اسناد ( Markdown ) |
| `style` | فرمت‌بندی کد، semicolon و... (بدون تغییر منطق) |
| `refactor` | بازسازی کد بدون تغییر رفتار |
| `perf` | بهینه‌سازی عملکرد |
| `test` | اضافه یا اصلاح تست |
| `chore` | کارهای پیوسته (build, CI, dependencies) |
| `ops` | عملیات استقرار و DevOps |
| `sec` | تغییرات امنیتی |

### Scope (حوزه)

معمولا نام ماژول یا بخش مربوطه است:

* `software` — مدیریت شناسانه
* `checklist` — چک‌لیست
* `analysis` — تحلیل و طراحی
* `architecture` — معماری
* `technology` — کاتالوگ فناوری
* `infra` — زیرساخت و محیط
* `document` — مستندات
* `risk` — ریسک و بدهی فنی
* `workflow` — گردش کار
* `dashboard` — داشبورد و گزارش‌ها
* `identity` — کاربران و نقش‌ها و SSO
* `audit` — تاریخچه تغییرات
* `api` — 계약 API / Swagger
* `db` — migration دیتابیس
* `frontend` — Angular
* `backend` — Java Spring Boot
* `all` — تاثیر بر کل سامانه

### مثال‌های commit باMapping به تسک‌های چک‌لیست

| تسک در Dashboard | دستور کامیت |
|------------------|-------------|
| S0-01 شناسایی ذی‌نفعان | `git commit -m "feat(scope): identify stakeholders and software owners"` |
| B1-02 CRUD شناسانه | `git commit -m "feat(software): implement software CRUD"` |
| B1-05 کاتالوگ فناوری | `git commit -m "feat(technology): implement technology catalog"` |
| F2-04 چک‌لیست پویا | `git commit -m "feat(checklist): implement dynamic checklist engine"` |
| A3-04 مدیریت ریسک | `git commit -m "feat(risk): implement risk management module"` |
| R4-04 خروجی Excel | `git commit -m "feat(report): add Excel export"` |
| P5-02 تست یکپارچه | `git commit -m "test(all): run integration tests"` |
| commit فقط اسناد | `git commit -m "docs(readme): update project overview"` |

---

## ۳. Definition of Done (DoD) برای تیک زدن

یک تسک فقط وقتی `[x]` می‌شود وقتی:

1. کد نوشته شده و در branch مربوطه commit شده است.
2. Unit Testها برای آن قسمتها نوشته و پاس داده‌اند.
3. Code Review توسط تحلیل‌گر یا تیم فنی تایید شده است.
4.merge به `develop` انجام شده (اگر لازم باشد).
5. در `00_PROGRESS_DASHBOARD.md` چک‌باکس مربوطه به `[x]` تغییر یافته است.
6. (اختیاری) مستندات مربوطه در فایل‌های planning به‌روزرسانی شده است.

---

## ۴. دستورات گیت پیشنهادی (Workflow روزانه)

```bash
# ۱. به‌روزرسانی develop
git checkout develop
git pull origin develop

# ۲. ایجاد branch برای تسک
git checkout -b feature/software-crud

# ۳. کار روی تسک و commit
git add .
git commit -m "feat(software): implement software CRUD"

# ۴. push و ایجاد Merge Request
git push origin feature/software-crud

# ۵. پس از Code Review و تایید، merge به develop
# ۶. تیک زدن در 00_PROGRESS_DASHBOARD.md
```

---

## ۵. مجوزها وzeich留

* فقط مدیر پروژه اجازه merge به `main` را دارد.
* هر commit باید به یکissue یا تسک در `00_PROGRESS_DASHBOARD.md` ارجاع داشته باشد.
* قبل ازmerge به develop، تست‌ها باید سبز باشند.