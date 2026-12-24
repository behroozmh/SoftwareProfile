import './commands';

beforeEach(() => {
  cy.intercept('GET', '**/api/v1/software**', {
    statusCode: 200,
    body: {
      success: true,
      data: [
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
});
