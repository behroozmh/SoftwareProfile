declare global {
  namespace Cypress {
    interface Chainable {
      loginAsAdmin(): Chainable<void>;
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
        displayName: 'مدیر تست',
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

export {};
