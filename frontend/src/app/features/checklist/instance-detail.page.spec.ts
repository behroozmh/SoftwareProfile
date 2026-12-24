import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { Subject, of, throwError } from 'rxjs';
import {
  ChecklistCategory,
  ChecklistEvidence,
  ChecklistInstance,
  ChecklistResponse,
  ChecklistScore,
  ChecklistTemplateDetail,
  ChecklistTemplateVersion,
} from '../../core/models/checklist.model';
import { SoftwareResponse } from '../../core/models/software.model';
import { AuthService } from '../../core/services/auth.service';
import { ChecklistService } from '../../core/services/checklist.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { ChecklistInstanceDetailPage } from './instance-detail.page';

const software: SoftwareResponse = {
  id: 'sw-1',
  code: 'SW-000001',
  nameFa: 'سامانه جامع مالی',
  lifecycleStatus: 'عملیاتی',
};

const categories: ChecklistCategory[] = [
  {
    id: 'cat-1',
    code: 'DOC',
    title: 'مستندات و الزامات',
    description: 'توضیح دسته اول',
    questions: [
      {
        id: 'q-1',
        questionText: 'آیا مستندات تحلیل موجود است؟',
        answerType: 'BOOLEAN',
        isRequired: true,
        weight: 2,
        acceptanceCriteria: 'مستند تأییدشده موجود باشد',
        options: [],
      },
      {
        id: 'q-2',
        questionText: 'سطح بلوغ معماری',
        answerType: 'choice',
        isRequired: false,
        weight: 3,
        options: [
          { id: 'o-1', optionText: 'بالا', score: 5 },
          { id: 'o-2', optionText: 'بدون امتیاز', score: null },
        ],
      },
      {
        id: 'q-3',
        questionText: 'توضیح متنی',
        answerType: 'text_long',
        isRequired: false,
        dependsOnQuestionId: 'q-1',
        options: [],
      },
      {
        id: 'q-4',
        questionText: 'تعداد کاربران',
        answerType: 'number',
        isRequired: false,
        options: [],
      },
      {
        id: 'q-5',
        questionText: 'امتیاز دستی',
        answerType: 'score',
        isRequired: false,
        options: [],
      },
      {
        id: 'q-6',
        questionText: 'تاریخ بازبینی',
        answerType: 'date',
        isRequired: false,
        options: [],
      },
      {
        id: 'q-7',
        questionText: 'پیوند مخزن',
        answerType: 'link',
        isRequired: false,
        options: [],
      },
      {
        id: 'q-8',
        questionText: 'جدول نقش‌ها',
        answerType: 'table',
        isRequired: false,
        options: [],
      },
      {
        id: 'q-9',
        questionText: 'نام کوتاه',
        answerType: 'text_short',
        isRequired: false,
        options: [],
      },
    ],
  },
  {
    id: 'cat-2',
    code: null,
    title: 'دسته دوم',
    description: null,
    questions: [
      {
        id: 'q-10',
        questionText: 'سؤال بدون وزن',
        answerType: 'boolean',
        isRequired: false,
        options: [],
      },
    ],
  },
];

const detail: ChecklistTemplateDetail = {
  id: 'tpl-1',
  templateVersionId: 'ver-2',
  versionNumber: 2,
  title: 'قالب جامع ارزیابی',
  isActive: true,
  categories,
};

const instance: ChecklistInstance = {
  id: 'inst-1',
  softwareId: 'sw-1',
  templateId: 'tpl-1',
  templateVersionId: 'ver-2',
  versionNumber: 2,
  status: 'در حال تکمیل',
  totalScore: 87.5,
  assessedBy: 'dev-admin',
  assessedDate: '2026-03-01',
};

const responses: ChecklistResponse[] = [
  {
    id: 'resp-1',
    instanceId: 'inst-1',
    questionId: 'q-1',
    answerText: 'بله',
    status: 'تکمیل شده',
    score: 100,
    answerFile: null,
  },
  {
    id: 'resp-2',
    instanceId: 'inst-1',
    questionId: 'q-2',
    answerText: 'بالا',
    status: 'تکمیل شده',
    score: 5,
    answerFile: 'evidence.pdf',
  },
];

const score: ChecklistScore = {
  instanceId: 'inst-1',
  overallScore: 87.5,
  totalWeight: 5,
  status: 'در حال تکمیل',
  categoryScores: [
    {
      categoryId: 'cat-1',
      categoryCode: 'DOC',
      categoryTitle: 'مستندات و الزامات',
      score: 87.5,
      totalWeight: 4,
      questionCount: 9,
    },
    {
      categoryId: 'cat-2',
      categoryCode: null,
      categoryTitle: 'دسته دوم',
      score: 0,
      totalWeight: 1,
      questionCount: 1,
    },
  ],
};

