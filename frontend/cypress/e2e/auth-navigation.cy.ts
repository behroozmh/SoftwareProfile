describe('Authentication and navigation', () => {
  it('redirects unauthenticated users to the login page', () => {
    cy.visit('/dashboard');
    cy.url().should('include', '/login');
    cy.contains('SoftwareProfile').should('be.visible');
  });

  it('logs in as dev admin and renders the management dashboard', () => {
    cy.loginAsAdmin();
    cy.wait('@dashboardReport');

    cy.contains('داشبورد مدیریتی').should('be.visible');
    cy.contains('2 نرم‌افزار').should('be.visible');
    cy.contains('1 فعال').should('be.visible');
    cy.contains('1 در حال').should('be.visible');
    cy.contains('سامانه نمونه').should('be.visible');
    cy.contains('عملیاتی: 1 (50%)').should('be.visible');
  });

  it('navigates to analytical and risk reports and displays metrics', () => {
    cy.loginAsAdmin();
    cy.contains('a', 'گزارش‌های تحلیلی').click();
    cy.url().should('include', '/reports/analytical');
    cy.contains('گزارش‌های تحلیلی').should('be.visible');
    cy.contains('کل نرم‌افزارها: 2').should('be.visible');
    cy.contains('عملیاتی - 1 (50%)').should('be.visible');
    cy.contains('واحد فناوری اطلاعات - 1').should('be.visible');
    cy.contains('Spring Boot - 1').should('be.visible');

    cy.contains('a', 'ریسک و بدهی فنی').click();
    cy.url().should('include', '/reports/risk-debt');
    cy.contains('ریسک و بدهی فنی').should('be.visible');
    cy.contains('عوامل ریسک').should('be.visible');
    cy.contains('بدهی‌های فنی باز: 1').should('be.visible');
  });

  it('opens export pages and exposes Excel/PDF actions', () => {
    cy.loginAsAdmin();
    cy.contains('a', 'خروجی Excel').click();
    cy.url().should('include', '/reports/export/excel');
    cy.contains('خروجی فایل Excel').should('be.visible');
    cy.contains('button', 'خروجی نرم‌افزارها').should('be.enabled');

    cy.contains('a', 'خروجی PDF').click();
    cy.url().should('include', '/reports/export/pdf');
    cy.contains('خروجی فایل PDF').should('be.visible');
    cy.contains('button', 'PDF نرم‌افزارها').should('be.enabled');
  });
});
