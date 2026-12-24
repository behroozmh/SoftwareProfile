import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { SoftwareDocument } from '../../core/models/document.model';
import { SoftwareResponse, SoftwareVersionResponse } from '../../core/models/software.model';
import { AuthService } from '../../core/services/auth.service';
import { DocumentService } from '../../core/services/document.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { SoftwareDetailPage } from './software-detail.page';

const software: SoftwareResponse = {
  id: 'sw-1',
  code: 'SW-000001',
  nameFa: 'سامانه جامع مالی',
  nameEn: 'Financial System',
  description: 'توضیح',
  ownerUnit: 'واحد فناوری اطلاعات',
  lifecycleStatus: 'عملیاتی',
  importanceLevel: 'HIGH',
  sensitivityLevel: 'HIGH',
  lastModifiedDate: '2026-12-01T10:00:00',
};

const version: SoftwareVersionResponse = {
  id: 'ver-1',
  softwareId: 'sw-1',
  versionNumber: '1.1.0',
  releaseDate: '2026-05-01',
  changesSummary: 'انتشار اول',
  lifecycleStatus: 'عملیاتی',
};

const documentItem: SoftwareDocument = {
  id: 'doc-1',
  softwareId: 'sw-1',
  title: 'سند تحلیل و طراحی',
  documentType: 'ANALYSIS',
  uploadedBy: 'dev-admin',
  uploadDate: '2026-02-01T10:00:00',
  latestVersion: {
    id: 'dv-1',
    fileName: 'analysis.pdf',
    fileType: 'application/pdf',
    fileSize: 2048,
    versionNumber: 1,
  },
};