const versions: ChecklistTemplateVersion[] = [
  { id: 'ver-2', templateId: 'tpl-1', versionNumber: 2, description: null, isActive: true, categories },
];

const evidence: ChecklistEvidence = {
  id: 'ev-1',
  responseId: 'resp-1',
  fileName: 'evidence.pdf',
  description: 'شاهد اصلی',
  uploadedBy: 'dev-admin',
  uploadedDate: '2026-03-02',
};

interface SetupOptions {
  instanceId?: string;
  softwareId?: string;
  software?: SoftwareResponse;
  instanceList?: ChecklistInstance[];
  detail?: ChecklistTemplateDetail;
  versions?: ChecklistTemplateVersion[];
  responses?: ChecklistResponse[];
  score?: ChecklistScore | null;
  getSoftware?: ReturnType<typeof vi.fn>;
  listInstances?: ReturnType<typeof vi.fn>;
  getTemplate?: ReturnType<typeof vi.fn>;
  templateVersions?: ReturnType<typeof vi.fn>;
  listResponses?: ReturnType<typeof vi.fn>;
  getScore?: ReturnType<typeof vi.fn>;
  upsertResponse?: ReturnType<typeof vi.fn>;
  uploadEvidence?: ReturnType<typeof vi.fn>;
  downloadEvidence?: ReturnType<typeof vi.fn>;
  canEdit?: boolean;
}

