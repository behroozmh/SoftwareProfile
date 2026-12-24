import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { SoftwareResponse } from '../../core/models/software.model';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { SoftwareFormPage } from './software-form.page';

const existing: SoftwareResponse = {
  id: 'sw-1',
  code: 'SW-000001',
  nameFa: 'سامانه جامع مالی',
  nameEn: 'Financial System',
  description: 'توضیح',
  ownerUnit: 'واحد فناوری اطلاعات',
  productOwner: 'مالک محصول',
  projectManager: 'مدیر پروژه',
  technicalManager: 'مدیر فنی',
  productionTeam: 'تیم تولید',
  startDate: '2026-01-01',
  goLiveDate: '2026-06-01',
  lifecycleStatus: 'عملیاتی',
  importanceLevel: 'HIGH',
  sensitivityLevel: 'HIGH',
  businessGroup: 'مالی',
};

describe('SoftwareFormPage', () => {
  let fixture: ComponentFixture<SoftwareFormPage>;
  let getMock: ReturnType<typeof vi.fn>;
  let createMock: ReturnType<typeof vi.fn>;
  let updateMock: ReturnType<typeof vi.fn>;
  let successMock: ReturnType<typeof vi.fn>;
  let navigateSpy: ReturnType<typeof vi.spyOn>;

  async function setup(id?: string, existingResponse: SoftwareResponse = existing): Promise<void> {
    getMock = vi.fn().mockReturnValue(of(existingResponse));
    createMock = vi.fn().mockReturnValue(of({ ...existing, id: 'sw-new', code: 'SW-000010' }));
    updateMock = vi.fn().mockReturnValue(of(existing));
    successMock = vi.fn();

    await TestBed.configureTestingModule({
      imports: [SoftwareFormPage],
      providers: [
        provideRouter([]),
        {
          provide: SoftwareService,
          useValue: { get: getMock, create: createMock, update: updateMock },
        },
        { provide: NotificationService, useValue: { success: successMock } },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap(id ? { id } : {}) } },
        },
      ],
    }).compileComponents();
    navigateSpy = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture = TestBed.createComponent(SoftwareFormPage);
    fixture.detectChanges();
  }

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('renders the create form and does not load software in create mode', async () => {
    await setup();
    const component = fixture.componentInstance;

    expect(component.isEdit()).toBe(false);
    expect(getMock).not.toHaveBeenCalled();
    expect(text()).toContain('ثبت شناسنامه نرم‌افزار');
  });

  it('validates the form and reports validation errors before submitting', async () => {
    await setup();
    const component = fixture.componentInstance;

    component.submit();

    expect(createMock).not.toHaveBeenCalled();
    expect(component.form.controls.nameFa.touched).toBe(true);
    expect(component.error()).toBe('لطفاً خطاهای اعتبارسنجی فرم را برطرف کنید.');
    expect(component.hasError('nameFa')).toBe(true);
    expect(component.hasError('nameFa', 'required')).toBe(true);
    expect(component.hasError('unknown')).toBe(false);

    component.form.controls.nameFa.setValue('x'.repeat(201));
    expect(component.hasError('nameFa', 'maxlength')).toBe(true);
  });

  it('creates a new software profile, normalizes optional fields, and navigates to detail', async () => {
    await setup();
    const component = fixture.componentInstance;
    component.form.patchValue({
      nameFa: '  سامانه آزمون  ',
      nameEn: '  Test System  ',
      description: '   ',
      ownerUnit: 'واحد آزمون',
      lifecycleStatus: 'در حال تحلیل',
      importanceLevel: 'HIGH',
      sensitivityLevel: 'MEDIUM',
    });

    component.submit();

    expect(createMock).toHaveBeenCalledWith({
      nameFa: 'سامانه آزمون',
      nameEn: 'Test System',
      description: null,
      ownerUnit: 'واحد آزمون',
      productOwner: null,
      projectManager: null,
      technicalManager: null,
      productionTeam: null,
      startDate: null,
      goLiveDate: null,
      lifecycleStatus: 'در حال تحلیل',
      importanceLevel: 'HIGH',
      sensitivityLevel: 'MEDIUM',
      businessGroup: null,
    });
    expect(successMock).toHaveBeenCalledWith('نرم‌افزار با کد SW-000010 ثبت شد.');
    expect(component.submitting()).toBe(false);
    expect(navigateSpy).toHaveBeenCalledWith(['/software', 'sw-new']);
  });

  it('shows an error when creation fails', async () => {
    await setup();
    createMock.mockReturnValue(throwError(() => new Error('ثبت ناموفق')));
    const component = fixture.componentInstance;
    component.form.controls.nameFa.setValue('سامانه آزمون');

    component.submit();

    expect(component.submitting()).toBe(false);
    expect(component.error()).toBe('ثبت ناموفق');
  });

  it('loads existing software in edit mode and updates it', async () => {
    await setup('sw-1');
    const component = fixture.componentInstance;

    expect(getMock).toHaveBeenCalledWith('sw-1');
    expect(component.isEdit()).toBe(true);
    expect(component.form.controls.nameFa.value).toBe('سامانه جامع مالی');
    expect(component.form.controls.ownerUnit.value).toBe('واحد فناوری اطلاعات');
    expect(component.loading()).toBe(false);
    expect(text()).toContain('ویرایش شناسنامه نرم‌افزار');

    component.submit();

    expect(updateMock).toHaveBeenCalledWith('sw-1', expect.objectContaining({ nameFa: 'سامانه جامع مالی' }));
    expect(successMock).toHaveBeenCalledWith('شناسنامه نرم‌افزار با موفقیت به‌روزرسانی شد.');
    expect(navigateSpy).toHaveBeenCalledWith(['/software', 'sw-1']);
  });

  it('fills defaults for missing optional fields when editing', async () => {
    await setup('sw-2', {
      id: 'sw-2',
      code: 'SW-000002',
      nameFa: 'ناقص',
      lifecycleStatus: null,
      importanceLevel: null,
      sensitivityLevel: null,
    });
    const component = fixture.componentInstance;

    expect(component.isEdit()).toBe(true);
    expect(component.form.controls.nameEn.value).toBe('');
    expect(component.form.controls.description.value).toBe('');
    expect(component.form.controls.ownerUnit.value).toBe('');
    expect(component.form.controls.startDate.value).toBe('');
    expect(component.form.controls.lifecycleStatus.value).toBe('پیشنهادی');
    expect(component.form.controls.importanceLevel.value).toBe('');
    expect(component.form.controls.sensitivityLevel.value).toBe('');
  });

  it('shows an error when loading software fails', async () => {
    getMock = vi.fn().mockReturnValue(throwError(() => new Error('شناسنامه یافت نشد')));
    await TestBed.configureTestingModule({
      imports: [SoftwareFormPage],
      providers: [
        provideRouter([]),
        { provide: SoftwareService, useValue: { get: getMock, create: createMock, update: updateMock } },
        { provide: NotificationService, useValue: { success: successMock } },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: 'missing' }) } },
        },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(SoftwareFormPage);
    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('شناسنامه یافت نشد');
  });

  it('validates date ranges and shows the date range error once the form is touched', async () => {
    await setup();
    const component = fixture.componentInstance;

    expect(component.showDateRangeError()).toBe(false);
    component.form.patchValue({ startDate: '2026-06-01', goLiveDate: '2026-01-01' });
    component.form.markAllAsTouched();

    expect(component.form.hasError('dateRange')).toBe(true);
    expect(component.showDateRangeError()).toBe(true);
  });
});
