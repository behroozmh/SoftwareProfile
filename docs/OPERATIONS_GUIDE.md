# راهنمای عملیاتی و استقرار SoftwareProfile

> **نسخه سند:** ۱٫۰ — فاز پنجم (P5-05, P5-10, P5-12)  
> **مخاطبان:** تیم زیرساخت، DevOps، DBA و مدیر سامانه

---

## ۱. معماری استقرار

سامانه از سه سرویس اصلی تشکیل شده است:

| سرویس | تصویر/فناوری | نقش |
|--------|---------------|------|
| `postgres` | PostgreSQL 15 | پایگاه داده و ذخیره فایل‌های شواهد/مستندات در `document_version` (`BYTEA`) |
| `backend` | Spring Boot 3.4 / Java 17 | APIهای `/api/v1/**`، Actuator، مهاجرت‌های Flyway |
| `frontend` | Angular 22 + Nginx | سرویس فایل‌های استاتیک SPA و پروکسی `/api` به بک‌اند |

پورت‌های پیش‌فرض تولید: `80` (فرانت‌اند)، `8080` (بک‌اند فقط روی loopback میزبان). PostgreSQL به بیرون منتشر نمی‌شود.

```
Client (HTTPS) -> Organizational Reverse Proxy/TLS -> frontend (Nginx:80) -> backend:8080 -> postgres:5432
```

---

## ۲. پیش‌نیازهای استقرار

- سرور لینوکس با Docker Engine 24+ و Docker Compose v2
- دسترسی به SSO سازمان (OAuth2 Opaque Token + Introspection Endpoint)
- گواهی TLS معتبر از CA سازمانی و Reverse Proxy سازمانی (Nginx/Apache)
- محل ذخیره‌سازی بکاپ با سیاست نگهداری مورد تأیید سازمان (اختیاری: NAS/S3)
- پورت‌های 80/443 روی Reverse Proxy و دسترسی داخلی به `localhost:8080`/`5432` در شبکه Docker
- کاربر/گروه سرویس با دسترسی به Docker (یا sudo محدود برای اجرای Compose)

---

## ۳. فایل‌های استقرار در مخزن

| فایل | توضیح |
|------|--------|
| `docker-compose.prod.yml` | استک تولید (PostgreSQL + Backend + Frontend + پروفایل مانیتورینگ) |
| `.env.production.example` | قالب متغیرهای محیطی تولید |
| `frontend/Dockerfile` | Build چندمرحله‌ای Angular + Nginx |
| `frontend/nginx/default.conf` | SPA fallback، پروکسی `/api`، هدرهای امنیتی، محدودسازی `/api/actuator` |
| `backend/Dockerfile` | Build چندمرحله‌ای Maven و اجرای jar |
| `backend/application/src/main/resources/logback-spring.xml` | لاگ ساختارمند کنسول و فایل چرخشی |
| `deploy/monitoring/**` | Prometheus، Grafana، Loki و Promtail |
| `scripts/backup/*` | بکاپ و بازیابی PostgreSQL (PowerShell و Bash) |

---

## ۴. مراحل استقرار تولید

### ۴.۱ آماده‌سازی متغیرها

```bash
cp .env.production.example .env.production
# مقادیر DB_PASSWORD، SSO_CLIENT_SECRET، SSO_INTROSPECTION_URI، SSO_CLIENT_ID و
# GRAFANA_ADMIN_PASSWORD را با مقادیر واقعی سازمان جایگزین کنید.
chmod 600 .env.production
```

متغیرهای مهم:

| متغیر | الزامی | توضیح |
|--------|:------:|--------|
| `DB_PASSWORD` | بله | رمز کاربر PostgreSQL |
| `SSO_INTROSPECTION_URI` | بله | آدرس introspection سامانه SSO سازمان |
| `SSO_CLIENT_ID` / `SSO_CLIENT_SECRET` | بله | اعتبارنامه کلاینت OAuth2 |
| `SECURITY_DEV_MODE` | خیر (پیش‌فرض `false`) | در تولید باید `false` باشد |
| `POSTGRES_DB` / `POSTGRES_USER` | خیر | نام دیتابیس/کاربر (پیش‌فرض `software_portfolio` / `portfolio_user`) |
| `FRONTEND_PORT` | خیر | پورت انتشار فرانت‌اند (پیش‌فرض 80) |
| `BACKEND_PORT` | خیر | پورت بک‌اند روی loopback میزبان (پیش‌فرض 8080) |
| `GRAFANA_ADMIN_PASSWORD` | فقط با پروفایل مانیتورینگ | رمز مدیر Grafana |

