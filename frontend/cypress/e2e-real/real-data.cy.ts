describe('Real PostgreSQL-backed application flows', () => {
  const createdName = `سامانه آزمون E2E ${Date.now()}`;
  const devHeaders = { 'X-Dev-User': 'e2e-admin', 'X-Dev-Roles': 'ADMIN' };
  let createdSoftwareId: string | null = null;

  afterEach(() => {
    if (createdSoftwareId) {
      cy.request({
        method: 'DELETE',
        url: `/api/v1/software/${createdSoftwareId}`,
        headers: devHeaders,
        failOnStatusCode: false,
      });
      createdSoftwareId = null;
    }
  });

  it('logs in through the real auth API and shows seeded dashboard metrics', () => {
    cy.loginWithRealApi('e2e-admin', 'ADMIN');

    cy.contains('داشبورد مدیریتی').should('be.visible');
    cy.contains('.metric-card', '9 نرم‌افزار').should('be.visible');
    cy.contains('.metric-card', '2 فعال').should('be.visible');
    cy.contains('.metric-card', '3 در حال').should('be.visible');
    cy.contains('.metric-card', '2 متوقف/بازنشسته').should('be.visible');
    cy.contains('.metric-card', '1 پیشنهاد شده').should('be.visible');
    cy.contains('عملیاتی: 2 (22%)').should('be.visible');
    cy.contains('سامانه مدیریت قراردادها').should('be.visible');
  });

  it('lists seeded software and creates a new profile via the UI', () => {
    cy.loginWithRealApi('e2e-admin', 'ADMIN');
    cy.contains('a', 'شناسنامه نرم‌افزارها').click();
    cy.url().should('include', '/software');
    cy.contains('SW-000001').should('be.visible');
    cy.contains('سامانه جامع مالی و بودجه').should('be.visible');

    cy.contains('a', '+ ثبت نرم‌افزار').click();
    cy.url().should('include', '/software/new');
    cy.get('#nameFa').type(createdName);
    cy.get('#nameEn').type('E2E Created System');
    cy.get('#ownerUnit').type('واحد آزمون');
    cy.get('#lifecycleStatus').select('در حال تحلیل');
    cy.get('#importanceLevel').select('HIGH');
    cy.get('#sensitivityLevel').select('MEDIUM');
    cy.contains('button', 'ثبت شناسنامه').click();

    cy.url().should('match', /\/software\/[0-9a-f-]{36}$/);
    cy.contains(createdName).should('be.visible');

    cy.request({
      method: 'GET',
      url: '/api/v1/software',
      headers: devHeaders,
      qs: { name: createdName, page: 0, size: 10 },
    }).then((response) => {
      expect(response.status).to.eq(200);
      const items = response.body.data as Array<{ id: string; nameFa: string }>;
      const match = items.find((item) => item.nameFa === createdName);
      expect(match, 'created software should be persisted in PostgreSQL').to.be.ok;
      createdSoftwareId = match!.id;
    });
  });

  it('shows seeded checklist templates and their dynamic structure', () => {
    cy.loginWithRealApi('e2e-admin', 'ADMIN');
    cy.contains('a', 'قالب‌های چک‌لیست').click();
    cy.url().should('include', '/checklist/templates');
    cy.contains('قالب جامع ارزیابی شناسنامه نرم‌افزار').should('be.visible');
    cy.contains('قالب ارزیابی امنیت و زیرساخت').should('be.visible');

    cy.contains('tr', 'قالب جامع ارزیابی شناسنامه نرم‌افزار')
      .contains('a', 'مشاهده ساختار')
      .click();
    cy.url().should('include', '/checklist/templates/');
    cy.contains('مستندات و الزامات').should('be.visible');
    cy.contains('آیا مستندات تحلیل و طراحی به‌روز و تأییدشده وجود دارد؟').should('be.visible');
  });

  it('renders analytical reports from live reporting endpoints', () => {
    cy.loginWithRealApi('e2e-admin', 'ADMIN');
    cy.contains('a', 'گزارش‌های تحلیلی').click();
    cy.url().should('include', '/reports/analytical');
    cy.contains('گزارش‌های تحلیلی').should('be.visible');
    cy.contains('کل نرم‌افزارها: 9').should('be.visible');
    cy.contains('عملیاتی: 2').should('be.visible');
    cy.contains('در حال انجام: 3').should('be.visible');
    cy.contains('واحد فناوری اطلاعات - 3').should('be.visible');
    cy.contains('Spring Boot - 4').should('be.visible');

    cy.get('#status-filter').select('عملیاتی');
    cy.contains('عملیاتی - 2 (22%)').should('be.visible');
    cy.contains('پیشنهادی - 1').should('not.exist');
  });

  it('renders real high risks and technical debts with threshold filtering', () => {
    cy.loginWithRealApi('e2e-admin', 'ADMIN');
    cy.contains('a', 'ریسک و بدهی فنی').click();
    cy.url().should('include', '/reports/risk-debt');
    cy.contains('ریسک و بدهی فنی').should('be.visible');
    cy.contains('ریسک‌های باز بالا: 3').should('be.visible');
    cy.contains('بدهی‌های فنی باز: 4').should('be.visible');
    cy.contains('ریسک امنیتی نقص کنترل دسترسی').should('be.visible');
    cy.contains('ریسک فنی وابستگی به نسخه قدیمی جاوا').should('be.visible');
    cy.contains('ریسک بسته‌شده پشتیبان‌گیری').should('not.exist');
    cy.contains('ارتقای فریم‌ورک جاوا').should('be.visible');
    cy.contains('حذف کدهای تکراری ماژول حضور و غیاب').should('be.visible');

    cy.get('#risk-threshold').select('0.9');
    cy.contains('ریسک امنیتی نقص کنترل دسترسی').should('be.visible');
    cy.contains('ریسک فنی وابستگی به نسخه قدیمی جاوا').should('not.exist');
  });

  it('exposes live Excel and PDF exports with real report data', () => {
    cy.loginWithRealApi('e2e-admin', 'ADMIN');

    cy.contains('a', 'خروجی Excel').click();
    cy.url().should('include', '/reports/export/excel');
    cy.contains('button', 'خروجی نرم‌افزارها').should('be.enabled');

    cy.request({
      url: '/api/v1/reports/export/excel?reportType=software',
      headers: devHeaders,
    }).then((response) => {
      expect(response.status).to.eq(200);
      expect(response.headers['content-type']).to.contain('spreadsheetml');
      expect(response.body.length).to.be.greaterThan(1000);
      expect(response.body.slice(0, 2)).to.eq('PK');
    });

    cy.request({
      url: '/api/v1/reports/export/excel?reportType=checklist',
      headers: devHeaders,
    }).then((response) => {
      expect(response.status).to.eq(200);
      expect(response.body.slice(0, 2)).to.eq('PK');
    });

    cy.contains('a', 'خروجی PDF').click();
    cy.url().should('include', '/reports/export/pdf');
    cy.contains('button', 'PDF نرم‌افزارها').should('be.enabled');

    cy.request({
      url: '/api/v1/reports/export/pdf?reportType=dashboard',
      headers: devHeaders,
    }).then((response) => {
      expect(response.status).to.eq(200);
      expect(response.headers['content-type']).to.contain('application/pdf');
      expect(response.body.slice(0, 5)).to.eq('%PDF-');
    });
  });
});
