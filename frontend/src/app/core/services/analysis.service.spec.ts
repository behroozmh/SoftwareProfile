import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AnalysisService } from './analysis.service';

describe('AnalysisService', () => {
  let service: AnalysisService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AnalysisService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('loads the analysis overview for a software', () => {
    let count = 0;
    service.getOverview('sw-1').subscribe((overview) => (count = overview.sections.length));
    const request = httpMock.expectOne('/api/v1/analysis/sw-1');
    expect(request.request.method).toBe('GET');
    request.flush({
      success: true,
      data: {
        softwareId: 'sw-1',
        sections: [{ category: 'BA', title: 'شناخت کسب‌وکار', content: null, documentIds: [] }],
      },
    });
    expect(count).toBe(1);
  });

  it('updates a category section', () => {
    service.updateSection('sw-1', 'RE', 'نیازمندی‌ها').subscribe((section) => expect(section.category).toBe('RE'));
    const request = httpMock.expectOne('/api/v1/analysis/sw-1/RE');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ content: 'نیازمندی‌ها' });
    request.flush({
      success: true,
      data: { category: 'RE', title: 'تحلیل نیازمندی‌ها', content: 'نیازمندی‌ها', documentIds: [] },
    });
  });

  it('links an existing software document to a category', () => {
    service.linkDocument('sw-1', { category: 'AR', documentId: 'doc-1' }).subscribe((link) => {
      expect(link.documentId).toBe('doc-1');
    });
    const request = httpMock.expectOne('/api/v1/analysis/sw-1/documents');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ category: 'AR', documentId: 'doc-1' });
    request.flush({
      success: true,
      data: { id: 'link-1', softwareId: 'sw-1', category: 'AR', documentId: 'doc-1' },
    });
  });
});
