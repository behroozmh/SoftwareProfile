import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ChecklistTemplateSummary } from '../../core/models/checklist.model';
import { AuthService } from '../../core/services/auth.service';
import { ChecklistService } from '../../core/services/checklist.service';
import { ChecklistTemplateListPage } from './template-list.page';

const templates: ChecklistTemplateSummary[] = [
  {
    id: 'tpl-1',
    title: 'قالب جامع ارزیابی شناسنامه نرم‌افزار',
    description: 'توضیح قالب',
    version: 2,
    isActive: true,
    createdDate: '2026-01-01T10:00:00',
  },
  {
    id: 'tpl-2',
    title: 'قالب ارزیابی امنیت',
    description: null,
    version: null,
    isActive: false,
    createdDate: '2026-02-01T10:00:00',
  },
];

describe('ChecklistTemplateListPage', () => {
  let fixture: ComponentFixture<ChecklistTemplateListPage>;
  let listTemplatesMock: ReturnType<typeof vi.fn>;
  let hasAnyRoleMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    listTemplatesMock = vi.fn().mockReturnValue(
      of({
        items: templates,
        pagination: { page: 0, size: 10, totalElements: 2, totalPages: 2 },
      }),
    );
    hasAnyRoleMock = vi.fn().mockReturnValue(true);
    await TestBed.configureTestingModule({
      imports: [ChecklistTemplateListPage],
      providers: [
        provideRouter([]),
        { provide: ChecklistService, useValue: { listTemplates: listTemplatesMock } },
        { provide: AuthService, useValue: { hasAnyRole: hasAnyRoleMock } },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(ChecklistTemplateListPage);
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('loads and renders template rows including active and inactive badges', () => {
    fixture.detectChanges();

    expect(listTemplatesMock).toHaveBeenCalledWith(0, 10);
    expect(fixture.componentInstance.loading()).toBe(false);
    expect(text()).toContain('قالب جامع ارزیابی شناسنامه نرم‌افزار');
    expect(text()).toContain('قالب ارزیابی امنیت');
    expect(text()).toContain('فعال');
    expect(text()).toContain('غیرفعال');
    expect(text()).toContain('ایجاد قالب');
  });

  it('hides the create action when the user cannot manage templates', () => {
    hasAnyRoleMock.mockReturnValue(false);

    fixture.detectChanges();

    expect(fixture.componentInstance.canManage()).toBe(false);
    expect(text()).not.toContain('ایجاد قالب');
  });

  it('loads the requested page when pagination changes', () => {
    fixture.detectChanges();

    fixture.componentInstance.onPageChange(1);

    expect(listTemplatesMock).toHaveBeenLastCalledWith(1, 10);
  });

  it('shows the empty state when no templates exist', () => {
    listTemplatesMock.mockReturnValue(
      of({ items: [], pagination: { page: 0, size: 10, totalElements: 0, totalPages: 0 } }),
    );

    fixture.detectChanges();

    expect(text()).toContain('قالب چک‌لیستی وجود ندارد');
  });

  it('shows an error when loading templates fails', () => {
    listTemplatesMock.mockReturnValue(throwError(() => new Error('خطای قالب‌ها')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('خطای قالب‌ها');
    expect(text()).toContain('خطای قالب‌ها');
  });
});
