import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AnalysisOverview } from '../../core/models/analysis.model';
import { SoftwareDocument } from '../../core/models/document.model';
import { SoftwareResponse } from '../../core/models/software.model';
import { AnalysisService } from '../../core/services/analysis.service';
import { AuthService } from '../../core/services/auth.service';
import { DocumentService } from '../../core/services/document.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { AnalysisPage } from './analysis.page';

const software: SoftwareResponse = {
  id: 'sw-1',
  code: 'SW-000001',
  nameFa: 'سامانه جامع مالی',
  lifecycleStatus: 'عملیاتی',
};

const overview: AnalysisOverview = {
  softwareId: 'sw-1',
  sections: [
    { category: 'BA', title: 'شناخت کسب‌وکار', content: 'محتوای کسب‌وکار', documentIds: ['doc-1'] },
    { category: 'RE', title: 'تحلیل نیازمندی‌ها', content: '   ', documentIds: [] },
  ],
};

const documents: SoftwareDocument[] = [
  { id: 'doc-1', softwareId: 'sw-1', title: 'سند تحلیل' },
  { id: 'doc-2', softwareId: 'sw-1', title: 'سند معماری' },
];

describe('AnalysisPage', () => {
  let fixture: ComponentFixture<AnalysisPage>;
  let getSoftwareMock: ReturnType<typeof vi.fn>;
  let getOverviewMock: ReturnType<typeof vi.fn>;
  let updateSectionMock: ReturnType<typeof vi.fn>;
  let linkDocumentMock: ReturnType<typeof vi.fn>;
  let listDocumentsMock: ReturnType<typeof vi.fn>;
  let downloadMock: ReturnType<typeof vi.fn>;
  let successMock: ReturnType<typeof vi.fn>;
  let hasAnyRoleMock: ReturnType<typeof vi.fn>;
  let createObjectURLMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    getSoftwareMock = vi.fn().mockReturnValue(of(software));
    getOverviewMock = vi.fn().mockReturnValue(of(overview));
    updateSectionMock = vi.fn().mockImplementation((_id: string, category: string, content: string | null) =>
      of({
        category,
        title: category === 'BA' ? 'شناخت کسب‌وکار' : 'تحلیل نیازمندی‌ها',
        content,
        documentIds: category === 'BA' ? ['doc-1'] : [],
      }),
    );
    linkDocumentMock = vi.fn().mockReturnValue(of({ id: 'link-1', softwareId: 'sw-1', category: 'BA', documentId: 'doc-2' }));
    listDocumentsMock = vi.fn().mockReturnValue(of(documents));
    downloadMock = vi.fn().mockReturnValue(of({ blob: new Blob(['file']), fileName: 'doc.pdf' }));
    successMock = vi.fn();
    hasAnyRoleMock = vi.fn().mockReturnValue(true);
    createObjectURLMock = vi.fn(() => 'blob:analysis');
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
      imports: [AnalysisPage],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ softwareId: 'sw-1' }) } },
        },
        { provide: SoftwareService, useValue: { get: getSoftwareMock } },
        {
          provide: AnalysisService,
          useValue: {
            getOverview: getOverviewMock,
            updateSection: updateSectionMock,
            linkDocument: linkDocumentMock,
          },
        },
        {
          provide: DocumentService,
          useValue: { listBySoftware: listDocumentsMock, download: downloadMock },
        },
        { provide: NotificationService, useValue: { success: successMock } },
        { provide: AuthService, useValue: { hasAnyRole: hasAnyRoleMock } },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(AnalysisPage);
  });

  afterEach(() => vi.restoreAllMocks());

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('loads the software analysis overview, documents, and computed progress', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(getSoftwareMock).toHaveBeenCalledWith('sw-1');
    expect(getOverviewMock).toHaveBeenCalledWith('sw-1');
    expect(listDocumentsMock).toHaveBeenCalledWith('sw-1');
    expect(component.loading()).toBe(false);
    expect(component.sections()).toHaveLength(2);
    expect(component.activeCategory()).toBe('BA');
    expect(component.selectedSection()?.category).toBe('BA');
    expect(component.completedSections()).toBe(1);
    expect(component.progressWidth()).toBe('50%');
    expect(component.form.controls.content.value).toBe('محتوای کسب‌وکار');
    expect(component.availableDocuments().map((doc) => doc.id)).toEqual(['doc-2']);
    expect(text()).toContain('سامانه جامع مالی');
  });

  it('falls back to the BA category and 0% progress when there are no sections', () => {
    getOverviewMock.mockReturnValue(of({ softwareId: 'sw-1', sections: [] }));

    fixture.detectChanges();

    expect(fixture.componentInstance.activeCategory()).toBe('BA');
    expect(fixture.componentInstance.selectedSection()).toBeUndefined();
    expect(fixture.componentInstance.progressWidth()).toBe('0%');
    expect(fixture.componentInstance.form.controls.content.value).toBe('');
  });

  it('defaults documents to an empty list when document loading fails', () => {
    listDocumentsMock.mockReturnValue(throwError(() => new Error('documents failed')));

    fixture.detectChanges();

    expect(fixture.componentInstance.documents()).toEqual([]);
    expect(fixture.componentInstance.loading()).toBe(false);
  });

  it('shows an error when loading the analysis overview fails', () => {
    getOverviewMock.mockReturnValue(throwError(() => new Error('تحلیل یافت نشد')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('تحلیل یافت نشد');
  });

  it('switches categories and resets the form to the selected section content', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.selectCategory('RE');

    expect(component.activeCategory()).toBe('RE');
    expect(component.form.controls.content.value).toBe('   ');
    expect(component.selectedSection()?.category).toBe('RE');
    expect(component.form.controls.content.pristine).toBe(true);

    component.selectCategory('UNKNOWN');
    expect(component.activeCategory()).toBe('UNKNOWN');
    expect(component.form.controls.content.value).toBe('');
  });

  it('keeps the current category when discarding dirty changes is cancelled', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.content.setValue('تغییر ذخیره‌نشده');
    component.form.controls.content.markAsDirty();
    const confirmSpy = vi.spyOn(window, 'confirm').mockReturnValue(false);

    component.selectCategory('RE');

    expect(confirmSpy).toHaveBeenCalled();
    expect(component.activeCategory()).toBe('BA');

    confirmSpy.mockReturnValue(true);
    component.selectCategory('RE');
    expect(component.activeCategory()).toBe('RE');
  });

  it('saves the selected section and replaces it in the overview', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.content.setValue('  محتوای به‌روز  ');
    component.form.controls.content.markAsDirty();

    component.saveSection();

    expect(updateSectionMock).toHaveBeenCalledWith('sw-1', 'BA', 'محتوای به‌روز');
    expect(component.saving()).toBe(false);
    expect(component.selectedSection()?.content).toBe('محتوای به‌روز');
    expect(component.form.controls.content.pristine).toBe(true);
    expect(successMock).toHaveBeenCalledWith('دسته «شناخت کسب‌وکار» ذخیره شد.');
  });

  it('saves empty content as null and reports save failures', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.content.setValue('   ');

    component.saveSection();
    expect(updateSectionMock).toHaveBeenCalledWith('sw-1', 'BA', null);

    updateSectionMock.mockReturnValue(throwError(() => new Error('ذخیره ناموفق')));
    component.saveSection();
    expect(component.saving()).toBe(false);
    expect(component.error()).toBe('ذخیره ناموفق');
  });

  it('does not save or link when the user cannot edit', () => {
    hasAnyRoleMock.mockReturnValue(false);
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.documentId.setValue('doc-2');

    component.saveSection();
    component.linkDocument();

    expect(updateSectionMock).not.toHaveBeenCalled();
    expect(linkDocumentMock).not.toHaveBeenCalled();
  });

  it('does not save when there is no selected section', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.selectCategory('UNKNOWN');

    component.saveSection();

    expect(updateSectionMock).not.toHaveBeenCalled();
  });

  it('validates document selection before linking', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.documentId.setValue('');

    component.linkDocument();

    expect(linkDocumentMock).not.toHaveBeenCalled();
    expect(component.error()).toBe('برای اتصال، یک مستند انتخاب کنید.');
  });

  it('links the selected document to the active category', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.documentId.setValue('doc-2');

    component.linkDocument();

    expect(linkDocumentMock).toHaveBeenCalledWith('sw-1', { category: 'BA', documentId: 'doc-2' });
    expect(component.selectedSection()?.documentIds).toEqual(['doc-1', 'doc-2']);
    expect(component.form.controls.documentId.value).toBe('');
    expect(successMock).toHaveBeenCalledWith('مستند به دسته تحلیل و طراحی متصل شد.');
    expect(component.linking()).toBe(false);
  });

  it('ignores linking when there is no selected section', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.selectCategory('UNKNOWN');
    component.form.controls.documentId.setValue('doc-2');

    component.linkDocument();

    expect(linkDocumentMock).not.toHaveBeenCalled();
  });

  it('reports link failures', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.documentId.setValue('doc-2');
    linkDocumentMock.mockReturnValue(throwError(() => new Error('اتصال ناموفق')));

    component.linkDocument();

    expect(component.linking()).toBe(false);
    expect(component.error()).toBe('اتصال ناموفق');
  });

  it('downloads documents and records download failures', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.downloadDocument('doc-1');

    expect(downloadMock).toHaveBeenCalledWith('doc-1');
    expect(createObjectURLMock).toHaveBeenCalled();
    expect(component.downloadingDocumentId()).toBeNull();

    downloadMock.mockReturnValue(throwError(() => new Error('دانلود ناموفق')));
    component.downloadDocument('doc-1');
    expect(component.downloadingDocumentId()).toBeNull();
    expect(component.error()).toBe('دانلود ناموفق');
  });

  it('resolves document titles, category metadata, and content presence', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(component.documentTitle('doc-1')).toBe('سند تحلیل');
    expect(component.documentTitle('missing')).toBe('missing');
    expect(component.metaFor('BA').label).toBe('شناخت کسب‌وکار');
    expect(component.metaFor('ZZ')).toEqual({
      label: 'ZZ',
      icon: '📄',
      hint: 'دسته‌بندی تحلیل و طراحی',
    });
    expect(component.hasContent('BA')).toBe(true);
    expect(component.hasContent('RE')).toBe(false);
    expect(component.hasContent('UNKNOWN')).toBe(false);
  });
});