describe('SoftwareDetailPage', () => {
  let fixture: ComponentFixture<SoftwareDetailPage>;
  let getMock: ReturnType<typeof vi.fn>;
  let versionsMock: ReturnType<typeof vi.fn>;
  let deleteMock: ReturnType<typeof vi.fn>;
  let addVersionMock: ReturnType<typeof vi.fn>;
  let listBySoftwareMock: ReturnType<typeof vi.fn>;
  let uploadMock: ReturnType<typeof vi.fn>;
  let approveMock: ReturnType<typeof vi.fn>;
  let downloadMock: ReturnType<typeof vi.fn>;
  let successMock: ReturnType<typeof vi.fn>;
  let hasAnyRoleMock: ReturnType<typeof vi.fn>;
  let navigateSpy: ReturnType<typeof vi.spyOn>;
  let createObjectURLMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    getMock = vi.fn().mockReturnValue(of(software));
    versionsMock = vi.fn().mockReturnValue(of([version]));
    deleteMock = vi.fn().mockReturnValue(of(undefined));
    addVersionMock = vi.fn().mockReturnValue(of(version));
    listBySoftwareMock = vi.fn().mockReturnValue(of([documentItem]));
    uploadMock = vi.fn().mockReturnValue(of(documentItem));
    approveMock = vi.fn().mockReturnValue(of({ ...documentItem, approvedBy: 'dev-admin' }));
    downloadMock = vi.fn().mockReturnValue(of({ blob: new Blob(['file']), fileName: 'analysis.pdf' }));
    successMock = vi.fn();
    hasAnyRoleMock = vi.fn().mockReturnValue(true);
    createObjectURLMock = vi.fn(() => 'blob:doc');
    Object.defineProperty(URL, 'createObjectURL', {
      value: createObjectURLMock,
      writable: true,
      configurable: true,
    });
    Object.defineProperty(URL, 'revokeObjectURL', {
      value: vi.fn(),
      writable: true,
      configurable: true,
    });
    vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(() => undefined);

    await TestBed.configureTestingModule({
      imports: [SoftwareDetailPage],
      providers: [
        provideRouter([]),
        {
          provide: SoftwareService,
          useValue: {
            get: getMock,
            versions: versionsMock,
            delete: deleteMock,
            addVersion: addVersionMock,
          },
        },
        {
          provide: DocumentService,
          useValue: {
            listBySoftware: listBySoftwareMock,
            upload: uploadMock,
            approve: approveMock,
            download: downloadMock,
          },
        },
        { provide: NotificationService, useValue: { success: successMock } },
        { provide: AuthService, useValue: { hasAnyRole: hasAnyRoleMock } },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: 'sw-1' }) } },
        },
      ],
    }).compileComponents();
    navigateSpy = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture = TestBed.createComponent(SoftwareDetailPage);
  });

  afterEach(() => vi.restoreAllMocks());

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('loads software, versions, and documents and renders the general tab', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(getMock).toHaveBeenCalledWith('sw-1');
    expect(versionsMock).toHaveBeenCalledWith('sw-1');
    expect(listBySoftwareMock).toHaveBeenCalledWith('sw-1');
    expect(component.loading()).toBe(false);
    expect(component.versions()).toHaveLength(1);
    expect(component.documents()).toHaveLength(1);
    expect(text()).toContain('سامانه جامع مالی');
    expect(text()).toContain('SW-000001');
  });

  it('switches between detail tabs', () => {
    fixture.detectChanges();

    fixture.componentInstance.setTab('versions');
    fixture.detectChanges();
    expect(fixture.componentInstance.activeTab()).toBe('versions');
    expect(text()).toContain('نسخه‌های نرم‌افزار (1)');

    fixture.componentInstance.setTab('documents');
    fixture.detectChanges();
    expect(fixture.componentInstance.activeTab()).toBe('documents');
    expect(text()).toContain('مستندات (1)');
    expect(text()).toContain('سند تحلیل و طراحی');

    fixture.componentInstance.setTab('general');
    expect(fixture.componentInstance.activeTab()).toBe('general');
  });

  it('falls back to empty collections when versions or documents fail to load', () => {
    versionsMock.mockReturnValue(throwError(() => new Error('versions failed')));
    listBySoftwareMock.mockReturnValue(throwError(() => new Error('documents failed')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.versions()).toEqual([]);
    expect(fixture.componentInstance.documents()).toEqual([]);
  });

  it('shows an error when the software cannot be loaded', () => {
    getMock.mockReturnValue(throwError(() => new Error('شناسنامه یافت نشد')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('شناسنامه یافت نشد');
    expect(text()).toContain('شناسنامه یافت نشد');
  });

  it('deletes software after confirmation and navigates back to the list', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    fixture.detectChanges();

    fixture.componentInstance.deleteSoftware();

    expect(deleteMock).toHaveBeenCalledWith('sw-1');
    expect(successMock).toHaveBeenCalledWith('نرم‌افزار با موفقیت حذف شد.');
    expect(fixture.componentInstance.deleting()).toBe(false);
    expect(navigateSpy).toHaveBeenCalledWith(['/software']);
  });

  it('skips deletion when cancelled or when software is not loaded', () => {
    const confirmSpy = vi.spyOn(window, 'confirm').mockReturnValue(false);

    fixture.componentInstance.deleteSoftware();
    expect(confirmSpy).not.toHaveBeenCalled();

    fixture.detectChanges();
    fixture.componentInstance.deleteSoftware();
    expect(confirmSpy).toHaveBeenCalled();
    expect(deleteMock).not.toHaveBeenCalled();
  });

  it('shows an error when deletion fails', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    deleteMock.mockReturnValue(throwError(() => new Error('حذف ناموفق')));
    fixture.detectChanges();

    fixture.componentInstance.deleteSoftware();

    expect(fixture.componentInstance.deleting()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('حذف ناموفق');
  });

  it('validates and adds a software version, prepending it to the list', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    addVersionMock.mockReturnValue(
      of({ ...version, id: 'ver-2', versionNumber: '2.0.0', releaseDate: null, changesSummary: null }),
    );

    component.addVersion();
    expect(component.versionForm.controls.versionNumber.touched).toBe(true);
    expect(addVersionMock).not.toHaveBeenCalled();

    component.versionForm.setValue({
      versionNumber: '  2.0.0  ',
      releaseDate: '',
      lifecycleStatus: 'عملیاتی',
      changesSummary: '  ',
    });
    component.addVersion();

    expect(addVersionMock).toHaveBeenCalledWith('sw-1', {
      versionNumber: '2.0.0',
      releaseDate: null,
      lifecycleStatus: 'عملیاتی',
      changesSummary: null,
    });
    expect(component.versions()).toHaveLength(2);
    expect(component.versions()[0].versionNumber).toBe('2.0.0');
    expect(component.addingVersion()).toBe(false);
    expect(component.versionForm.controls.versionNumber.value).toBe('');
    expect(successMock).toHaveBeenCalledWith('نسخه جدید نرم‌افزار ثبت شد.');
  });

  it('records version creation errors', () => {
    addVersionMock.mockReturnValue(throwError(() => new Error('ثبت نسخه ناموفق')));
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.versionForm.patchValue({ versionNumber: '2.0.0' });

    component.addVersion();

    expect(component.addingVersion()).toBe(false);
    expect(component.versionError()).toBe('ثبت نسخه ناموفق');
  });

  it('handles document file selection with and without files', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    const file = new File(['pdf'], 'analysis.pdf', { type: 'application/pdf' });

    component.onDocumentFileSelected({
      target: { files: [file] },
    } as unknown as Event);
    expect(component.documentForm.controls.file.value).toBe(file);
    expect(component.documentForm.controls.file.touched).toBe(true);

    component.onDocumentFileSelected({ target: { files: [] } } as unknown as Event);
    expect(component.documentForm.controls.file.value).toBeNull();
  });

  it('validates the document form before uploading', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.uploadDocument();

    expect(uploadMock).not.toHaveBeenCalled();
    expect(component.documentForm.controls.title.touched).toBe(true);
    expect(component.documentForm.controls.file.touched).toBe(true);
  });

  it('uploads a valid document, prepends it, resets the form, and reports failures', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    const file = new File(['pdf'], 'analysis.pdf', { type: 'application/pdf' });
    component.documentForm.setValue({ title: '  سند جدید  ', documentType: '  ', file });

    component.uploadDocument();

    expect(uploadMock).toHaveBeenCalledWith('sw-1', 'سند جدید', null, file);
    expect(component.documents()).toHaveLength(2);
    expect(component.uploadingDocument()).toBe(false);
    expect(component.documentForm.controls.title.value).toBe('');
    expect(successMock).toHaveBeenCalledWith('مستند با موفقیت بارگذاری شد.');

    uploadMock.mockReturnValue(throwError(() => new Error('بارگذاری ناموفق')));
    component.documentForm.setValue({ title: 'سند دوم', documentType: 'DESIGN', file });
    component.uploadDocument();
    expect(component.uploadingDocument()).toBe(false);
    expect(component.documentError()).toBe('بارگذاری ناموفق');
  });

  it('approves documents, replaces the updated item, and reports failures', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.approveDocument(documentItem);

    expect(approveMock).toHaveBeenCalledWith('doc-1');
    expect(component.approvingId()).toBeNull();
    expect(component.documents()[0].approvedBy).toBe('dev-admin');
    expect(successMock).toHaveBeenCalledWith('مستند تأیید شد.');

    approveMock.mockReturnValue(throwError(() => new Error('تأیید ناموفق')));
    component.approveDocument(documentItem);
    expect(component.approvingId()).toBeNull();
    expect(component.documentError()).toBe('تأیید ناموفق');
  });

  it('downloads documents and reports download failures', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.downloadDocument(documentItem);

    expect(downloadMock).toHaveBeenCalledWith('doc-1');
    expect(createObjectURLMock).toHaveBeenCalled();
    expect(component.downloadingId()).toBeNull();

    downloadMock.mockReturnValue(throwError(() => new Error('دانلود ناموفق')));
    component.downloadDocument(documentItem);
    expect(component.downloadingId()).toBeNull();
    expect(component.documentError()).toBe('دانلود ناموفق');
  });

  it('formats file sizes across byte, kilobyte, and megabyte ranges', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(component.formatFileSize(null)).toBe('—');
    expect(component.formatFileSize(0)).toBe('—');
    expect(component.formatFileSize(512)).toBe('512 بایت');
    expect(component.formatFileSize(2048)).toBe('2.0 کیلوبایت');
    expect(component.formatFileSize(3 * 1024 * 1024)).toBe('3.0 مگابایت');
  });

  it('evaluates role-based edit, delete, upload, and approve permissions', () => {
    hasAnyRoleMock.mockReturnValue(false);
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(component.canEdit()).toBe(false);
    expect(component.canDelete()).toBe(false);
    expect(component.canUploadDocument()).toBe(false);
    expect(component.canApproveDocument()).toBe(false);
  });
});
