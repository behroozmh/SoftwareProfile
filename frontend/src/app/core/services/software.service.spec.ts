import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { SoftwareService } from './software.service';
import { SoftwareResponse } from '../models/software.model';

const software: SoftwareResponse = {
  id: '22222222-2222-2222-2222-222222222222',
  code: 'SW-000001',
  nameFa: 'سامانه اسناد',
  lifecycleStatus: 'عملیاتی',
};

describe('SoftwareService', () => {
  let service: SoftwareService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(SoftwareService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lists software with query parameters and pagination metadata', () => {
    let total = 0;
    service.list({ name: 'اسناد', lifecycleStatus: 'عملیاتی', page: 1, size: 10 }).subscribe((result) => {
      expect(result.items).toEqual([software]);
      expect(result.pagination.totalElements).toBe(1);
      total = result.pagination.totalElements;
    });

    const request = httpMock.expectOne(
      (req) =>
        req.url === '/api/v1/software' &&
        req.params.get('name') === 'اسناد' &&
        req.params.get('lifecycleStatus') === 'عملیاتی' &&
        req.params.get('page') === '1' &&
        req.params.get('size') === '10',
    );
    expect(request.request.method).toBe('GET');
    request.flush({
      success: true,
      data: [software],
      pagination: { page: 1, size: 10, totalElements: 1, totalPages: 1 },
    });
    expect(total).toBe(1);
  });

  it('creates and updates software', () => {
    service.create({ nameFa: 'نرم‌افزار جدید' }).subscribe((created) => {
      expect(created.code).toBe('SW-000001');
    });
    const createRequest = httpMock.expectOne('/api/v1/software');
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.body).toEqual({ nameFa: 'نرم‌افزار جدید' });
    createRequest.flush({ success: true, data: software });

    service.update(software.id, { nameFa: 'نام جدید' }).subscribe();
    const updateRequest = httpMock.expectOne(`/api/v1/software/${software.id}`);
    expect(updateRequest.request.method).toBe('PUT');
    updateRequest.flush({ success: true, data: { ...software, nameFa: 'نام جدید' } });
  });

  it('deletes software', () => {
    service.delete(software.id).subscribe();
    const request = httpMock.expectOne(`/api/v1/software/${software.id}`);
    expect(request.request.method).toBe('DELETE');
    request.flush(null);
  });

  it('reads versions and adds a new version', () => {
    service.versions(software.id).subscribe((versions) => expect(versions).toEqual([]));
    const listRequest = httpMock.expectOne(`/api/v1/software/${software.id}/versions`);
    expect(listRequest.request.method).toBe('GET');
    listRequest.flush({ success: true, data: [] });

    service
      .addVersion(software.id, { versionNumber: '1.1.0', lifecycleStatus: 'عملیاتی' })
      .subscribe((version) => expect(version.versionNumber).toBe('1.1.0'));
    const addRequest = httpMock.expectOne(`/api/v1/software/${software.id}/versions`);
    expect(addRequest.request.method).toBe('POST');
    expect(addRequest.request.body).toEqual({ versionNumber: '1.1.0', lifecycleStatus: 'عملیاتی' });
    addRequest.flush({
      success: true,
      data: { id: 'v1', softwareId: software.id, versionNumber: '1.1.0' },
    });
  });

  it('throws the server message when the API envelope reports failure', () => {
    let message = '';
    service.get(software.id).subscribe({
      error: (error: Error) => (message = error.message),
    });
    httpMock.expectOne(`/api/v1/software/${software.id}`).flush({
      success: false,
      errors: ['نرم‌افزار یافت نشد'],
    });
    expect(message).toBe('نرم‌افزار یافت نشد');
  });
});
