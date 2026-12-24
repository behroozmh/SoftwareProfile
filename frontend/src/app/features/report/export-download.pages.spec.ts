import { Type } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject, throwError } from 'rxjs';
import { DownloadResult } from '../../core/models/api.model';
import { ReportService } from '../../core/services/report.service';
import { ExcelExportDownloadPage } from './excel-export-download.page';
import { PdfExportDownloadPage } from './pdf-export-download.page';

describe('Report export download pages', () => {
  let excelExportMock: ReturnType<typeof vi.fn>;
  let pdfExportMock: ReturnType<typeof vi.fn>;
  let createObjectURLMock: ReturnType<typeof vi.fn>;
  let revokeObjectURLMock: ReturnType<typeof vi.fn>;
  let clickSpy: ReturnType<typeof vi.spyOn>;

  beforeEach(() => {
    excelExportMock = vi.fn();
    pdfExportMock = vi.fn();
    createObjectURLMock = vi.fn(() => 'blob:export-url');
    revokeObjectURLMock = vi.fn();
    Object.defineProperty(URL, 'createObjectURL', {
      value: createObjectURLMock,
      writable: true,
      configurable: true,
    });
    Object.defineProperty(URL, 'revokeObjectURL', {
      value: revokeObjectURLMock,
      writable: true,
      configurable: true,
    });
    clickSpy = vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(() => undefined);
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  function configure<T>(component: Type<T>): ComponentFixture<T> {
    TestBed.configureTestingModule({
      imports: [component],
      providers: [
        {
          provide: ReportService,
          useValue: { exportExcel: excelExportMock, exportPdf: pdfExportMock },
        },
      ],
    });
    return TestBed.createComponent(component);
  }

  it('downloads an Excel export and toggles the busy state', () => {
    const pending = new Subject<DownloadResult>();
    excelExportMock.mockReturnValue(pending);
    const fixture = configure(ExcelExportDownloadPage);
    fixture.detectChanges();
    const buttons = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('button'),
    ) as HTMLButtonElement[];

    buttons[0].click();
    fixture.detectChanges();

    expect(excelExportMock).toHaveBeenCalledWith('software');
    expect(createObjectURLMock).not.toHaveBeenCalled();
    expect(buttons.every((button) => button.disabled)).toBe(true);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('در حال تولید فایل...');

    pending.next({ blob: new Blob(['xlsx']), fileName: 'software.xlsx' });
    fixture.detectChanges();

    expect(createObjectURLMock).toHaveBeenCalled();
    expect(clickSpy).toHaveBeenCalledTimes(1);
    expect(buttons.every((button) => !button.disabled)).toBe(true);
  });

  it('shows an error when the Excel export fails', () => {
    excelExportMock.mockReturnValue(throwError(() => new Error('خطای خروجی اکسل')));
    const fixture = configure(ExcelExportDownloadPage);
    const component = fixture.componentInstance;

    component.exportReport('checklist');
    fixture.detectChanges();

    expect(excelExportMock).toHaveBeenCalledWith('checklist');
    expect(component.busy()).toBe(false);
    expect(component.error()).toBe('خطای خروجی اکسل');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('خطای خروجی اکسل');
  });

  it('downloads a PDF export and toggles the busy state', () => {
    const pending = new Subject<DownloadResult>();
    pdfExportMock.mockReturnValue(pending);
    const fixture = configure(PdfExportDownloadPage);
    const component = fixture.componentInstance;
    fixture.detectChanges();
    const buttons = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('button'),
    ) as HTMLButtonElement[];

    buttons[2].click();
    fixture.detectChanges();

    expect(pdfExportMock).toHaveBeenCalledWith('dashboard');
    expect(component.busy()).toBe(true);
    expect(buttons.every((button) => button.disabled)).toBe(true);

    pending.next({ blob: new Blob(['pdf']), fileName: 'dashboard.pdf' });
    fixture.detectChanges();

    expect(clickSpy).toHaveBeenCalledTimes(1);
    expect(component.busy()).toBe(false);
    expect(buttons.every((button) => !button.disabled)).toBe(true);
  });

  it('shows an error when the PDF export fails', () => {
    pdfExportMock.mockReturnValue(throwError(() => new Error('خطای خروجی PDF')));
    const fixture = configure(PdfExportDownloadPage);
    const component = fixture.componentInstance;

    component.exportReport('software');
    fixture.detectChanges();

    expect(pdfExportMock).toHaveBeenCalledWith('software');
    expect(component.busy()).toBe(false);
    expect(component.error()).toBe('خطای خروجی PDF');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('خطای خروجی PDF');
  });
});
