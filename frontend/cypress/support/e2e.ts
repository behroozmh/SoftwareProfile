import './commands';

// Only the mocked specs under cypress/e2e use legacy intercepts. Real-API specs under
// cypress/e2e-real talk to the live backend and PostgreSQL database without API mocks.
const isRealSpec = Cypress.spec.relative.replace(/\\/g, '/').includes('cypress/e2e-real/');

beforeEach(() => {
  if (isRealSpec) {
    return;
  }

  cy.intercept('GET', '**/api/v1/software**', {
    statusCode: 200,
    body: {
      success: true,
      data: [
        {
          id: '11111111-1111-1111-1111-111111111111',
          code: 'SW-0001',
          nameFa: 'سامانه آزمایشی',
          nameEn: 'Sample System',
          lifecycleStatus: 'عملیاتی',
          importanceLevel: 'HIGH',
          ownerUnit: 'واحد فناوری اطلاعات',
          createdDate: '2026-01-01T10:00:00Z',
        },
        {
          id: '22222222-2222-2222-2222-222222222222',
          code: 'SW-0002',
          nameFa: 'سامانه در حال توسعه',
          nameEn: 'In-progress System',
          lifecycleStatus: 'در حال توسعه',
          importanceLevel: 'MEDIUM',
          ownerUnit: 'واحد مالی',
          createdDate: '2026-02-01T10:00:00Z',
        },
      ],
      pagination: { page: 0, size: 100, totalElements: 2, totalPages: 1 },
    },
  }).as('softwareList');

  cy.intercept('GET', '**/api/v1/checklist/templates**', {
    statusCode: 200,
    body: {
      success: true,
      data: [],
      pagination: { page: 0, size: 1, totalElements: 0, totalPages: 0 },
    },
  }).as('checklistTemplates');

  cy.intercept('GET', '**/api/v1/reports/dashboard', {
    statusCode: 200,
    body: {
      success: true,
      data: {
        totalSoftware: 2,
        operationalSoftware: 1,
        inProgressSoftware: 1,
        retiredOrStoppedSoftware: 0,
        proposedSoftware: 0,
        checklistTemplateCount: 0,
        lifecycleDistribution: [{ status: 'عملیاتی', count: 1, percent: 50 }],
        importanceDistribution: [{ level: 'HIGH', count: 1 }],
        recentSoftware: [
          {
            id: '11111111-1111-1111-1111-111111111111',
            code: 'SW-0001',
            nameFa: 'سامانه نمونه',
            nameEn: 'Sample System',
            lifecycleStatus: 'عملیاتی',
            importanceLevel: 'HIGH',
            ownerUnit: 'واحد فناوری اطلاعات',
            createdDate: '2026-01-01T10:00:00Z',
          },
        ],
      },
    },
  }).as('dashboardReport');

  cy.intercept('GET', '**/api/v1/reports/software-by-unit', {
    statusCode: 200,
    body: {
      success: true,
      data: [{ unit: 'واحد فناوری اطلاعات', count: 1, percent: 50 }],
    },
  }).as('softwareByUnit');

  cy.intercept('GET', '**/api/v1/reports/technology-distribution', {
    statusCode: 200,
    body: {
      success: true,
      data: [{ technology: 'Spring Boot', category: 'framework', count: 1 }],
    },
  }).as('technologyDistribution');

  cy.intercept('GET', '**/api/v1/reports/high-risks**', {
    statusCode: 200,
    body: { success: true, data: [] },
  }).as('highRisks');

  cy.intercept('GET', '**/api/v1/reports/technical-debts', {
    statusCode: 200,
    body: {
      success: true,
      data: { totalItems: 1, openItems: 1, totalEstimatedCost: 100, items: [] },
    },
  }).as('technicalDebts');
});
