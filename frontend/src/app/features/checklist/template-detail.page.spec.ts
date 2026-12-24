import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import {
  ChecklistTemplateDetail,
  ChecklistTemplateVersion,
} from '../../core/models/checklist.model';
import { AuthService } from '../../core/services/auth.service';
import { ChecklistService } from '../../core/services/checklist.service';
import { NotificationService } from '../../core/services/notification.service';
import { ChecklistTemplateDetailPage } from './template-detail.page';

const detail: ChecklistTemplateDetail = {
  id: 'tpl-1',
  templateVersionId: 'ver-2',
  versionNumber: 2,
  title: 'قالب جامع ارزیابی شناسنامه نرم‌افزار',
  description: 'قالب اصلی ارزیابی',
  isActive: true,
  createdDate: '2026-01-01T10:00:00',
  categories: [
    {
      id: 'cat-1',
      code: 'DOC',
      title: 'مستندات و الزامات',
      description: 'دسته مستندات',
      questions: [
        {
          id: 'q-1',
          categoryId: 'cat-1',
          questionText: 'آیا مستندات تحلیل و طراحی به‌روز است؟',
          answerType: 'boolean',
          isRequired: true,
          weight: 2,
          acceptanceCriteria: 'مستندات تأییدشده موجود باشد',
          responsibleRole: 'ANALYST',
          options: [],
        },
        {
          id: 'q-2',
          categoryId: 'cat-1',
          questionText: 'سطح بلوغ معماری',
          answerType: 'choice',
          isRequired: false,
          weight: null,
          acceptanceCriteria: null,
          responsibleRole: 'UNKNOWN_ROLE',
          options: [
            { id: 'opt-1', optionText: 'بالا', score: 5 },
            { id: 'opt-2', optionText: 'متوسط', score: null },
          ],
        },
      ],
    },
    {
      id: 'cat-2',
      code: null,
      title: 'دسته بدون سؤال',
      description: null,
      questions: [],
    },
  ],
};

const versions: ChecklistTemplateVersion[] = [
  { id: 'ver-2', templateId: 'tpl-1', versionNumber: 2, description: null, isActive: true, categories: [] },
  { id: 'ver-1', templateId: 'tpl-1', versionNumber: 1, description: null, isActive: false, categories: [] },
];