### ۴.۲ ساخت و اجرا

```bash
mkdir -p logs/backend logs/nginx
docker compose --env-file .env.production -f docker-compose.prod.yml up -d --build
docker compose --env-file .env.production -f docker-compose.prod.yml ps
```

در اولین اجرا، Flyway مهاجرت‌های `V1__init_schema.sql`، `V2__seed_roles.sql`، `V3__phase3_governance_tables.sql` و `V4__dashboard_query_indexes.sql` را به‌صورت خودکار اعمال می‌کند. برای تأیید:

```bash
docker compose --env-file .env.production -f docker-compose.prod.yml logs -f backend
docker compose --env-file .env.production -f docker-compose.prod.yml exec postgres \
  psql -U portfolio_user -d software_portfolio -c "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;"
```

### ۴.۳ بررسی سلامت

```bash
curl -fsS http://127.0.0.1:8080/api/actuator/health
# {"status":"UP",...}

curl -fsS http://127.0.0.1:${FRONTEND_PORT:-80}/healthz
# ok

curl -I http://127.0.0.1:${FRONTEND_PORT:-80}/
```

- `/api/actuator/health`، `/api/actuator/info` و `/api/actuator/prometheus` در بک‌اند فعال‌اند.
- Nginx مسیر `/api/actuator/` را از بیرون مسدود می‌کند؛ Prometheus فقط از شبکه داخلی Docker اسکرپ می‌کند.
- در تولید، `SECURITY_DEV_MODE=false` است و احراز هویت از طریق SSO انجام می‌شود.

### ۴.۴ TLS و Reverse Proxy

Nginx فرانت‌اند روی HTTP (پورت داخلی 80) گوش می‌دهد. گواهی سازمانی را روی Reverse Proxy سازمانی (یا Nginx میزبان) نصب کنید و مطمئن شوید:

- فقط HTTPS در دسترس کاربران است و HTTP به HTTPS هدایت می‌شود.
- هدرهای `X-Forwarded-For`، `X-Forwarded-Proto` و `Host` ارسال می‌شوند (بک‌اند `server.forward-headers-strategy=framework` دارد).
- هدر `Strict-Transport-Security` (HSTS) توسط لایه TLS اضافه می‌شود.
- محدودیت نرخ درخواست/حجم درخواست (حداکثر ۱۰۰ مگابایت برای آپلود) در لایه پروکسی تنظیم شود.
- آدرس `redirectUri` فرانت‌اند در تنظیمات SSO با دامنه نهایی (`https://<domain>/auth/callback`) هم‌خوان باشد.

---

## ۵. بکاپ و بازیابی

### ۵.۱ سیاست

| پارامتر | مقدار پیش‌فرض |
|----------|----------------|
| نوع بکاپ | `pg_dump -Fc` (شامل فایل‌های ذخیره‌شده در `document_version`) |
| زمان‌بندی | روزانه ساعت ۰۲:۰۰ به وقت تهران |
| نگهداری | ۳۰ روز (قابل تنظیم با `RETENTION_DAYS`) |
| بازیابی آزمایشی | ماهانه در محیط Test/UAT |
| RTO | ۴ ساعت |
| RPO | ۲۴ ساعت |

### ۵.۲ اجرای بکاپ

Linux:

```bash
CONTAINER_NAME=softwareprofile-postgres-prod \
DB_NAME=software_portfolio DB_USER=portfolio_user \
BACKUP_DIR=/var/backups/softwareprofile RETENTION_DAYS=30 \
./scripts/backup/backup-db.sh
```

Windows PowerShell:

```powershell
.\scripts\backup\backup-db.ps1 -ContainerName softwareprofile-postgres-prod `
  -DbName software_portfolio -DbUser portfolio_user `
  -BackupDir C:\Backups\softwareprofile -RetentionDays 30
```

زمان‌بندی Cron را از `scripts/backup/backup-cron.example` نصب کنید و کپی خارج از سایت (offsite) را به محل تأییدشده سازمان (S3/NAS/rsync) اضافه نمایید.

### ۵.۳ بازیابی (Restore)

1. سرویس بک‌اند را متوقف کنید تا نوشتن روی دیتابیس قطع شود:
   ```bash
   docker compose --env-file .env.production -f docker-compose.prod.yml stop backend frontend
   ```
