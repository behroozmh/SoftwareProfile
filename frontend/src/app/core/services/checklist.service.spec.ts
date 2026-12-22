import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ChecklistService } from './checklist.service';

describe('ChecklistService', () => {
  let service: ChecklistService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ChecklistService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lists templates with paging parameters', () => {
    let total = 0;
    service.listTemplates(1, 10).subscribe((result) => (total = result.pagination.totalElements));
    const request = httpMock.expectOne(
      (req) =>
        req.url === '/api/v1/checklist/templates' &&
        req.params.get('page') === '1' &&
        req.params.get('size') === '10',
    );
    request.flush({
      success: true,
      data: [{ id: 't1', title: 'قالب', version: 1, isActive: true }],
      pagination: { page: 1, size: 10, totalElements: 11, totalPages: 2 },
    });
    expect(total).toBe(11);
  });

  it('creates a template, reads template detail and versions, and creates a new version', () => {
    const payload = {
      title: 'قالب تحلیل',
      categories: [{ title: 'نیازمندی', questions: [{ questionText: 'سؤال', answerType: 'boolean' }] }],
    };
    service.createTemplate(payload).subscribe((created) => expect(created.id).toBe('t1'));
    const createRequest = httpMock.expectOne('/api/v1/checklist/templates');
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.body).toEqual(payload);
    createRequest.flush({ success: true, data: { id: 't1', title: 'قالب تحلیل', categories: [] } });

    service.getTemplate('t1').subscribe();
    httpMock.expectOne('/api/v1/checklist/templates/t1').flush({ success: true, data: { id: 't1' } });

    service.templateVersions('t1').subscribe((versions) => expect(versions.length).toBe(1));
    httpMock.expectOne('/api/v1/checklist/templates/t1/versions').flush({
      success: true,
      data: [{ id: 'tv1', templateId: 't1', versionNumber: 1, categories: [] }],
    });

    service.createTemplateVersion('t1', 'نسخه دوم').subscribe((version) => expect(version.versionNumber).toBe(2));
    const versionRequest = httpMock.expectOne('/api/v1/checklist/templates/t1/versions');
    expect(versionRequest.request.method).toBe('POST');
    expect(versionRequest.request.body).toEqual({ description: 'نسخه دوم' });
    versionRequest.flush({
      success: true,
      data: { id: 'tv2', templateId: 't1', versionNumber: 2, categories: [] },
    });
  });

  it('lists instances by software and creates a new instance', () => {
    service.listInstances('sw-1').subscribe((instances) => expect(instances.length).toBe(1));
    const listRequest = httpMock.expectOne(
      (req) => req.url === '/api/v1/checklist/instances' && req.params.get('softwareId') === 'sw-1',
    );
    listRequest.flush({ success: true, data: [{ id: 'i1', softwareId: 'sw-1', status: 'تکمیل نشده' }] });

    service.createInstance({ softwareId: 'sw-1', templateId: 't1' }).subscribe((instance) => expect(instance.id).toBe('i1'));
    const createRequest = httpMock.expectOne('/api/v1/checklist/instances');
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.body).toEqual({ softwareId: 'sw-1', templateId: 't1' });
    createRequest.flush({ success: true, data: { id: 'i1', softwareId: 'sw-1' } });
  });

  it('lists and upserts responses', () => {
    service.listResponses('i1').subscribe((responses) => expect(responses.length).toBe(1));
    httpMock.expectOne('/api/v1/checklist/instances/i1/responses').flush({
      success: true,
      data: [{ id: 'r1', instanceId: 'i1', questionId: 'q1', answerText: 'بله', status: 'تکمیل شده' }],
    });

    const requestBody = { questionId: 'q1', answerText: 'بله', status: 'تکمیل شده', score: 100 };
    service.upsertResponse('i1', requestBody).subscribe((saved) => expect(saved.id).toBe('r1'));
    const upsertRequest = httpMock.expectOne('/api/v1/checklist/instances/i1/responses');
    expect(upsertRequest.request.method).toBe('POST');
    expect(upsertRequest.request.body).toEqual(requestBody);
    upsertRequest.flush({ success: true, data: { id: 'r1', instanceId: 'i1', questionId: 'q1' } });
  });

  it('uploads evidence as multipart form data and downloads it', () => {
    const file = new File(['proof'], 'proof.pdf', { type: 'application/pdf' });
    service.uploadEvidence('r1', file, 'مدرک پذیرش').subscribe((evidence) => expect(evidence.fileName).toBe('proof.pdf'));

    const uploadRequest = httpMock.expectOne('/api/v1/checklist/responses/r1/evidence');
    expect(uploadRequest.request.method).toBe('POST');
    const body = uploadRequest.request.body as FormData;
    expect(body instanceof FormData).toBe(true);
    expect(body.get('file')).toBeTruthy();
    expect(body.get('description')).toBe('مدرک پذیرش');
    uploadRequest.flush({
      success: true,
      data: { id: 'e1', responseId: 'r1', fileName: 'proof.pdf' },
    });

    let fileName = '';
    service.downloadEvidence('e1').subscribe((result) => (fileName = result.fileName));
    const downloadRequest = httpMock.expectOne('/api/v1/checklist/evidence/e1/download');
    downloadRequest.flush(new Blob(['proof']), {
      headers: { 'Content-Disposition': 'attachment; filename="proof.pdf"' },
    });
    expect(fileName).toBe('proof.pdf');
  });

  it('reads the weighted score of an instance', () => {
    service.getScore('i1').subscribe((score) => expect(score.overallScore).toBe(87.5));
    const request = httpMock.expectOne('/api/v1/checklist/instances/i1/score');
    request.flush({
      success: true,
      data: { instanceId: 'i1', overallScore: 87.5, totalWeight: 4, categoryScores: [] },
    });
  });

  it('omits a null evidence description from the multipart payload', () => {
    const file = new File(['proof'], 'proof.pdf', { type: 'application/pdf' });
    service.uploadEvidence('r1', file, null).subscribe();
    const uploadRequest = httpMock.expectOne('/api/v1/checklist/responses/r1/evidence');
    const body = uploadRequest.request.body as FormData;
    expect(body.has('description')).toBe(false);
    uploadRequest.flush({ success: true, data: { id: 'e2', responseId: 'r1', fileName: 'proof.pdf' } });
  });
});
