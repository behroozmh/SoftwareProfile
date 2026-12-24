import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ChecklistService } from '../../core/services/checklist.service';
import { NotificationService } from '../../core/services/notification.service';
import { ChecklistTemplateBuilderPage } from './template-builder.page';

describe('ChecklistTemplateBuilderPage', () => {
  let fixture: ComponentFixture<ChecklistTemplateBuilderPage>;
  let createTemplateMock: ReturnType<typeof vi.fn>;
  let successMock: ReturnType<typeof vi.fn>;
  let navigateSpy: ReturnType<typeof vi.spyOn>;

  beforeEach(async () => {
    createTemplateMock = vi.fn().mockReturnValue(of({ id: 'tpl-new', title: 'قالب جدید' }));
    successMock = vi.fn();
    await TestBed.configureTestingModule({
      imports: [ChecklistTemplateBuilderPage],
      providers: [
        provideRouter([]),
        { provide: ChecklistService, useValue: { createTemplate: createTemplateMock } },
        { provide: NotificationService, useValue: { success: successMock } },
      ],
    }).compileComponents();
    navigateSpy = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture = TestBed.createComponent(ChecklistTemplateBuilderPage);
  });

  it('creates an initial category on init when the form has none', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    expect(component.categories.length).toBe(1);
    expect(component.titleControl).toBe(component.form.controls.title);
    expect(component.categoryGroup(0)).toBeTruthy();
    expect(component.questionsArray(0).length).toBe(0);
  });

  it('adds and removes categories', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.addCategory();
    expect(component.categories.length).toBe(2);
    component.removeCategory(1);
    expect(component.categories.length).toBe(1);
  });

  it('manages questions and choice options on a category', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.addQuestion(0);
    component.addQuestion(0);
    expect(component.questionsArray(0).length).toBe(2);
    const group = component.questionGroup(0, 0);
    expect(group.get('answerType')?.value).toBe('boolean');

    component.onAnswerTypeChange(0, 0);
    expect(component.optionsArray(0, 0).length).toBe(0);

    group.get('answerType')?.setValue('choice');
    component.onAnswerTypeChange(0, 0);
    expect(component.optionsArray(0, 0).length).toBe(2);
    expect(component.optionsArray(0, 0).at(0).get('score')?.value).toBe(0);

    component.onAnswerTypeChange(0, 0);
    expect(component.optionsArray(0, 0).length).toBe(2);

    component.addOption(0, 0);
    expect(component.optionsArray(0, 0).length).toBe(3);
    component.removeOption(0, 0, 2);
    expect(component.optionsArray(0, 0).length).toBe(2);

    component.removeQuestion(0, 1);
    expect(component.questionsArray(0).length).toBe(1);
  });

  it('rejects an invalid form on submit', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;

    component.submit();

    expect(createTemplateMock).not.toHaveBeenCalled();
    expect(component.error()).toBe('لطفاً خطاهای اعتبارسنجی فرم قالب را برطرف کنید.');
    expect(component.form.controls.title.touched).toBe(true);
  });

  it('requires at least one category when the form is otherwise valid', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.title.setValue('قالب بدون دسته');
    component.removeCategory(0);

    component.submit();

    expect(createTemplateMock).not.toHaveBeenCalled();
    expect(component.error()).toBe('حداقل یک دسته‌بندی برای قالب تعریف کنید.');
  });

  it('requires at least one option for choice questions', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.title.setValue('قالب');
    component.categoryGroup(0).get('title')?.setValue('دسته اول');
    component.addQuestion(0);
    const question = component.questionGroup(0, 0);
    question.get('questionText')?.setValue('سؤال انتخابی');
    question.get('answerType')?.setValue('choice');

    component.submit();

    expect(createTemplateMock).not.toHaveBeenCalled();
    expect(component.error()).toContain('از نوع انتخابی است و حداقل یک گزینه نیاز دارد.');
  });

  it('creates a template with normalized categories, questions, and options', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.title.setValue('  قالب ارزیابی  ');
    component.form.controls.description.setValue('  توضیح قالب  ');
    const category = component.categoryGroup(0);
    category.get('code')?.setValue('  SEC  ');
    category.get('title')?.setValue('  امنیت  ');
    category.get('description')?.setValue('  ');

    component.addQuestion(0);
    const booleanQuestion = component.questionGroup(0, 0);
    booleanQuestion.get('questionText')?.setValue('  آیا رمزنگاری فعال است؟  ');
    booleanQuestion.get('acceptanceCriteria')?.setValue('  TLS فعال  ');
    booleanQuestion.get('responsibleRole')?.setValue('  SECURITY_EXPERT  ');

    component.addQuestion(0);
    const choiceQuestion = component.questionGroup(0, 1);
    choiceQuestion.get('questionText')?.setValue('  سطح بلوغ  ');
    choiceQuestion.get('answerType')?.setValue('choice');
    component.addOption(0, 1);
    component.optionsArray(0, 1).at(0).get('optionText')?.setValue('  بالا  ');
    component.optionsArray(0, 1).at(0).get('score')?.setValue(5);

    component.submit();

    expect(createTemplateMock).toHaveBeenCalledWith({
      title: 'قالب ارزیابی',
      description: 'توضیح قالب',
      categories: [
        {
          code: 'SEC',
          title: 'امنیت',
          description: null,
          displayOrder: 0,
          questions: [
            {
              questionText: 'آیا رمزنگاری فعال است؟',
              answerType: 'boolean',
              isRequired: true,
              weight: 1,
              acceptanceCriteria: 'TLS فعال',
              responsibleRole: 'SECURITY_EXPERT',
              displayOrder: 0,
              options: [],
            },
            {
              questionText: 'سطح بلوغ',
              answerType: 'choice',
              isRequired: true,
              weight: 1,
              acceptanceCriteria: null,
              responsibleRole: null,
              displayOrder: 1,
              options: [{ optionText: 'بالا', score: 5, displayOrder: 0 }],
            },
          ],
        },
      ],
    });
    expect(component.submitting()).toBe(false);
    expect(successMock).toHaveBeenCalledWith('قالب چک‌لیست با موفقیت ایجاد شد.');
    expect(navigateSpy).toHaveBeenCalledWith(['/checklist/templates', 'tpl-new']);
  });

  it('uses null for empty optional template and category fields', () => {
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.title.setValue('قالب ساده');
    component.categoryGroup(0).get('title')?.setValue('دسته ساده');

    component.submit();

    const request = createTemplateMock.mock.calls[0][0];
    expect(request.description).toBeNull();
    expect(request.categories[0].code).toBeNull();
    expect(request.categories[0].description).toBeNull();
    expect(request.categories[0].questions).toEqual([]);
  });

  it('shows an error when template creation fails', () => {
    createTemplateMock.mockReturnValue(throwError(() => new Error('ایجاد قالب ناموفق')));
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.form.controls.title.setValue('قالب');
    component.categoryGroup(0).get('title')?.setValue('دسته');

    component.submit();

    expect(component.submitting()).toBe(false);
    expect(component.error()).toBe('ایجاد قالب ناموفق');
  });
});
