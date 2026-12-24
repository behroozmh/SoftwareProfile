# ۱۰. استقرار و DevOps

## ۱۰.۱ محیط‌ها (Environments)

| محیط | توضیح | دیتابیس | دسترسی |
|------|---------|---------|---------|
| Development (Dev) | توسعه و یکپارچه‌سازی مداوم | PostgreSQL در Docker | تیم توسعه |
| Test | تست یکپارچه و QA | PostgreSQL در Docker | QA و تحلیل‌گر |
| UAT | تست پذیرش کاربران | PostgreSQL در Docker | نمایندگان واحدها |
| Production | استفاده سازمانی | PostgreSQL در Docker | کاربران نهایی |

## ۱۰.۲ کانتینرسازی (Docker)

هر سرویس بک‌اند و دیتابیس PostgreSQL در Container Docker اجرا می‌شود.

```dockerfile
# Dockerfile نمونه برای ماژول بک‌اند
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
```

```yaml
# docker-compose.yml نمونه
version: '3.8'
services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: software_portfolio
      POSTGRES_USER: portfolio_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - pgdata:/var/lib/postgresql/data
    ports:
      - "5432:5432"
  backend:
    build: ./backend
    depends_on:
      - postgres
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/software_portfolio
      SSO_CLIENT_SECRET: ${SSO_CLIENT_SECRET}
    ports:
      - "8080:8080"
  frontend:
    build: ./frontend
    ports:
      - "80:80"
volumes:
  pgdata:
```

فرانت‌اند نیز Build می‌شود و فایل‌های استاتیک (HTML/JS/CSS) توسط Nginx سرویس‌دهی می‌شوند.

## ۱۰.۳ CI/CD

حذف شده است (در فازهای آینده اضافه می‌شود). استقرار دستی با Docker Compose یا فایل‌های jar انجام می‌شود.

### متغیرهای حساس
- `DB_PASSWORD`: رمز عبور دیتابیس PostgreSQL
- `SSO_CLIENT_SECRET`: رمز کلاینت SSO
- **هیچ مسیر NAS وجود ندارد** (فایل‌ها در دیتابیس ذخیره می‌شوند)

## ۱۰.۴ PostgreSQL Production Setup (در Docker)

- نسخه PostgreSQL 15+ در Container Docker
- تنظیمات `postgresql.conf` برای تولید:
  - `shared_buffers = 25% RAM`
  - `work_mem = 64MB`
  - `effective_cache_size = 75% RAM`
- بکاپ روزانه با `pg_dump` از روی Container و ذخیره در محل تعیین‌شده سازمان
- بازیابی نقطه‌ای زمان (PITR) در صورت نیاز

## ۱۰.۵ Reverse Proxy و SSL

- Nginx یا Apache به عنوان Reverse Proxy در مقابل بک‌اند
- SSL/TLS با گواهینامه سازمانی (Internal CA)
- فقط دسترسی HTTPS مجاز است
- Port 8080 فقط در شبکه داخلی باز است

## ۱۰.۶ استراتژی بکاپ و بازیابی

| جزئیات | توضیح |
|--------|---------|
| بکاپ دیتابیس | روزانه ساعت ۰۲:۰۰ از طریق `pg_dump` روی Docker Volume |
| بکاپ فایل‌ها | فایل‌ها داخل دیتابیس هستند ← بکاپ دیتابیس شامل فایل‌ها است |
| بازیابی (Restore) | تست بازیابی یک بار در ماه در محیط Test |
| RTO | هدف زمان بازیابی ۴ ساعت |
| RPO | هدف نقطه بازیابی ۲۴ ساعت |

## ۱۰.۷ مانیتورینگ و لاگ

- لاگ‌های اپلیکیشن: SLF4J + Logback ← لاگ متمرکز ELK/Loki
- لاگ‌های دسترسی: Nginx access logs
- مانیتورینگ دیتابیس: pgAdmin یا کوئری‌های SQL و Docker stats
- هشدارها: ایمیل یا سامانه مانیتورینگ سازمانی در صورت خطای 5xx یا داون بودن سرویس

## ۱۰.۸ چک‌لیست استقرار تولید

> **وضعیت فاز پنجم (۱۴۰۵/۱۰/۰۳):** فایل‌های استقرار تولید (`docker-compose.prod.yml`، `frontend/Dockerfile`، `frontend/nginx/default.conf` با هدرهای امنیتی، `backend/Dockerfile`، `.env.production.example`) و `docker compose config` آماده و تأیید شده‌اند؛ همچنین اسکریپت‌های بکاپ/بازیابی روی PostgreSQL محلی با موفقیت آزمایش شدند. موارد زیر مربوط به اجرای واقعی در محیط تولید است و تا زمان دریافت دسترسی‌ها/اعتبارنامه‌های سازمانی و انجام استقرار، تیک‌خورده نمی‌شوند.

- [ ] دیتابیس PostgreSQL در Docker Production migration شده است (Flyway/Liquibase)
- [ ] متغیرهای محیطی Production تنظیم شده‌اند
- [ ] توکن SSO Opaque Production فعال است (introspection endpoint)
- [ ] جدول `document_version` برای ذخیره فایل‌ها در دیتابیس ایجاد شده است
- [ ] بکاپ اولیه دیتابیس گرفته شده است
- [ ] SSL گواهینامه نصب شده است
- [ ] لاگ متمرکز فعال شده است
- [ ] کاربران اولیه (مدیر سامانه، مدیر سبد نرم‌افزارها) ایجاد شده‌اند
- [ ] پیکربندی بکاپ خودکار، تست بازیابی و هشدارهای پایش انجام شده است (`P5-10`)
- [ ] یافته‌های تست نفوذ و بازبینی امنیتی پیش از انتشار بررسی و رفع شده‌اند (`P5-11`)
