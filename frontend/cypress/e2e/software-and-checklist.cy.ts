describe('Software registry and checklist screens', () => {
  it('lists software profiles from the API', () => {
    cy.loginAsAdmin();
    cy.contains('a', 'شناسنامه نرم‌افزارها').click();
    cy.url().should('include', '/software');
    cy.contains('سامانه آزمایشی').should('be.visible');
    cy.contains('SW-0001').should('be.visible');
  });

  it('opens the new software form', () => {
    cy.loginAsAdmin();
    cy.visit('/software/new');
    cy.contains('ثبت شناسنامه').should('be.visible');
  });

  it('shows checklist template page', () => {
    cy.loginAsAdmin();
    cy.visit('/checklist/templates');
    cy.url().should('include', '/checklist/templates');
  });
});