2. فایل بکاپ را بازیابی کنید:
   ```bash
   CONTAINER_NAME=softwareprofile-postgres-prod \
   DB_NAME=software_portfolio DB_USER=portfolio_user \
   ./scripts/backup/restore-db.sh /var/backups/softwareprofile/software_portfolio-YYYYMMDD-HHMMSS.dump
   ```
   در PowerShell:
   ```powershell
   .\scripts\backup\restore-db.ps1 -BackupFile C:\Backups\softwareprofile\software_portfolio-YYYYMMDD-HHMMSS.dump
   ```
3. سرویس‌ها را دوباره راه‌اندازی و سلامت را بررسی کنید:
   ```bash
   docker compose --env-file .env.production -f docker-compose.prod.yml start backend frontend
   curl -fsS http://127.0.0.1:8080/api/actuator/health
   ```
4. نتیجه بازیابی آزمایشی ماهانه را در فرم گزارش تست بازیابی ثبت کنید.

> اسکریپت بازیابی از `--clean --if-exists --no-owner --no-privileges` استفاده می‌کند. برای اطمینان، ابتدا بازیابی را روی یک دیتابیس/کانتینر آزمایشی تمرین کنید.

### ۵.۴ تست بازیابی پیشنهادی

```bash
docker run -d --name softwareprofile-restore-test -e POSTGRES_PASSWORD=test -e POSTGRES_DB=restore_test postgres:15
docker cp backups/software_portfolio-YYYYMMDD-HHMMSS.dump softwareprofile-restore-test:/tmp/db.dump
docker exec softwareprofile-restore-test pg_restore -U postgres -d restore_test --no-owner /tmp/db.dump
docker exec softwareprofile-restore-test psql -U postgres -d restore_test -c "SELECT count(*) FROM software;"
docker rm -f softwareprofile-restore-test
```

---

## ۶. لاگ مرکزی و پایش

### ۶.۱ لاگ‌ها

- **بک‌اند:** خروجی JSON/متن ساختارمند روی stdout (برای `docker logs`) و فایل چرخشی در `/app/logs/softwareprofile.log` (روی میزبان `./logs/backend`). چرخش روزانه/۵۰ مگابایتی، نگهداری ۳۰ روز و سقف ۲ گیگابایت.
- **Nginx:** لاگ دسترسی و خطا در `./logs/nginx/access.log` و `error.log`.
- **پاکسازی/آرشیو:** لاگ‌ها در محل میزبان با ابزار سازمانی (Promtail/Filebeat/rsyslog) جمع‌آوری شوند.

### ۶.۲ راه‌اندازی Prometheus + Grafana + Loki + Promtail

```bash
docker compose --env-file .env.production -f docker-compose.prod.yml --profile monitoring up -d
```

- Prometheus: `http://127.0.0.1:9090` (اسکرپ `backend:8080/api/actuator/prometheus`)
- Grafana: `http://127.0.0.1:3000` (داشبورد آماده «SoftwareProfile Overview» در پوشه SoftwareProfile)
- Loki: `http://127.0.0.1:3100`
- Promtail: لاگ‌های `./logs/backend/*.log` و `./logs/nginx/*.log` را به Loki می‌فرستد.

دسترسی به Grafana/Prometheus از بیرون باید از طریق SSH Tunnel یا Reverse Proxy با احراز هویت باشد؛ پورت‌ها در Compose به `127.0.0.1` محدود شده‌اند.

### ۶.۳ هشدارها (Alerting)

پیکربندی هشدارها بر اساس سامانه مانیتورینگ سازمان (ایمیل/پیام‌رسان/سامانه NOC) انجام شود. حداقل هشدارهای پیشنهادی:

| هشدار | شرط پیشنهادی | شدت |
|--------|----------------|------|
| سرویس پایین است | `up{job="softwareprofile-backend"} == 0` به مدت ۲ دقیقه | بحرانی |
| نرخ خطای 5xx | `sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) > 0.05` به مدت ۵ دقیقه | بالا |
| فشار حافظه JVM | `jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} > 0.9` به مدت ۱۰ دقیقه | بالا |
| فضای دیسک دیتابیس/بکاپ | فضای آزاد < ۲۰٪ | بالا |
| نبود بکاپ روزانه | فایل بکاپ امروز موجود نباشد (ساعت ۰۳:۰۰) | بحرانی |
| خطای احراز هویت SSO | افزایش ناگهانی 401/403 | متوسط |

قالب هشدار Prometheus/Ruler را می‌توان در `deploy/monitoring/` اضافه کرد؛ آدرس کانال هشدار سازمانی باید توسط مالک سامانه تأیید شود.

