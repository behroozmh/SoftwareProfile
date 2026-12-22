import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { DocumentService } from './document.service';

describe('DocumentService', () => {
  let service: DocumentService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(DocumentService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lists documents of a software', () => {
    let count = 0;
    service.listBySoftware('sw-1').subscribe((docs) => (count = docs.length));
    const request = httpMock.expectOne((req) => req.url === '/api/v1/documents' && req.params.get('softwareId') === 'sw-1');
    expect(request.request.method).toBe('GET');
    request.flush({ success: true, data: [{ id: 'd1', softwareId: 'sw-1', title: 'سند' }] });
    expect(count).toBe(1);
  });

  it('uploads a document as multipart FormData', () => {
    const file = new File(['hello'], 'doc.pdf', { type: 'application/pdf' });
    let uploadedId = '';
    service.upload('sw-1', 'سند معماری', 'architecture', file).subscribe((doc) => (uploadedId = doc.id));

    const request = httpMock.expectOne('/api/v1/documents/upload');
    expect(request.request.method).toBe('POST');
    const body = request.request.body as FormData;
    expect(body instanceof FormData).toBe(true);
    expect(body.get('softwareId')).toBe('sw-1');
    expect(body.get('title')).toBe('سند معماری');
    expect(body.get('documentType')).toBe('architecture');
    expect(body.get('file')).toBeTruthy();
    request.flush({ success: true, data: { id: 'd1', softwareId: 'sw-1', title: 'سند معماری' } });
    expect(uploadedId).toBe('d1');
  });

  it('adds a new document version without a documentType field', () => {
    const file = new File(['v2'], 'doc-v2.pdf', { type: 'application/pdf' });
    service.addVersion('d1', file).subscribe((version) => expect(version.versionNumber).toBe(2));
    const request = httpMock.expectOne('/api/v1/documents/d1/versions');
    expect(request.request.method).toBe('POST');
    const body = request.request.body as FormData;
    expect(body.get('file')).toBeTruthy();
    expect(body.has('documentType')).toBe(false);
    request.flush({
      success: true,
      data: { id: 'v2', documentId: 'd1', versionNumber: 2, fileName: 'doc-v2.pdf' },
    });
  });

  it('downloads a document version and decodes the UTF-8 file name', () => {
    let fileName = '';
    service.download('d1', 2).subscribe((result) => {
      fileName = result.fileName;
      expect(result.blob).toBeInstanceOf(Blob);
    });
    const request = httpMock.expectOne((req) => req.url === '/api/v1/documents/d1/download' && req.params.get('version') === '2');
    request.flush(new Blob(['content']), {
      headers: {
        'Content-Disposition': "attachment; filename*=UTF-8''%D8%B3%D9%86%D8%AF.pdf",
      },
    });
    expect(fileName).toBe('سند.pdf');
  });

  it('approves and lists document versions', () => {
    service.approve('d1').subscribe((doc) => expect(doc.id).toBe('d1'));
    const approveRequest = httpMock.expectOne('/api/v1/documents/d1/approve');
    expect(approveRequest.request.method).toBe('PUT');
    approveRequest.flush({ success: true, data: { id: 'd1', softwareId: 'sw-1', title: 'سند' } });

    service.versions('d1').subscribe((versions) => expect(versions).toEqual([]));
    const versionsRequest = httpMock.expectOne('/api/v1/documents/d1/versions');
    expect(versionsRequest.request.method).toBe('GET');
    versionsRequest.flush({ success: true, data: [] });
  });
});
