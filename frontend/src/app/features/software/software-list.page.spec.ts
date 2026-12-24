import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { SoftwareResponse } from '../../core/models/software.model';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { SoftwareListPage } from './software-list.page';

const software: SoftwareResponse = {
  id: 'sw-1',
  code: 'SW-000001',
  nameFa: 'سامانه جامع مالی',
  nameEn: 'Financial System',
  ownerUnit: 'واحد فناوری اطلاعات',
  lifecycleStatus: 'عملیاتی',
  importanceLevel: 'HIGH',
  version: 2,
  createdDate: '2026-01-10T10:00:00',
};

describe('SoftwareListPage', () => {
  let fixture: ComponentFixture<SoftwareListPage>;
  let listMock: ReturnType<typeof vi.fn>;
  let deleteMock: ReturnType<typeof vi.fn>;
  let hasAnyRoleMock: ReturnType<typeof vi.fn>;
  let successMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    listMock = vi.fn().mockReturnValue(
      of({
        items: [software],
        pagination: { page: 0, size: 10, totalElements: 1, totalPages: 1 },
      }),
    );
    deleteMock = vi.fn().mockReturnValue(of(undefined));
    hasAnyRoleMock = vi.fn().mockReturnValue(true);
    successMock = vi.fn();

    await TestBed.configureTestingModule({
      imports: [SoftwareListPage],
      providers: [
        provideRouter([]),
        {
          provide: SoftwareService,
          useValue: { list: listMock, delete: deleteMock },
        },
        { provide: AuthService, useValue: { hasAnyRole: hasAnyRoleMock } },
        { provide: NotificationService, useValue: { success: successMock } },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(SoftwareListPage);
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('loads and renders software rows with actions for privileged roles', () => {
    fixture.detectChanges();

    expect(listMock).toHaveBeenCalledWith({
      name: undefined,
      ownerUnit: undefined,
      lifecycleStatus: undefined,
      page: 0,
      size: 10,
    });
    expect(fixture.componentInstance.loading()).toBe(false);
    expect(text()).toContain('SW-000001');
    expect(text()).toContain('سامانه جامع مالی');
    expect(text()).toContain('Financial System');
    expect(text()).toContain('زیاد');
    expect(text()).toContain('حذف');
    expect(text()).toContain('ثبت نرم‌افزار');
  });

  it('hides edit, delete, and create actions for read-only users', () => {
    hasAnyRoleMock.mockReturnValue(false);

    fixture.detectChanges();

    expect(fixture.componentInstance.canEdit()).toBe(false);
    expect(fixture.componentInstance.canDelete()).toBe(false);
    expect(text()).not.toContain('ثبت نرم‌افزار');
    expect(text()).not.toContain('حذف');
  });

  it('shows empty state and error alert', () => {
    listMock.mockReturnValueOnce(
      of({ items: [], pagination: { page: 0, size: 10, totalElements: 0, totalPages: 0 } }),
    );
    fixture.detectChanges();
    expect(text()).toContain('نرم‌افزاری یافت نشد');

    fixture.componentInstance.error.set('خطای بارگذاری');
    fixture.detectChanges();
    expect(text()).toContain('خطای بارگذاری');
  });

  it('applies and resets filters and resets the page to zero', () => {
    fixture.detectChanges();
    fixture.componentInstance.page.set(2);
    fixture.componentInstance.filterName.set('  مالی  ');
    fixture.componentInstance.filterOwnerUnit.set('  IT  ');
    fixture.componentInstance.filterStatus.set('عملیاتی');

    fixture.componentInstance.applyFilters();

    expect(listMock).toHaveBeenLastCalledWith({
      name: 'مالی',
      ownerUnit: 'IT',
      lifecycleStatus: 'عملیاتی',
      page: 0,
      size: 10,
    });
    expect(fixture.componentInstance.page()).toBe(0);

    fixture.componentInstance.onPageChange(2);
    expect(fixture.componentInstance.page()).toBe(2);
    expect(listMock).toHaveBeenLastCalledWith(expect.objectContaining({ page: 2 }));

    fixture.componentInstance.resetFilters();
    expect(fixture.componentInstance.filterName()).toBe('');
    expect(fixture.componentInstance.filterOwnerUnit()).toBe('');
    expect(fixture.componentInstance.filterStatus()).toBe('');
    expect(fixture.componentInstance.page()).toBe(0);
    expect(listMock).toHaveBeenLastCalledWith({
      name: undefined,
      ownerUnit: undefined,
      lifecycleStatus: undefined,
      page: 0,
      size: 10,
    });
  });

  it('shows an error when loading fails', () => {
    listMock.mockReturnValue(throwError(() => new Error('دسترسی به سرور قطع است')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('دسترسی به سرور قطع است');
  });

  it('does nothing when software deletion is cancelled', () => {
    const confirmSpy = vi.spyOn(window, 'confirm').mockReturnValue(false);
    fixture.detectChanges();

    fixture.componentInstance.deleteSoftware(software);

    expect(confirmSpy).toHaveBeenCalled();
    expect(deleteMock).not.toHaveBeenCalled();
    confirmSpy.mockRestore();
  });

  it('deletes software, reloads, and steps back from an empty last page', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    fixture.detectChanges();
    fixture.componentInstance.page.set(1);

    fixture.componentInstance.deleteSoftware(software);

    expect(deleteMock).toHaveBeenCalledWith('sw-1');
    expect(successMock).toHaveBeenCalledWith('نرم‌افزار به‌صورت منطقی حذف شد.');
    expect(fixture.componentInstance.deletingId()).toBeNull();
    expect(fixture.componentInstance.page()).toBe(0);
    expect(listMock).toHaveBeenLastCalledWith(expect.objectContaining({ page: 0 }));
  });

  it('keeps the current page when deleting on the first page', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    fixture.detectChanges();

    fixture.componentInstance.deleteSoftware(software);

    expect(fixture.componentInstance.page()).toBe(0);
  });

  it('shows an error when deletion fails', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    deleteMock.mockReturnValue(throwError(() => new Error('حذف ناموفق')));
    fixture.detectChanges();

    fixture.componentInstance.deleteSoftware(software);

    expect(fixture.componentInstance.deletingId()).toBeNull();
    expect(fixture.componentInstance.error()).toBe('حذف ناموفق');
  });
});