describe('ChecklistInstanceDetailPage', () => {
  let fixture: ComponentFixture<ChecklistInstanceDetailPage>;
  let component: ChecklistInstanceDetailPage;
  let mocks: {
    getSoftware: ReturnType<typeof vi.fn>;
    listInstances: ReturnType<typeof vi.fn>;
    getTemplate: ReturnType<typeof vi.fn>;
    templateVersions: ReturnType<typeof vi.fn>;
    listResponses: ReturnType<typeof vi.fn>;
    getScore: ReturnType<typeof vi.fn>;
    upsertResponse: ReturnType<typeof vi.fn>;
    uploadEvidence: ReturnType<typeof vi.fn>;
    downloadEvidence: ReturnType<typeof vi.fn>;
    success: ReturnType<typeof vi.fn>;
    info: ReturnType<typeof vi.fn>;
    error: ReturnType<typeof vi.fn>;
    hasAnyRole: ReturnType<typeof vi.fn>;
  };

  async function setup(options: SetupOptions = {}): Promise<void> {
    TestBed.resetTestingModule();
    mocks = {
      getSoftware: options.getSoftware ?? vi.fn().mockReturnValue(of(options.software ?? software)),
      listInstances:
        options.listInstances ??
        vi.fn().mockReturnValue(of(options.instanceList ?? [instance])),
      getTemplate: options.getTemplate ?? vi.fn().mockReturnValue(of(options.detail ?? detail)),
      templateVersions:
        options.templateVersions ?? vi.fn().mockReturnValue(of(options.versions ?? versions)),
      listResponses:
        options.listResponses ?? vi.fn().mockReturnValue(of(options.responses ?? responses)),
      getScore: options.getScore ?? vi.fn().mockReturnValue(of(options.score === undefined ? score : options.score)),
      upsertResponse:
        options.upsertResponse ??
        vi.fn().mockImplementation((_instanceId: string, request: Record<string, unknown>) =>
          of({
            id: `resp-${String(request['questionId'])}`,
            instanceId: 'inst-1',
            ...request,
          }),
        ),
      uploadEvidence: options.uploadEvidence ?? vi.fn().mockReturnValue(of(evidence)),
      downloadEvidence:
        options.downloadEvidence ??
        vi.fn().mockReturnValue(of({ blob: new Blob(['evidence']), fileName: 'evidence.pdf' })),
      success: vi.fn(),
      info: vi.fn(),
      error: vi.fn(),
      hasAnyRole: vi.fn().mockReturnValue(options.canEdit ?? true),
    };

    await TestBed.configureTestingModule({
      imports: [ChecklistInstanceDetailPage],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: convertToParamMap({ id: options.instanceId ?? 'inst-1' }),
              queryParamMap: convertToParamMap(
                options.softwareId === undefined
                  ? { softwareId: 'sw-1' }
                  : options.softwareId
                    ? { softwareId: options.softwareId }
                    : {},
              ),
            },
          },
        },
        { provide: SoftwareService, useValue: { get: mocks.getSoftware } },
        {
          provide: ChecklistService,
          useValue: {
            listInstances: mocks.listInstances,
            getTemplate: mocks.getTemplate,
            templateVersions: mocks.templateVersions,
            listResponses: mocks.listResponses,
            getScore: mocks.getScore,
            upsertResponse: mocks.upsertResponse,
            uploadEvidence: mocks.uploadEvidence,
            downloadEvidence: mocks.downloadEvidence,
          },
        },
        {
          provide: NotificationService,
          useValue: { success: mocks.success, info: mocks.info, error: mocks.error },
        },
        { provide: AuthService, useValue: { hasAnyRole: mocks.hasAnyRole } },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(ChecklistInstanceDetailPage);
    component = fixture.componentInstance;
  }

  beforeEach(() => {
    sessionStorage.clear();
    Object.defineProperty(URL, 'createObjectURL', {
      value: vi.fn(() => 'blob:evidence'),
      writable: true,
      configurable: true,
    });
    Object.defineProperty(URL, 'revokeObjectURL', {
      value: vi.fn(),
      writable: true,
      configurable: true,
    });
    vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(() => undefined);
  });

  afterEach(() => {
    vi.restoreAllMocks();
    sessionStorage.clear();
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  function fileInput(file?: File): HTMLInputElement {
    return { files: file ? [file] : [], value: file ? file.name : '' } as unknown as HTMLInputElement;
  }

  function descriptionInput(value = ''): HTMLInputElement {
    return { value } as HTMLInputElement;
  }

  it('requires the software id query parameter before loading', async () => {
    await setup({ softwareId: '' });

    fixture.detectChanges();

    expect(mocks.getSoftware).not.toHaveBeenCalled();
    expect(component.loading()).toBe(false);
    expect(component.error()).toContain('شناسه نرم‌افزار در آدرس مشخص نیست');
    expect(text()).toContain('شناسه نرم‌افزار در آدرس مشخص نیست');
  });

  it('loads the template, versions, responses, score, and renders every answer type', async () => {
    sessionStorage.setItem(
      'softwareprofile.evidence.resp-1',
      JSON.stringify([
        { id: 'ev-1', responseId: 'resp-1', fileName: 'evidence.pdf', description: 'شاهد اصلی', uploadedBy: 'dev-admin', uploadedDate: '2026-03-02' },
        { id: 'ev-2', responseId: 'resp-1', fileName: 'second.pdf' },
      ]),
    );
    await setup();

    fixture.detectChanges();

    expect(mocks.getSoftware).toHaveBeenCalledWith('sw-1');
    expect(mocks.listInstances).toHaveBeenCalledWith('sw-1');
    expect(mocks.getTemplate).toHaveBeenCalledWith('tpl-1');
    expect(mocks.templateVersions).toHaveBeenCalledWith('tpl-1');
    expect(mocks.listResponses).toHaveBeenCalledWith('inst-1');
    expect(mocks.getScore).toHaveBeenCalledWith('inst-1');
    expect(component.loading()).toBe(false);
    expect(component.error()).toBeNull();
    expect(component.rows()).toHaveLength(10);
    expect(component.templateTitle()).toBe('قالب جامع ارزیابی');
    expect(component.templateVersion()).toBe(2);
    expect(component.categories()).toEqual(categories);
    expect(component.score()).toEqual(score);
    expect(component.software()).toEqual(software);
    expect(component.responseFor('q-1')?.id).toBe('resp-1');
    expect(component.responseFor('missing')).toBeUndefined();
    expect(component.evidenceFor('q-1').map((item) => item.id)).toEqual(['ev-1', 'ev-2']);
    expect(component.evidenceFor('q-2')).toEqual([]);
    expect(component.evidenceFor('missing')).toEqual([]);
    expect(component.answerType(categories[0].questions[0])).toBe('boolean');
    expect(component.optionLabel({ optionText: 'بالا', score: 5 })).toBe('بالا — امتیاز 5');
    expect(component.optionLabel({ optionText: 'بدون امتیاز', score: null })).toBe('بدون امتیاز');
    expect(component.optionLabel({ optionText: 'بدون امتیاز' })).toBe('بدون امتیاز');
    expect(component.formatScore(null)).toBe('—');
    expect(component.formatScore(undefined)).toBe('—');
    expect(component.formatScore(12.345)).toBe('12.3');
    expect(component.scoreWidth(50)).toBe('50%');
    expect(component.scoreWidth(-10)).toBe('0%');
    expect(component.scoreWidth(150)).toBe('100%');
    expect(component.scoreWidth(Number.NaN)).toBe('0%');
    expect(component.scoreWidth(null)).toBe('0%');
    expect(component.canEdit()).toBe(true);

    const content = text();
    expect(content).toContain('سامانه جامع مالی');
    expect(content).toContain('قالب جامع ارزیابی');
    expect(content).toContain('مستندات و الزامات');
    expect(content).toContain('توضیح دسته اول');
    expect(content).toContain('دسته دوم');
    expect(content).toContain('آیا مستندات تحلیل موجود است؟');
    expect(content).toContain('معیار پذیرش:');
    expect(content).toContain('سطح بلوغ معماری');
    expect(content).toContain('بالا — امتیاز 5');
    expect(content).toContain('توضیح متنی');
    expect(content).toContain('این سؤال به پاسخ سؤال دیگری وابسته است.');
    expect(content).toContain('تعداد کاربران');
    expect(content).toContain('امتیاز دستی');
    expect(content).toContain('تاریخ بازبینی');
    expect(content).toContain('پیوند مخزن');
    expect(content).toContain('جدول نقش‌ها');
    expect(content).toContain('نام کوتاه');
    expect(content).toContain('سؤال بدون وزن');
    expect(content).toContain('وزن: 1');
    expect(content).toContain('87.5');
    expect(content).toContain('evidence.pdf');
    expect(content).toContain('شاهد اصلی');
    expect(content).toContain('second.pdf');
    expect(content).toContain('دانلود شاهد');
    expect(content).toContain('بارگذاری شاهد');
    expect(content).toContain('ذخیره همه پاسخ‌های واردشده');
  });

  it('shows a loading indicator while template data is pending', async () => {
    const pending = new Subject<ChecklistResponse[]>();
    await setup({ listResponses: vi.fn().mockReturnValue(pending) });

    fixture.detectChanges();

    expect(component.loading()).toBe(true);
    expect(text()).toContain('در حال بارگذاری ساختار پویا و پاسخ‌های چک‌لیست...');

    pending.next(responses);
    pending.complete();

    expect(component.loading()).toBe(false);
  });

  it('uses the active version categories and version number when templateVersionId does not match', async () => {
    const activeVersion: ChecklistTemplateVersion = {
      id: 'ver-active',
      templateId: 'tpl-1',
      versionNumber: 7,
      description: null,
      isActive: true,
      categories,
    };
    await setup({
      versions: [
        { id: 'ver-old', templateId: 'tpl-1', versionNumber: 1, description: null, isActive: false, categories: [] },
        activeVersion,
      ],
      detail: { ...detail, categories: [] },
    });

    fixture.detectChanges();

    expect(component.templateVersion()).toBe(7);
    expect(component.categories()).toEqual(categories);
  });

  it('falls back to the first version when no active version exists', async () => {
    await setup({
      versions: [
        { id: 'ver-old', templateId: 'tpl-1', versionNumber: 1, description: null, isActive: false, categories: [] },
      ],
    });

    fixture.detectChanges();

    expect(component.templateVersion()).toBe(1);
    expect(component.categories()).toEqual([]);
    expect(component.rows()).toHaveLength(0);
    expect(text()).toContain('این قالب سؤالی ندارد');
  });

  it('uses template detail categories and version number when versions and instance omit them', async () => {
    await setup({
      versions: [],
      instanceList: [{ ...instance, versionNumber: null, templateVersionId: null }],
      detail: { ...detail, versionNumber: 5 },
      responses: [],
    });

    fixture.detectChanges();

    expect(component.templateVersion()).toBe(5);
    expect(component.categories()).toEqual(detail.categories);
    expect(component.rows()).toHaveLength(10);
  });

  it('reports errors when software lookup fails', async () => {
    await setup({ getSoftware: vi.fn().mockReturnValue(throwError(() => new Error('نرم‌افزار یافت نشد'))) });

    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('نرم‌افزار یافت نشد');
  });

  it('reports errors when instance lookup fails', async () => {
    await setup({ listInstances: vi.fn().mockReturnValue(throwError(() => new Error('نمونه‌ها ناموفق'))) });

    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('نمونه‌ها ناموفق');
  });

  it('reports an error when the requested instance does not exist', async () => {
    await setup({ instanceList: [] });

    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('نمونه چک‌لیست مورد نظر یافت نشد.');
  });

  it('reports an error when the instance has no template id', async () => {
    await setup({ instanceList: [{ ...instance, templateId: null }] });

    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('قالب مربوط به این نمونه چک‌لیست مشخص نیست.');
  });

  it('reports errors when template data cannot be loaded', async () => {
    await setup({ getTemplate: vi.fn().mockReturnValue(throwError(() => new Error('قالب ناموفق'))) });

    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('قالب ناموفق');
  });

  it('tolerates score lookup failures during initial load', async () => {
    await setup({ getScore: vi.fn().mockReturnValue(throwError(() => new Error('score failed'))) });

    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.score()).toBeNull();
    expect(component.rows()).toHaveLength(10);
  });

  it('syncs automatic scores for boolean, choice, numeric, and manual answer types', async () => {
    await setup();
    fixture.detectChanges();

    expect(() => component.syncScore(-1)).not.toThrow();
    expect(() => component.syncScore(99)).not.toThrow();

    const booleanGroup = component.rowGroup(0);
    booleanGroup.patchValue({ answerText: 'بله', status: 'تکمیل نشده' });
    component.syncScore(0);
    expect(booleanGroup.get('status')?.value).toBe('تکمیل شده');
    expect(booleanGroup.get('score')?.value).toBe(100);

    booleanGroup.patchValue({ answerText: 'خیر', status: 'تأیید شده' });
    component.syncScore(0);
    expect(booleanGroup.get('status')?.value).toBe('تأیید شده');
    expect(booleanGroup.get('score')?.value).toBe(0);

    booleanGroup.patchValue({ answerText: '', status: 'تکمیل نشده' });
    component.syncScore(0);
    expect(booleanGroup.get('status')?.value).toBe('تکمیل نشده');
    expect(booleanGroup.get('score')?.value).toBeNull();

    const choiceGroup = component.rowGroup(1);
    choiceGroup.patchValue({ answerText: 'بالا' });
    component.syncScore(1);
    expect(choiceGroup.get('score')?.value).toBe(5);

    const numberGroup = component.rowGroup(3);
    numberGroup.patchValue({ answerText: '42' });
    component.syncScore(3);
    expect(numberGroup.get('score')?.value).toBe(42);

    const manualGroup = component.rowGroup(2);
    manualGroup.patchValue({ answerText: 'توضیح', score: 77 });
    component.syncScore(2);
    expect(manualGroup.get('score')?.value).toBe(77);
  });

  it('ignores saveRow, saveAll, and evidence upload for read-only users', async () => {
    await setup({ canEdit: false });
    fixture.detectChanges();

    component.saveRow(0);
    component.saveAll();
    component.uploadEvidence(0, fileInput(new File(['x'], 'a.pdf')), descriptionInput());

    expect(mocks.upsertResponse).not.toHaveBeenCalled();
    expect(mocks.uploadEvidence).not.toHaveBeenCalled();
  });

  it('validates required answers and score bounds before saving a row', async () => {
    await setup();
    fixture.detectChanges();

    const requiredGroup = component.rowGroup(0);
    requiredGroup.patchValue({ answerText: '', status: 'تکمیل شده', score: null });
    component.saveRow(0);
    expect(mocks.upsertResponse).not.toHaveBeenCalled();
    expect(component.rowErrors()['q-1']).toContain('این سؤال اجباری است');
    fixture.detectChanges();
    expect(text()).toContain('این سؤال اجباری است');

    requiredGroup.patchValue({ answerText: 'بله', status: 'تکمیل شده', score: 150 });
    component.saveRow(0);
    expect(mocks.upsertResponse).not.toHaveBeenCalled();
    expect(component.rowErrors()['q-1']).toBe('مقدار امتیاز باید عددی بین ۰ تا ۱۰۰ باشد.');

    component.saveRow(-1);
    expect(mocks.upsertResponse).not.toHaveBeenCalled();
  });

  it('allows required rows to be completed with an existing evidence file', async () => {
    await setup({
      responses: [
        {
          ...responses[0],
          answerText: null,
          status: 'تکمیل شده',
          score: 100,
          answerFile: 'existing.pdf',
        },
      ],
    });
    fixture.detectChanges();
    const group = component.rowGroup(0);
    group.patchValue({ answerText: '', status: 'تأیید شده', score: 100 });

    component.saveRow(0);

    expect(mocks.upsertResponse).toHaveBeenCalledWith('inst-1', {
      questionId: 'q-1',
      answerText: null,
      answerFile: 'existing.pdf',
      status: 'تأیید شده',
      score: 100,
    });
  });

  it('saves a valid row, applies the saved response, and refreshes metadata', async () => {
    const refreshedScore: ChecklistScore = { ...score, overallScore: 95 };
    const refreshedInstance: ChecklistInstance = { ...instance, totalScore: 95, status: 'تکمیل شده' };
    await setup();
    mocks.getScore
      .mockReturnValueOnce(of(score))
      .mockReturnValue(of(refreshedScore));
    mocks.listInstances
      .mockReturnValueOnce(of([instance]))
      .mockReturnValue(of([refreshedInstance]));
    fixture.detectChanges();

    const group = component.rowGroup(3);
    group.patchValue({ answerText: ' 120 ', status: 'تکمیل شده', score: 60 });

    component.saveRow(3);

    expect(mocks.upsertResponse).toHaveBeenCalledWith('inst-1', {
      questionId: 'q-4',
      answerText: '120',
      answerFile: null,
      status: 'تکمیل شده',
      score: 60,
    });
    expect(component.savingQuestionId()).toBeNull();
    expect(component.responseFor('q-4')?.answerText).toBe('120');
    expect(component.rowGroup(3).get('answerText')?.value).toBe('120');
    expect(mocks.success).toHaveBeenCalledWith('پاسخ سؤال ذخیره شد.');
    expect(mocks.getScore).toHaveBeenCalledTimes(2);
    expect(mocks.listInstances).toHaveBeenCalledTimes(2);
    expect(component.score()).toEqual(refreshedScore);
    expect(component.instance()).toEqual(refreshedInstance);
  });

  it('normalizes empty answers and non-numeric scores when saving a row', async () => {
    await setup();
    fixture.detectChanges();
    const group = component.rowGroup(4);
    group.patchValue({ answerText: 'not a number', status: 'در حال تکمیل', score: null });

    component.saveRow(4);

    expect(mocks.upsertResponse).toHaveBeenCalledWith('inst-1', {
      questionId: 'q-5',
      answerText: 'not a number',
      answerFile: null,
      status: 'در حال تکمیل',
      score: null,
    });

    group.patchValue({ answerText: '   ', status: 'تکمیل نشده', score: 25 });
    component.saveRow(4);

    expect(mocks.upsertResponse).toHaveBeenLastCalledWith('inst-1', {
      questionId: 'q-5',
      answerText: null,
      answerFile: null,
      status: 'تکمیل نشده',
      score: 25,
    });
  });

  it('stores row-level errors when saving a row fails', async () => {
    await setup({
      upsertResponse: vi.fn().mockReturnValue(throwError(() => new Error('ذخیره ناموفق'))),
    });
    fixture.detectChanges();
    component.rowGroup(3).patchValue({ answerText: '10', status: 'تکمیل شده', score: 10 });

    component.saveRow(3);

    expect(component.savingQuestionId()).toBeNull();
    expect(component.rowErrors()['q-4']).toBe('ذخیره ناموفق');
  });

  it('skips saveAll while a save-all is already running', async () => {
    await setup();
    fixture.detectChanges();

    component.savingAll.set(true);
    component.saveAll();
    expect(mocks.upsertResponse).not.toHaveBeenCalled();
  });

  it('informs the user when saveAll has no entered responses', async () => {
    await setup({ responses: [] });
    fixture.detectChanges();

    component.saveAll();

    expect(mocks.info).toHaveBeenCalledWith('پاسخی برای ذخیره وارد نشده است.');
    expect(mocks.upsertResponse).not.toHaveBeenCalled();
  });

  it('blocks saveAll when any entered response has a validation error', async () => {
    await setup({ responses: [] });
    fixture.detectChanges();
    component.rowGroup(0).patchValue({ answerText: '', status: 'تکمیل شده' });
    component.rowGroup(3).patchValue({ answerText: '5', status: 'تکمیل شده', score: 5 });

    component.saveAll();

    expect(mocks.error).toHaveBeenCalledWith(
      'برخی پاسخ‌ها ناقص هستند؛ خطاهای مشخص‌شده را برطرف کنید.',
    );
    expect(mocks.upsertResponse).not.toHaveBeenCalled();
    expect(component.savingAll()).toBe(false);
  });

  it('saves all entered and existing responses sequentially and refreshes metadata', async () => {
    await setup();
    fixture.detectChanges();
    component.rowGroup(3).patchValue({ answerText: '42', status: 'تکمیل شده', score: 42 });

    component.saveAll();

    expect(mocks.upsertResponse).toHaveBeenCalledTimes(3);
    expect(mocks.success).toHaveBeenCalledWith('3 پاسخ با موفقیت ذخیره شد.');
    expect(component.savingAll()).toBe(false);
    expect(mocks.getScore).toHaveBeenCalledTimes(2);
    expect(mocks.listInstances).toHaveBeenCalledTimes(2);
  });

  it('stops saveAll on failure, sets the row error, and refreshes metadata', async () => {
    let calls = 0;
    const upsert = vi.fn().mockImplementation((_instanceId: string, request: Record<string, unknown>) => {
      calls += 1;
      if (calls === 2) {
        return throwError(() => new Error('ذخیره دوم ناموفق'));
      }
      return of({ id: `resp-${String(request['questionId'])}`, instanceId: 'inst-1', ...request });
    });
    await setup({ upsertResponse: upsert });
    fixture.detectChanges();
    component.rowGroup(3).patchValue({ answerText: '42', status: 'تکمیل شده', score: 42 });

    component.saveAll();

    expect(calls).toBe(3);
    expect(component.savingAll()).toBe(false);
    expect(component.rowErrors()['q-2']).toBe('ذخیره دوم ناموفق');
    expect(mocks.getScore).toHaveBeenCalledTimes(2);
    expect(mocks.listInstances).toHaveBeenCalledTimes(2);
  });

  it('ignores metadata refresh failures after saving', async () => {
    await setup();
    mocks.getScore.mockReturnValueOnce(of(score)).mockReturnValueOnce(throwError(() => new Error('score')));
    mocks.listInstances
      .mockReturnValueOnce(of([instance]))
      .mockReturnValueOnce(throwError(() => new Error('instances')));
    fixture.detectChanges();
    component.rowGroup(3).patchValue({ answerText: '42', status: 'تکمیل شده', score: 42 });

    component.saveRow(3);

    expect(component.score()).toEqual(score);
    expect(component.instance()).toEqual(instance);
  });

  it('validates evidence uploads: saved response, file, extension, and size', async () => {
    await setup();
    fixture.detectChanges();
    const index = 0;

    component.uploadEvidence(2, fileInput(new File(['x'], 'a.pdf')), descriptionInput());
    expect(component.rowErrors()['q-3']).toBe('برای بارگذاری شاهد، ابتدا پاسخ سؤال را ذخیره کنید.');

    component.uploadEvidence(index, fileInput(), descriptionInput());
    expect(component.rowErrors()['q-1']).toBe('انتخاب فایل شاهد الزامی است.');

    component.uploadEvidence(index, fileInput(new File(['x'], 'noext')), descriptionInput());
    expect(component.rowErrors()['q-1']).toContain('پسوند فایل مجاز نیست');

    const huge = new File(['x'], 'huge.exe');
    component.uploadEvidence(index, fileInput(huge), descriptionInput());
    expect(component.rowErrors()['q-1']).toContain('پسوند فایل مجاز نیست');

    const largePdf = new File(['x'], 'large.pdf');
    Object.defineProperty(largePdf, 'size', { value: 101 * 1024 * 1024 });
    component.uploadEvidence(index, fileInput(largePdf), descriptionInput());
    expect(component.rowErrors()['q-1']).toBe('حجم فایل بیشتر از 100 مگابایت است.');
    expect(mocks.uploadEvidence).not.toHaveBeenCalled();
  });

  it('uploads evidence, stores it in sessionStorage, updates the response, and resets inputs', async () => {
    await setup();
    fixture.detectChanges();
    const file = new File(['pdf'], 'proof.PDF', { type: 'application/pdf' });
    const input = fileInput(file);
    const desc = descriptionInput('  توضیح شاهد  ');

    component.uploadEvidence(0, input, desc);

    expect(mocks.uploadEvidence).toHaveBeenCalledWith('resp-1', file, 'توضیح شاهد');
    expect(component.uploadingQuestionId()).toBeNull();
    expect(component.evidenceFor('q-1').map((item) => item.id)).toEqual(['ev-1']);
    expect(component.responseFor('q-1')?.answerFile).toBe('evidence.pdf');
    expect(input.value).toBe('');
    expect(desc.value).toBe('');
    expect(mocks.success).toHaveBeenCalledWith('فایل شاهد با موفقیت بارگذاری شد.');
    expect(sessionStorage.getItem('softwareprofile.evidence.resp-1')).toContain('"id":"ev-1"');

    const secondInput = fileInput(new File(['pdf'], 'second.pdf'));
    mocks.uploadEvidence.mockReturnValue(
      of({ ...evidence, id: 'ev-2', responseId: 'resp-1', fileName: 'second.pdf', description: null }),
    );
    component.uploadEvidence(0, secondInput, descriptionInput('   '));

    expect(mocks.uploadEvidence).toHaveBeenLastCalledWith('resp-1', expect.any(File), null);
    expect(component.evidenceFor('q-1').map((item) => item.id)).toEqual(['ev-2', 'ev-1']);
  });

  it('stores row errors when evidence upload fails', async () => {
    await setup({
      uploadEvidence: vi.fn().mockReturnValue(throwError(() => new Error('بارگذاری شاهد ناموفق'))),
    });
    fixture.detectChanges();

    component.uploadEvidence(0, fileInput(new File(['x'], 'a.pdf')), descriptionInput());

    expect(component.uploadingQuestionId()).toBeNull();
    expect(component.rowErrors()['q-1']).toBe('بارگذاری شاهد ناموفق');
  });

  it('downloads evidence and notifies on download failure', async () => {
    await setup();
    fixture.detectChanges();

    component.downloadEvidence(evidence);

    expect(mocks.downloadEvidence).toHaveBeenCalledWith('ev-1');
    expect(component.downloadingEvidenceId()).toBeNull();
    expect(URL.createObjectURL).toHaveBeenCalled();

    mocks.downloadEvidence.mockReturnValue(throwError(() => new Error('دانلود شاهد ناموفق')));
    component.downloadEvidence(evidence);

    expect(component.downloadingEvidenceId()).toBeNull();
    expect(mocks.error).toHaveBeenCalledWith('دانلود شاهد ناموفق');
  });

  it('handles invalid, non-array, and unavailable sessionStorage evidence', async () => {
    sessionStorage.setItem('softwareprofile.evidence.resp-1', '{invalid json');
    sessionStorage.setItem('softwareprofile.evidence.resp-2', JSON.stringify({ not: 'an array' }));
    await setup();
    fixture.detectChanges();

    expect(component.evidenceFor('q-1')).toEqual([]);
    expect(component.evidenceFor('q-2')).toEqual([]);

    const setItemSpy = vi.spyOn(Storage.prototype, 'setItem').mockImplementation(() => {
      throw new Error('storage unavailable');
    });
    component.uploadEvidence(0, fileInput(new File(['x'], 'a.pdf')), descriptionInput());
    expect(setItemSpy).toHaveBeenCalled();
    expect(component.evidenceFor('q-1')).toHaveLength(1);

    const getItemSpy = vi.spyOn(Storage.prototype, 'getItem').mockImplementation(() => {
      throw new Error('storage unavailable');
    });
    await setup();
    fixture.detectChanges();
    expect(getItemSpy).toHaveBeenCalled();
    expect(component.evidenceFor('q-1')).toEqual([]);
  });

  it('shows read-only hints and hides edit controls for users without edit roles', async () => {
    await setup({ canEdit: false });
    fixture.detectChanges();

    expect(component.canEdit()).toBe(false);
    const content = text();
    expect(content).toContain('دسترسی فقط‌خواندنی');
    expect(content).not.toContain('ذخیره همه پاسخ‌های واردشده');
    expect(content).not.toContain('ذخیره پاسخ');
    expect(content).not.toContain('بارگذاری شاهد');
  });

  it('renders the saved response evidence box with upload controls for editable users', async () => {
    sessionStorage.setItem(
      'softwareprofile.evidence.resp-1',
      JSON.stringify([{ id: 'ev-9', responseId: 'resp-1', fileName: 'saved.pdf' }]),
    );
    await setup();
    fixture.detectChanges();

    const content = text();
    expect(content).toContain('آخرین فایل شاهد: evidence.pdf');
    expect(content).toContain('saved.pdf');
    expect(content).toContain('شواهد و مستندات پیوست');
    expect(content).toContain('فایل شاهد');
  });

  it('renders the empty evidence session message when no evidence is stored', async () => {
    await setup();
    fixture.detectChanges();

    expect(text()).toContain('شاهدی در این نشست ثبت نشده است.');
  });

  it('shows the question-less template state and score placeholders without scores', async () => {
    await setup({
      detail: { ...detail, categories: [], title: '', versionNumber: 1 },
      versions: [],
      instanceList: [{ ...instance, templateVersionId: null, versionNumber: null, status: null, totalScore: null, assessedBy: null, assessedDate: null }],
      score: null,
      responses: [],
    });
    fixture.detectChanges();

    expect(component.templateTitle()).toBe('');
    expect(component.score()).toBeNull();
    expect(component.formatScore(undefined)).toBe('—');
    expect(text()).toContain('این قالب سؤالی ندارد');
    expect(text()).toContain('نسخه 1');
  });
});
