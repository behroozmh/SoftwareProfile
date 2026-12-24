import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ApiService } from './api.service';
import { ReportService } from './report.service';

describe('ReportService', () => {
  let service: ReportService;
  let downloadMock: ReturnType<typeof vi.fn>;

  beforeEach(() => {
    downloadMock = vi.fn().mockReturnValue(of({ blob: new Blob(['x']), fileName: 'report.xlsx' }));
    TestBed.configureTestingModule({
      providers: [ReportService, { provide: ApiService, useValue: { download: downloadMock } }],
    });
    service = TestBed.inject(ReportService);
  });

  it('requests an Excel export for the given report type', () => {
    let fileName = '';
    service.exportExcel('software').subscribe((result) => (fileName = result.fileName));

    expect(downloadMock).toHaveBeenCalledWith('/v1/reports/export/excel', { reportType: 'software' });
    expect(fileName).toBe('report.xlsx');
  });

  it('requests a PDF export for the given report type', () => {
    service.exportPdf('checklist').subscribe();

    expect(downloadMock).toHaveBeenCalledWith('/v1/reports/export/pdf', { reportType: 'checklist' });
  });
});
