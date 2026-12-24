declare global {
  namespace Cypress {
    interface Chainable {
      /** Mocked dev login used by the offline Cypress specs under cypress/e2e. */
      loginAsAdmin(): Chainable<void>;
      /** Real dev login used by live specs under cypress/e2e-real. */
      loginWithRealApi(username?: string, roles?: string): Chainable<void>;
    }
  }
}

Cypress.Commands.add('loginAsAdmin', () => {
  cy.intercept('POST', '**/api/v1/auth/login', {
    statusCode: 200,
    body: {
      success: true,
      data: {
        id: '00000000-0000-0000-0000-000000000001',
        username: 'e2e-admin',
        displayName: 'مدیر آزمایشی',
        roles: ['ADMIN'],
        isActive: true,
      },
    },
  }).as('devLogin');

  cy.visit('/login');
  cy.get('#username').clear().type('e2e-admin');
  cy.get('button[type="submit"]').click();
  cy.wait('@devLogin');
  cy.url().should('include', '/dashboard');
});

Cypress.Commands.add('loginWithRealApi', (username = 'e2e-admin', roles = 'ADMIN') => {
  cy.visit('/login');
  cy.get('#username').clear().type(username);
  cy.get('#roles').select(roles);
  cy.get('button[type="submit"]').click();
  cy.url().should('include', '/dashboard');
  cy.contains('داشبورد مدیریتی').should('be.visible');
});

export {};