describe('ChecklistTemplateDetailPage', () => {
  let fixture: ComponentFixture<ChecklistTemplateDetailPage>;
  let getTemplateMock: ReturnType<typeof vi.fn>;
  let templateVersionsMock: ReturnType<typeof vi.fn>;
  let createVersionMock: ReturnType<typeof vi.fn>;
  let successMock: ReturnType<typeof vi.fn>;
  let hasAnyRoleMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    getTemplateMock = vi.fn().mockReturnValue(of(detail));
    templateVersionsMock = vi.fn().mockReturnValue(of(versions));
    createVersionMock = vi.fn().mockReturnValue(of({ id: 'ver-3', versionNumber: 3 }));
    successMock = vi.fn();
    hasAnyRoleMock = vi.fn().mockReturnValue(true);

    await TestBed.configureTestingModule({
      imports: [ChecklistTemplateDetailPage],
      providers: [
        provideRouter([]),
        {
          provide: ChecklistService,
          useValue: {
            getTemplate: getTemplateMock,
            templateVersions: templateVersionsMock,
            createTemplateVersion: createVersionMock,
          },
        },
        { provide: NotificationService, useValue: { success: successMock } },
        { provide: AuthService, useValue: { hasAnyRole: hasAnyRoleMock } },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: 'tpl-1' }) } },
        },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(ChecklistTemplateDetailPage);
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('loads and renders the template structure, versions, and questions', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(getTemplateMock).toHaveBeenCalledWith('tpl-1');
    expect(templateVersionsMock).toHaveBeenCalledWith('tpl-1');
    expect(component.loading()).toBe(false);
    expect(component.totalQuestions()).toBe(2);
    expect(component.canManage()).toBe(true);
    expect(text()).toContain('قالب جامع ارزیابی شناسنامه نرم‌افزار');
    expect(text()).toContain('مستندات و الزامات');
    expect(text()).toContain('آیا مستندات تحلیل و طراحی به‌روز است؟');
    expect(text()).toContain('بله / خیر');
    expect(text()).toContain('سطح بلوغ معماری');
    expect(text()).toContain('بالا');
    expect(text()).toContain('دسته بدون سؤال');
    expect(text()).toContain('سؤالی برای این دسته ثبت نشده است.');
    expect(text()).toContain('نسخه 2');
  });

  it('renders the empty structure message when there are no categories', () => {
    getTemplateMock.mockReturnValue(of({ ...detail, categories: [], isActive: false, description: null }));

    fixture.detectChanges();

    expect(fixture.componentInstance.totalQuestions()).toBe(0);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('این قالب هیچ دسته‌بندی‌ای ندارد');
  });

  it('maps role labels and answers unknown or empty roles', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(component.roleLabel('ANALYST')).toBe('تحلیل‌گر');
    expect(component.roleLabel('UNKNOWN_ROLE')).toBe('UNKNOWN_ROLE');
    expect(component.roleLabel(null)).toBe('—');
    expect(component.roleLabel(undefined)).toBe('—');
  });

  it('shows an error when loading the template fails', () => {
    getTemplateMock.mockReturnValue(throwError(() => new Error('قالب یافت نشد')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('قالب یافت نشد');
  });

  it('finishes loading even when loading versions fails', () => {
    templateVersionsMock.mockReturnValue(throwError(() => new Error('نسخه‌ها ناموفق')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.template()).toEqual(detail);
    expect(fixture.componentInstance.versions()).toEqual([]);
  });

  it('does not create a version when the prompt is cancelled', () => {
    vi.spyOn(window, 'prompt').mockReturnValue(null);
    fixture.detectChanges();

    fixture.componentInstance.createVersion();

    expect(createVersionMock).not.toHaveBeenCalled();
  });

  it('creates a new template version, notifies the user, and reloads', () => {
    vi.spyOn(window, 'prompt').mockReturnValue('  نسخه سوم  ');
    fixture.detectChanges();

    fixture.componentInstance.createVersion();

    expect(createVersionMock).toHaveBeenCalledWith('tpl-1', 'نسخه سوم');
    expect(successMock).toHaveBeenCalledWith('نسخه جدید قالب ایجاد شد و ساختار نسخه قبلی کپی شد.');
    expect(fixture.componentInstance.creatingVersion()).toBe(false);
    expect(getTemplateMock).toHaveBeenCalledTimes(2);
  });

  it('sends null description when the prompt is empty and reports failures', () => {
    vi.spyOn(window, 'prompt').mockReturnValue('   ');
    createVersionMock.mockReturnValue(throwError(() => new Error('ایجاد نسخه ناموفق')));
    fixture.detectChanges();

    fixture.componentInstance.createVersion();

    expect(createVersionMock).toHaveBeenCalledWith('tpl-1', null);
    expect(fixture.componentInstance.creatingVersion()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('ایجاد نسخه ناموفق');
  });

  it('hides the version creation button for users who cannot manage templates', () => {
    hasAnyRoleMock.mockReturnValue(false);

    fixture.detectChanges();

    expect(fixture.componentInstance.canManage()).toBe(false);
    expect((fixture.nativeElement as HTMLElement).textContent).not.toContain('ایجاد نسخه جدید قالب');
  });

  it('handles a missing route id by requesting an empty id', () => {
    TestBed.resetTestingModule();
    getTemplateMock = vi.fn().mockReturnValue(throwError(() => new Error('شناسه نامعتبر')));
    TestBed.configureTestingModule({
      imports: [ChecklistTemplateDetailPage],
      providers: [
        provideRouter([]),
        {
          provide: ChecklistService,
          useValue: {
            getTemplate: getTemplateMock,
            templateVersions: templateVersionsMock,
            createTemplateVersion: createVersionMock,
          },
        },
        { provide: NotificationService, useValue: { success: successMock } },
        { provide: AuthService, useValue: { hasAnyRole: hasAnyRoleMock } },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({}) } },
        },
      ],
    });
    fixture = TestBed.createComponent(ChecklistTemplateDetailPage);
    fixture.detectChanges();

    expect(getTemplateMock).toHaveBeenCalledWith('');
    expect(fixture.componentInstance.templateId()).toBe('');
  });
});
