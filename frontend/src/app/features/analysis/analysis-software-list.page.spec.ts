import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { SoftwareResponse } from '../../core/models/software.model';
import { SoftwareService } from '../../core/services/software.service';
import { AnalysisSoftwareListPage } from './analysis-software-list.page';

const software: SoftwareResponse = {
  id: 'sw-1',
  code: 'SW-000001',
  nameFa: 'سامانه جامع مالی',
  nameEn: 'Financial System',
  ownerUnit: 'واحد فناوری اطلاعات',
  lifecycleStatus: 'عملیاتی',
};

describe('AnalysisSoftwareListPage', () => {
  let fixture: ComponentFixture<AnalysisSoftwareListPage>;
  let listMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    listMock = vi.fn().mockReturnValue(
      of({ items: [software], pagination: { page: 0, size: 100, totalElements: 1, totalPages: 1 } }),
    );
    await TestBed.configureTestingModule({
      imports: [AnalysisSoftwareListPage],
      providers: [provideRouter([]), { provide: SoftwareService, useValue: { list: listMock } }],
    }).compileComponents();
    fixture = TestBed.createComponent(AnalysisSoftwareListPage);
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('renders software cards with links to analysis forms', () => {
    fixture.detectChanges();

    expect(listMock).toHaveBeenCalledWith({ page: 0, size: 100 });
    expect(fixture.componentInstance.loading()).toBe(false);
    expect(text()).toContain('SW-000001');
    expect(text()).toContain('سامانه جامع مالی');
    expect(text()).toContain('Financial System');
  });

  it('falls back to ownerUnit and then a generic label when names are missing', () => {
    listMock.mockReturnValue(
      of({
        items: [
          { ...software, id: 'sw-2', code: 'SW-000002', nameFa: 'نرم‌افزار دوم', nameEn: null },
          { ...software, id: 'sw-3', code: 'SW-000003', nameFa: 'نرم‌افزار سوم', nameEn: null, ownerUnit: null },
        ],
        pagination: { page: 0, size: 100, totalElements: 2, totalPages: 1 },
      }),
    );

    fixture.detectChanges();

    expect(text()).toContain('واحد فناوری اطلاعات');
    expect(text()).toContain('شناسنامه نرم‌افزار');
  });

  it('shows an empty state when there is no software', () => {
    listMock.mockReturnValue(
      of({ items: [], pagination: { page: 0, size: 100, totalElements: 0, totalPages: 0 } }),
    );

    fixture.detectChanges();

    expect(text()).toContain('نرم‌افزاری برای تحلیل وجود ندارد');
  });

  it('shows an error when loading software fails', () => {
    listMock.mockReturnValue(throwError(() => new Error('خطای فهرست')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('خطای فهرست');
    expect(text()).toContain('خطای فهرست');
  });
});
