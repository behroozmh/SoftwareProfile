import { Component, OnInit, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import {
  ANSWER_TYPES,
  ChecklistTemplateRequest,
} from '../../core/models/checklist.model';
import { APP_ROLES, ROLE_LABELS } from '../../core/models/identity.model';
import { ChecklistService } from '../../core/services/checklist.service';
import { NotificationService } from '../../core/services/notification.service';
import { firstApiError } from '../../core/utils/http-error.util';
import { trimmedRequired } from '../../shared/validators/form-validators';

interface QuestionDraftValue {
  questionText: string;
  answerType: string;
  isRequired: boolean;
  weight: number | null;
  acceptanceCriteria: string;
  responsibleRole: string;
  options: { optionText: string; score: number | null }[];
}

interface CategoryDraftValue {
  code: string;
  title: string;
  description: string;
  questions: QuestionDraftValue[];
}

interface TemplateDraftValue {
  title: string;
  description: string;
  categories: CategoryDraftValue[];
}

@Component({
  selector: 'app-checklist-template-builder-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './template-builder.page.html',
})
export class ChecklistTemplateBuilderPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly checklistService = inject(ChecklistService);
  private readonly notifications = inject(NotificationService);
  private readonly router = inject(Router);

  readonly answerTypes = ANSWER_TYPES;
  readonly roles = APP_ROLES;
  readonly roleLabels = ROLE_LABELS;
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.group({
    title: ['', [trimmedRequired, Validators.maxLength(200)]],
    description: [''],
    categories: this.fb.array([]),
  });

  ngOnInit(): void {
    if (this.categories.length === 0) {
      this.addCategory();
    }
  }

  get categories(): FormArray {
    return this.form.controls.categories as FormArray;
  }

  get titleControl() {
    return this.form.controls.title;
  }

  addCategory(): void {
    this.categories.push(
      this.fb.group({
        code: [''],
        title: ['', [trimmedRequired, Validators.maxLength(200)]],
        description: [''],
        questions: this.fb.array([]),
      }),
    );
  }

  removeCategory(index: number): void {
    this.categories.removeAt(index);
  }

  categoryGroup(index: number): FormGroup {
    return this.categories.at(index) as FormGroup;
  }

  questionsArray(categoryIndex: number): FormArray {
    return this.categoryGroup(categoryIndex).get('questions') as FormArray;
  }

  questionGroup(categoryIndex: number, questionIndex: number): FormGroup {
    return this.questionsArray(categoryIndex).at(questionIndex) as FormGroup;
  }

  optionsArray(categoryIndex: number, questionIndex: number): FormArray {
    return this.questionGroup(categoryIndex, questionIndex).get('options') as FormArray;
  }

  addQuestion(categoryIndex: number): void {
    this.questionsArray(categoryIndex).push(
      this.fb.group({
        questionText: ['', trimmedRequired],
        answerType: ['boolean', Validators.required],
        isRequired: [true],
        weight: [1, [Validators.required, Validators.min(0)]],
        acceptanceCriteria: [''],
        responsibleRole: [''],
        options: this.fb.array([]),
      }),
    );
  }

  removeQuestion(categoryIndex: number, questionIndex: number): void {
    this.questionsArray(categoryIndex).removeAt(questionIndex);
  }

  onAnswerTypeChange(categoryIndex: number, questionIndex: number): void {
    const group = this.questionGroup(categoryIndex, questionIndex);
    if (group.get('answerType')?.value === 'choice' && this.optionsArray(categoryIndex, questionIndex).length === 0) {
      this.addOption(categoryIndex, questionIndex);
      this.addOption(categoryIndex, questionIndex);
    }
  }

  addOption(categoryIndex: number, questionIndex: number): void {
    this.optionsArray(categoryIndex, questionIndex).push(
      this.fb.group({
        optionText: ['', trimmedRequired],
        score: [0, [Validators.required, Validators.min(0)]],
      }),
    );
  }

  removeOption(categoryIndex: number, questionIndex: number, optionIndex: number): void {
    this.optionsArray(categoryIndex, questionIndex).removeAt(optionIndex);
  }

  submit(): void {
    this.form.markAllAsTouched();
    this.error.set(null);

    if (this.form.invalid) {
      this.error.set('لطفاً خطاهای اعتبارسنجی فرم قالب را برطرف کنید.');
      return;
    }
    if (this.categories.length === 0) {
      this.error.set('حداقل یک دسته‌بندی برای قالب تعریف کنید.');
      return;
    }

    const raw = this.form.getRawValue() as unknown as TemplateDraftValue;
    for (const [categoryIndex, category] of raw.categories.entries()) {
      for (const [questionIndex, question] of (category.questions ?? []).entries()) {
        if (question.answerType === 'choice') {
          const validOptions = (question.options ?? []).filter((option) => option.optionText.trim().length > 0);
          if (validOptions.length === 0) {
            this.error.set(
              `سؤال ${questionIndex + 1} در دسته «${category.title || categoryIndex + 1}» از نوع انتخابی است و حداقل یک گزینه نیاز دارد.`,
            );
            return;
          }
        }
      }
    }

    const request: ChecklistTemplateRequest = {
      title: raw.title.trim(),
      description: raw.description.trim() || null,
      categories: raw.categories.map((category, categoryIndex) => ({
        code: category.code.trim() || null,
        title: category.title.trim(),
        description: category.description.trim() || null,
        displayOrder: categoryIndex,
        questions: (category.questions ?? []).map((question, questionIndex) => ({
          questionText: question.questionText.trim(),
          answerType: question.answerType,
          isRequired: Boolean(question.isRequired),
          weight: question.weight === null || question.weight === undefined ? 1 : Number(question.weight),
          acceptanceCriteria: question.acceptanceCriteria.trim() || null,
          responsibleRole: question.responsibleRole.trim() || null,
          displayOrder: questionIndex,
          options:
            question.answerType === 'choice'
              ? (question.options ?? [])
                  .filter((option) => option.optionText.trim().length > 0)
                  .map((option, optionIndex) => ({
                    optionText: option.optionText.trim(),
                    score:
                      option.score === null || option.score === undefined ? null : Number(option.score),
                    displayOrder: optionIndex,
                  }))
              : [],
        })),
      })),
    };

    this.submitting.set(true);
    this.checklistService.createTemplate(request).subscribe({
      next: (created) => {
        this.submitting.set(false);
        this.notifications.success('قالب چک‌لیست با موفقیت ایجاد شد.');
        void this.router.navigate(['/checklist/templates', created.id]);
      },
      error: (err: unknown) => {
        this.submitting.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }
}
