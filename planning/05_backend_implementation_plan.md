# ۵. برنامه پیاده‌سازی بک‌اند (Java)

## ۵.۱ استک فنی

| لایه | فناوری | نسخه پیشنهادی |
|------|--------|--------------|
| زبان | Java | 17 LTS |
| فریم‌ورک | Spring Boot | 3.2+ |
| امنیت | Spring Security + OAuth2 Resource Server (Opaque Token) | 6.x |
| دسترسی به داده | Spring Data JPA + Hibernate | 6.x |
| پایگاه داده | PostgreSQL (در Docker) | 15+ |
| اعتبارسنجی | Jakarta Validation | 3.x |
| لاگ | SLF4J + Logback / Logstash | - |
| تست | JUnit 5, Mockito, Testcontainers | - |
| اسناد API | SpringDoc OpenAPI (Swagger UI) | 2.x |
| ساخت | Maven | 3.9+ |

## ۵.۲ ساختار ماژول‌های Backend (Multi-module Maven)

```
software-portfolio-backend/
├── parent-pom/
├── identity-access/        (کاربران، نقش‌ها، SSO Opaque Token)
├── software-management/    (شناسنامه، مالک، تیم، نسخه)
├── checklist-management/   (قالب، سؤال، پاسخ، شاهد، امتیاز)
├── analysis-design/        (تحلیل و طراحی نرم‌افزار)
├── architecture-management/(معماری، ماژول، ADR)
├── technology-management/  (کاتالوگ فناوری، نسخه، پشتیبانی)
├── infrastructure-management/(محیط، سرور، استقرار)
├── document-management/    (مستندات، نسخه‌بندی، فایل در دیتابیس)
├── risk-management/        (ریسک، بدهی فنی، چرخه عمر فناوری)
├── workflow-management/    (گردش کار، وظایف، تأییدیه‌ها)
├── reporting/              (داشبورد، گزارش، خروجی Excel/PDF)
├── audit-management/       (تاریخچه تغییرات، لاگ)
└── common/                 (DTOهای مشترک، Exception، Utility)
```

هر ماژول یک Maven module مستقل است و به `common` وابسته است. دسترسی مستقیم به Repository سایر ماژول‌ها از طریق `@Service` اینترفیس انجام می‌شود.

## ۵.۳ لایه‌های کد در هر ماژول

```
src/main/java/com/org/software/module/
├── controller/          (REST Endpoints, DTO validation)
├── service/             (منطق تجاری و قوانین کسب‌وکار)
├── repository/          (Spring Data JPA Repositories)
├── entity/              (JPA Entities, Auditing)
├── dto/                 (Request/Response DTOs)
├── mapper/              (Entity <-> DTO mapping, MapStruct)
├── exception/           (Custom Exceptions, Global Handler)
├── config/              (پیکربندی اختصاصی ماژول)
└── security/            (بررسی‌های مجوز در صورت نیاز)
```

## ۵.۴ پیاده‌سازی امنیت (Security Implementation)

- **احراز هویت:** اتصال به SSO سازمان از طریق Spring Security OAuth2 Resource Server با **توکن Opaque**
- **اعتبارسنجی توکن:** فراخوانی `introspection endpoint` سرور Authorization برای بررسی اعتبار توکن (نتیجه JWT نیست)
- **مجوز:** کنترل دسترسی مبتنی بر نقش (RBAC) با `@PreAuthorize("hasRole('ROLE_ARCHITECT')")`
- **دسترسی سطح نرم‌افزار:** بررسی `software_access` در Service قبل از عملیات CRUD
- **رمزنگاری:** استفاده از `@ColumnTransformer` یا JPA Attribute Converter برای فیلدهای حساس (اختیاری)
- **لاگ حساس:** ثبت عملیات تأیید، حذف و تغییر وضعیت در `software_audit`
- **ذخیره فایل:** فایل‌ها در جدول `document_version` با نوع داده `BYTEA` ذخیره می‌شوند (بدون استفاده از NAS)

## ۵.۵ اصول طراحی API

- پروتکل: REST over HTTPS
- فرمت ورودی/خروجی: JSON
- مدیریت خطا: پاسخ استاندارد با کد HTTP و پیام خطای فارسی
- صفحه‌بندی (Pagination): Pageable و Sort از Spring Data
- نسخه‌بندی API: `/api/v1/...`
- مستندسازی: OpenAPI 3 (Swagger UI در `/swagger-ui.html`)

## ۵.۶ امکانات کلیدی بک‌اند

| قابلیت | توضیح | ماژول مسئول |
|--------|---------|-------------|
| ثبت نرم‌افزار | CRUD شناسنامه، کد یکتا خودکار | software-management |
| چک‌لیست پویا | بارگذاری قالب از دیتابیس، محاسبه وزن | checklist-management |
| پاسخ و شاهد | ذخیره پاسخ، فایل/مستند در دیتابیس | checklist-management |
| تحلیل و طراحی | ذخیره ۱۱ دسته‌بندی و لینک مستند | analysis-design |
| وابستگی نرم‌افزارها | جدول software_dependency | software-management |
| ریسک و بدهی | محاسبه Risk Score = Likelihood × Impact | risk-management |
| گردش کار | تغییر وضعیت، ایجاد Task برای نقش | workflow-management |
| گزارش‌گیری | کوئری‌های تجمعی برای داشبورد | reporting |
| تاریخچه تغییرات | JPA EntityListeners ← software_audit | audit-management |

## ۵.۷ استراتژی تست بک‌اند

- Unit Tests: JUnit 5 + Mockito برای Service layer (Target Coverage > 80%)
- Integration Tests: Testcontainers با PostgreSQL در Docker
- Contract Tests: اعتبارسنجی Embedded OpenAPI
- تست امنیت: بررسی endpointهای محافظت‌نشده بدون توکن

## ۵.۸ فایل پیکربندی نمونه (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/software_portfolio
    username: portfolio_user
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        default_schema: public
  flyway:
    enabled: true
    locations: classpath:db/migration
  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 100MB

server:
  port: 8080
  servlet:
    context-path: /api

springdoc:
  api-docs:
    path: /api/v3/api-docs
  swagger-ui:
    path: /swagger-ui.html

security:
  oauth2:
    resourceserver:
      opaque-token:
        introspection-uri: https://sso.organization.ir/oauth/introspect
        client-id: software-portfolio-client
        client-secret: ${SSO_CLIENT_SECRET}

file:
  storage:
    type: database
    table: document_version
    allowed-types: pdf,doc,docx,xls,xlsx,png,jpg,vsd,vsdx
```

## ۵.۹ ساخت Docker برای بک‌اند

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
```