---

## ۷. به‌روزرسانی نسخه (Upgrade) و بازگشت (Rollback)

1. قبل از هر تغییر، بکاپ دستی بگیرید:
   ```bash
   ./scripts/backup/backup-db.sh
   ```
2. کد نسخه جدید را دریافت کنید (`git fetch && git checkout <tag>`).
3. ایمیج‌ها را بازسازی و سرویس‌ها را به‌روزرسانی کنید:
   ```bash
   docker compose --env-file .env.production -f docker-compose.prod.yml build
   docker compose --env-file .env.production -f docker-compose.prod.yml up -d
   ```
4. مهاجرت‌های Flyway را در لاگ بک‌اند و جدول `flyway_schema_history` بررسی کنید.
5. سلامت و سناریوهای دود (ورود، داشبورد، ثبت شناسنامه) را تست کنید.
6. در صورت بروز مشکل بحرانی: نسخه قبلی را مستقر کنید و در صورت نیاز دیتابیس را از بکاپ پیش از ارتقا بازیابی نمایید.

---

## ۸. پایش عملیاتی و نگهداشت دوره‌ای

- **روزانه:** بررسی سلامت کانتینرها، لاگ خطاها، موفقیت بکاپ.
- **هفتگی:** بررسی فضای دیسک، روند رشد دیتابیس، هشدارهای monitoring.
- **ماهانه:** تست بازیابی بکاپ در محیط Test، بررسی به‌روزرسانی‌های امنیتی ایمیج‌ها (`postgres:15`, `nginx`, JDK/JRE).
- **فصلی:** بازبینی دسترسی‌های RBAC و نقش‌های SSO، چرخش اعتبارنامه‌ها (`SSO_CLIENT_SECRET`، `DB_PASSWORD`).

### ۸.۱ عیب‌یابی سریع

| نشانه | بررسی/اقدام |
|--------|--------------|
| بک‌اند بالا نمی‌آید | `docker compose logs backend`؛ اتصال DB، `DB_PASSWORD`، مهاجرت‌ها |
| Nginx خطای 502 می‌دهد | سلامت بک‌اند (`healthcheck`) و شبکه Docker |
| خطای 401 در تولید | `SECURITY_DEV_MODE=false`، تنظیمات SSO و introspection |
| خطای 403 در `/api/actuator` | طبیعی است؛ فقط شبکه داخلی Docker دسترسی دارد |
| آپلود > 100MB خطا می‌دهد | محدودیت عمدی سامانه؛ حجم مجاز ۱۰۰MB است |
| بکاپ خالی است | خروجی `docker exec <pg> pg_dump ...` و فضای دیسک |

---

## ۹. چک‌لیست پیش از انتشار (Go-Live)

- [ ] متغیرهای `.env.production` تنظیم و رمزها محافظت شده‌اند.
- [ ] `SECURITY_DEV_MODE=false` و SSO در دسترس است.
- [ ] TLS/HTTPS و Reverse Proxy سازمانی پیکربندی شده است.
- [ ] `docker compose --env-file .env.production -f docker-compose.prod.yml up -d --build` بدون خطا اجرا شده است.
- [ ] Flyway تا نسخه `V4` اعمال شده و `flyway_schema_history` موفق است.
- [ ] `/api/actuator/health` وضعیت `UP` و `/healthz` پاسخ `ok` می‌دهد.
- [ ] بکاپ اولیه گرفته و بازیابی آزمایشی موفق انجام شده است.
- [ ] پروفایل monitoring فعال و هشدارها به کانال سازمانی متصل شده‌اند.
- [ ] کاربران/نقش‌های اولیه از SSO قابل ورود هستند.
- [ ] جلسه UAT و امضای پذیرش انجام شده است.
- [ ] یافته‌های تست نفوذ/بازبینی امنیتی بررسی و موارد بحرانی/بالا رفع شده‌اند.
- [ ] گزارش نهایی تحویل و صورت‌جلسات امضا شده‌اند.

---

## ۱۰. اسناد مرتبط

- `docs/USER_GUIDE.md` — راهنمای کاربری
- `docs/TRAINING_GUIDE.md` — برنامه آموزش
- `docs/UAT_PLAN.md` و `docs/UAT_CHECKLIST_PHASE4.md` — برنامه و چک‌لیست پذیرش
- `docs/SECURITY_REVIEW_CHECKLIST.md` — بازبینی امنیتی و تست نفوذ
- `planning/10_deployment_devops.md` — برنامه استقرار و DevOps
