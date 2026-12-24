import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ChecklistInstance, ChecklistTemplateSummary } from '../../core/models/checklist.model';
import { SoftwareResponse } from '../../core/models/software.model';
import { AuthService } from '../../core/services/auth.service';
import { ChecklistService } from '../../core/services/checklist.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { ChecklistInstanceListPage } from './instance-list.page';

const softwares: SoftwareResponse[] = [
  { id: 'sw-1', code: 'SW-000001', nameFa: 'سامانه جامع مالی', lifecycleStatus: 'عملیاتی' },
];

const templates: ChecklistTemplateSummary[] = [
  { id: 'tpl-1', title: 'قالب جامع', version: 2, isActive: true },
  { id: 'tpl-off', title: 'قالب غیرفعال', version: 1, isActive: false },
];

const instances: ChecklistInstance[] = [
  {
    id: 'inst-1',
    softwareId: 'sw-1',
    templateId: 'tpl-1',
    versionNumber: 2,
    status: 'در حال تکمیل',
    totalScore: 75,
    assessedBy: 'dev-admin',
    assessedDate: '2026-03-01',
    createdDate: '2026-02-01',
  },
];

describe('ChecklistInstanceListPage', () => {
  let fixture: ComponentFixture<ChecklistInstanceListPage>;
  let listSoftwareMock: ReturnType<typeof vi.fn>;
  let listTemplatesMock: ReturnType<typeof vi.fn>;
  let listInstancesMock: ReturnType<typeof vi.fn>;
  let createInstanceMock: ReturnType<typeof vi.fn>;
  let successMock: ReturnType<typeof vi.fn>;
  let hasAnyRoleMock: ReturnType<typeof vi.fn>;
  let navigateSpy: ReturnType<typeof vi.spyOn>;

  async function setup(queryParams: Record<string, string> = {}): Promise<void> {
    listSoftwareMock = vi.fn().mockReturnValue(
      of({ items: softwares, pagination: { page: 0, size: 100, totalElements: 1, totalPages: 1 } }),
    );
    listTemplatesMock = vi.fn().mockReturnValue(
      of({ items: templates, pagination: { page: 0, size: 100, totalElements: 2, totalPages: 1 } }),
    );
    listInstancesMock = vi.fn().mockReturnValue(of(instances));
    createInstanceMock = vi.fn().mockReturnValue(
      of({ id: 'inst-new', softwareId: 'sw-1', templateId: 'tpl-1' }),
    );
    successMock = vi.fn();
    hasAnyRoleMock = vi.fn().mockReturnValue(true);

    await TestBed.configureTestingModule({
      imports: [ChecklistInstanceListPage],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: { paramMap: convertToParamMap({}) },
            queryParamMap: of(convertToParamMap(queryParams)),
          },
        },
        { provide: SoftwareService, useValue: { list: listSoftwareMock } },
        {
          provide: ChecklistService,
          useValue: {
            listTemplates: listTemplatesMock,
            listInstances: listInstancesMock,
            createInstance: createInstanceMock,
          },
        },
        { provide: NotificationService, useValue: { success: successMock } },
        { provide: AuthService, useValue: { hasAnyRole: hasAnyRoleMock } },
      ],
    }).compileComponents();
    navigateSpy = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture = TestBed.createComponent(ChecklistInstanceListPage);
  }

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('loads lookups, keeps only active templates, and shows the empty selection state', async () => {
    await setup();
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(listSoftwareMock).toHaveBeenCalledWith({ page: 0, size: 100 });
    expect(listTemplatesMock).toHaveBeenCalledWith(0, 100);
    expect(component.softwares()).toHaveLength(1);
    expect(component.templates().map((item) => item.id)).toEqual(['tpl-1']);
    expect(component.loadingLookups()).toBe(false);
    expect(component.selectedSoftwareId()).toBe('');
    expect(listInstancesMock).not.toHaveBeenCalled();
    expect(text()).toContain('نرم‌افزاری انتخاب نشده است');
  });

  it('loads instances and preselects the template from query parameters', async () => {
    await setup({ softwareId: 'sw-1', templateId: 'tpl-1' });
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(listInstancesMock).toHaveBeenCalledWith('sw-1');
    expect(component.selectedSoftwareId()).toBe('sw-1');
    expect(component.createSoftwareId()).toBe('sw-1');
    expect(component.createTemplateId()).toBe('tpl-1');
    expect(component.instances()).toHaveLength(1);
    expect(text()).toContain('سامانه جامع مالی');
    expect(text()).toContain('SW-000001');
    expect(text()).toContain('75');
  });

  it('renders instance rows without score when totalScore is missing', async () => {
    await setup({ softwareId: 'sw-1' });
    listInstancesMock.mockReturnValue(of([{ ...instances[0], totalScore: null, status: null }]));
    fixture.detectChanges();

    expect(text()).toContain('تکمیل / مشاهده');
    expect(text()).toContain('dev-admin');
  });

  it('shows an empty state when no instances exist for the selected software', async () => {
    await setup({ softwareId: 'sw-1' });
    listInstancesMock.mockReturnValue(of([]));
    fixture.detectChanges();

    expect(text()).toContain('چک‌لیستی برای این نرم‌افزار وجود ندارد');
  });

  it('changes the selected software and updates query params', async () => {
    await setup();
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.onSoftwareChange('sw-1');

    expect(component.selectedSoftwareId()).toBe('sw-1');
    expect(component.createSoftwareId()).toBe('sw-1');
    expect(navigateSpy).toHaveBeenCalledWith([], {
      relativeTo: expect.anything(),
      queryParams: { softwareId: 'sw-1' },
      queryParamsHandling: 'merge',
    });

    component.onSoftwareChange('');
    expect(component.selectedSoftwareId()).toBe('');
    expect(component.instances()).toEqual([]);
  });

  it('resolves software names and falls back to the id for unknown software', async () => {
    await setup();
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(component.softwareName('sw-1')).toBe('سامانه جامع مالی');
    expect(component.softwareName('missing')).toBe('missing');
  });

  it('validates required selections before creating an instance', async () => {
    await setup();
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.createSoftwareId.set('');
    component.createInstance();
    expect(component.createError()).toBe('انتخاب نرم‌افزار الزامی است.');
    expect(createInstanceMock).not.toHaveBeenCalled();

    component.createSoftwareId.set('sw-1');
    component.createTemplateId.set('');
    component.createInstance();
    expect(component.createError()).toBe('انتخاب قالب چک‌لیست الزامی است.');
    expect(createInstanceMock).not.toHaveBeenCalled();
  });

  it('creates an instance and navigates to its detail page', async () => {
    await setup();
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.createSoftwareId.set('sw-1');
    component.createTemplateId.set('tpl-1');

    component.createInstance();

    expect(createInstanceMock).toHaveBeenCalledWith({ softwareId: 'sw-1', templateId: 'tpl-1' });
    expect(component.creating()).toBe(false);
    expect(successMock).toHaveBeenCalledWith(
      'نمونه چک‌لیست ایجاد شد. اکنون می‌توانید سؤالات را تکمیل کنید.',
    );
    expect(navigateSpy).toHaveBeenCalledWith(['/checklist/instances', 'inst-new'], {
      queryParams: { softwareId: 'sw-1' },
    });
  });

  it('shows an error when instance creation fails', async () => {
    await setup();
    createInstanceMock.mockReturnValue(throwError(() => new Error('ایجاد نمونه ناموفق')));
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.createSoftwareId.set('sw-1');
    component.createTemplateId.set('tpl-1');

    component.createInstance();

    expect(component.creating()).toBe(false);
    expect(component.createError()).toBe('ایجاد نمونه ناموفق');
  });

  it('continues loading lookups when software or template lookups fail', async () => {
    await setup();
    listSoftwareMock.mockReturnValue(throwError(() => new Error('software failed')));
    listTemplatesMock.mockReturnValue(throwError(() => new Error('templates failed')));
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(component.loadingLookups()).toBe(false);
    expect(component.softwares()).toEqual([]);
    expect(component.templates()).toEqual([]);
    expect(component.error()).toContain('ناموفق بود');
  });

  it('shows an error when loading instances fails', async () => {
    await setup({ softwareId: 'sw-1' });
    listInstancesMock.mockReturnValue(throwError(() => new Error('نمونه‌ها ناموفق')));
    fixture.detectChanges();

    expect(fixture.componentInstance.loadingInstances()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('نمونه‌ها ناموفق');
  });

  it('hides instance creation for read-only users', async () => {
    await setup();
    hasAnyRoleMock.mockReturnValue(false);
    fixture.detectChanges();

    expect(fixture.componentInstance.canCreate()).toBe(false);
    expect(text()).not.toContain('ایجاد نمونه چک‌لیست جدید');
  });
});
