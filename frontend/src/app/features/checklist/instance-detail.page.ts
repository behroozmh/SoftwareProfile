import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  catchError,
  concatMap,
  forkJoin,
  from,
  of,
  tap,
  throwError,
  toArray,
} from 'rxjs';
import {
  CHECKLIST_STATUSES,
  ChecklistCategory,
  ChecklistEvidence,
  ChecklistInstance,
  ChecklistQuestion,
  ChecklistResponse,
  ChecklistResponseRequest,
  ChecklistScore,
  answerTypeLabel,
} from '../../core/models/checklist.model';
import { SoftwareResponse } from '../../core/models/software.model';
import { AuthService } from '../../core/services/auth.service';
import { ChecklistService } from '../../core/services/checklist.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { computeAutoScore } from '../../core/utils/checklist-score.util';
import { triggerBrowserDownload } from '../../core/utils/download.util';
import { firstApiError } from '../../core/utils/http-error.util';
import { LoadingComponent } from '../../shared/components/loading.component';
import { StatusBadgeComponent } from '../../shared/components/status-badge.component';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';
import { environment } from '../../../environments/environment';

interface QuestionRow {
  category: ChecklistCategory;
  question: ChecklistQuestion;
}

const EVIDENCE_SESSION_PREFIX = 'softwareprofile.evidence.';

@Component({
  selector: 'app-checklist-instance-detail-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, LoadingComponent, StatusBadgeComponent, JalaliDatePipe],
  templateUrl: './instance-detail.page.html',
})
export class ChecklistInstanceDetailPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly softwareService = inject(SoftwareService);
  private readonly checklistService = inject(ChecklistService);
  private readonly notifications = inject(NotificationService);
  private readonly auth = inject(AuthService);

  readonly environment = environment;
  readonly statuses = CHECKLIST_STATUSES;
  readonly answerTypeLabel = answerTypeLabel;

  readonly instanceId = signal('');
  readonly softwareId = signal('');
  readonly software = signal<SoftwareResponse | null>(null);
  readonly instance = signal<ChecklistInstance | null>(null);
  readonly templateTitle = signal('');
  readonly templateVersion = signal<number | null>(null);
  readonly categories = signal<ChecklistCategory[]>([]);
  readonly score = signal<ChecklistScore | null>(null);

  readonly responsesByQuestion = signal<Record<string, ChecklistResponse>>({});
  readonly evidenceByResponseId = signal<Record<string, ChecklistEvidence[]>>({});
  readonly rowErrors = signal<Record<string, string>>({});

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly savingQuestionId = signal<string | null>(null);
  readonly savingAll = signal(false);
  readonly uploadingQuestionId = signal<string | null>(null);
  readonly downloadingEvidenceId = signal<string | null>(null);

  readonly rows = computed<QuestionRow[]>(() =>
    this.categories().flatMap((category) =>
      category.questions.map((question) => ({ category, question })),
    ),
  );

  readonly canEdit = computed(() =>
    this.auth.hasAnyRole(['ADMIN', 'SOFTWARE_OWNER', 'ANALYST', 'ARCHITECT', 'SECURITY_EXPERT', 'QA_MANAGER']),
  );

  readonly form = this.fb.group({
    responses: this.fb.array([]),
  });

  ngOnInit(): void {
    const instanceId = this.route.snapshot.paramMap.get('id') ?? '';
    const softwareId = this.route.snapshot.queryParamMap.get('softwareId') ?? '';
    this.instanceId.set(instanceId);
    this.softwareId.set(softwareId);
    if (!softwareId) {
      this.loading.set(false);
      this.error.set(
        'شناسه نرم‌افزار در آدرس مشخص نیست. لطفاً از صفحه فهرست چک‌لیست‌های نرم‌افزار وارد شوید.',
      );
      return;
    }
    this.load(softwareId, instanceId);
  }

  get responsesArray(): FormArray {
    return this.form.controls.responses as FormArray;
  }

  rowGroup(index: number): FormGroup {
    return this.responsesArray.at(index) as FormGroup;
  }

  answerType(question: ChecklistQuestion): string {
    return (question.answerType || '').toLowerCase();
  }

  responseFor(questionId: string): ChecklistResponse | undefined {
    return this.responsesByQuestion()[questionId];
  }

  evidenceFor(questionId: string): ChecklistEvidence[] {
    const response = this.responsesByQuestion()[questionId];
    return response ? this.evidenceByResponseId()[response.id] ?? [] : [];
  }

  optionLabel(option: { optionText: string; score?: number | null }): string {
    if (option.score === null || option.score === undefined) {
      return option.optionText;
    }
    return `${option.optionText} — امتیاز ${option.score}`;
  }

  syncScore(index: number): void {
    const row = this.rows()[index];
    if (!row) {
      return;
    }
    const group = this.rowGroup(index);
    const answerControl = group.get('answerText');
    const statusControl = group.get('status');
    const scoreControl = group.get('score');
    const answer = String(answerControl?.value ?? '').trim();
    const result = computeAutoScore(row.question.answerType, row.question.options ?? [], answer);
    if (!result.applies) {
      return;
    }

    if (answer && statusControl?.value === 'تکمیل نشده') {
      statusControl.setValue('تکمیل شده');
    }
    scoreControl?.setValue(result.score);
  }

  saveRow(index: number): void {
    if (!this.canEdit() || !this.validateRow(index)) {
      return;
    }
    const row = this.rows()[index];
    this.savingQuestionId.set(row.question.id);
    this.clearRowError(row.question.id);
    this.checklistService.upsertResponse(this.instanceId(), this.buildRequest(index)).subscribe({
      next: (saved) => {
        this.savingQuestionId.set(null);
        this.applySavedResponse(index, saved);
        this.notifications.success('پاسخ سؤال ذخیره شد.');
        this.refreshMeta();
      },
      error: (err: unknown) => {
        this.savingQuestionId.set(null);
        this.setRowError(row.question.id, firstApiError(err));
      },
    });
  }

  saveAll(): void {
    if (!this.canEdit() || this.savingAll()) {
      return;
    }
    const indices = this.rows()
      .map((row, index) => ({ row, index }))
      .filter(({ row, index }) => {
        const raw = this.rowGroup(index).getRawValue() as {
          answerText?: string;
          status?: string;
        };
        const hasAnswer = Boolean(raw.answerText && raw.answerText.trim());
        const hasStatus = Boolean(raw.status && raw.status !== 'تکمیل نشده');
        const existing = this.responsesByQuestion()[row.question.id];
        return hasAnswer || hasStatus || Boolean(existing);
      })
      .map(({ index }) => index);

    if (indices.length === 0) {
      this.notifications.info('پاسخی برای ذخیره وارد نشده است.');
      return;
    }

    let hasValidationError = false;
    for (const index of indices) {
      if (!this.validateRow(index)) {
        hasValidationError = true;
      }
    }
    if (hasValidationError) {
      this.notifications.error('برخی پاسخ‌ها ناقص هستند؛ خطاهای مشخص‌شده را برطرف کنید.');
      return;
    }

    this.savingAll.set(true);
    const requests = indices.map((index) =>
      this.checklistService.upsertResponse(this.instanceId(), this.buildRequest(index)).pipe(
        tap((saved) => this.applySavedResponse(index, saved)),
        catchError((err: unknown) => {
          const row = this.rows()[index];
          this.setRowError(row.question.id, firstApiError(err));
          return throwError(() => err);
        }),
      ),
    );

    from(requests)
      .pipe(
        concatMap((request$) => request$),
        toArray(),
      )
      .subscribe({
        next: (savedList) => {
          this.savingAll.set(false);
          this.notifications.success(`${savedList.length} پاسخ با موفقیت ذخیره شد.`);
          this.refreshMeta();
        },
        error: () => {
          this.savingAll.set(false);
          this.refreshMeta();
        },
      });
  }

  uploadEvidence(
    index: number,
    fileInput: HTMLInputElement,
    descriptionInput: HTMLInputElement,
  ): void {
    if (!this.canEdit()) {
      return;
    }
    const row = this.rows()[index];
    const response = this.responseFor(row.question.id);
    if (!response) {
      this.setRowError(row.question.id, 'برای بارگذاری شاهد، ابتدا پاسخ سؤال را ذخیره کنید.');
      return;
    }
    const file = fileInput.files && fileInput.files.length > 0 ? fileInput.files[0] : null;
    if (!file) {
      this.setRowError(row.question.id, 'انتخاب فایل شاهد الزامی است.');
      return;
    }
    const extension = file.name.includes('.') ? file.name.split('.').pop()?.toLowerCase() ?? '' : '';
    if (!environment.upload.allowedExtensions.map((item) => item.toLowerCase()).includes(extension)) {
      this.setRowError(
        row.question.id,
        `پسوند فایل مجاز نیست. فرمت‌های مجاز: ${environment.upload.allowedExtensions.join('، ')}`,
      );
      return;
    }
    if (file.size > environment.upload.maxSizeMB * 1024 * 1024) {
      this.setRowError(row.question.id, `حجم فایل بیشتر از ${environment.upload.maxSizeMB} مگابایت است.`);
      return;
    }

    this.clearRowError(row.question.id);
    this.uploadingQuestionId.set(row.question.id);
    const description = descriptionInput.value.trim() || null;
    this.checklistService.uploadEvidence(response.id, file, description).subscribe({
      next: (evidence) => {
        this.uploadingQuestionId.set(null);
        this.addEvidence(response.id, evidence);
        this.responsesByQuestion.update((map) => ({
          ...map,
          [row.question.id]: { ...response, answerFile: evidence.fileName },
        }));
        fileInput.value = '';
        descriptionInput.value = '';
        this.notifications.success('فایل شاهد با موفقیت بارگذاری شد.');
      },
      error: (err: unknown) => {
        this.uploadingQuestionId.set(null);
        this.setRowError(row.question.id, firstApiError(err));
      },
    });
  }

  downloadEvidence(evidence: ChecklistEvidence): void {
    this.downloadingEvidenceId.set(evidence.id);
    this.checklistService.downloadEvidence(evidence.id).subscribe({
      next: (result) => {
        this.downloadingEvidenceId.set(null);
        triggerBrowserDownload(result);
      },
      error: (err: unknown) => {
        this.downloadingEvidenceId.set(null);
        this.notifications.error(firstApiError(err));
      },
    });
  }

  scoreWidth(value: number | null | undefined): string {
    const numeric = Number(value ?? 0);
    const clamped = Math.max(0, Math.min(100, Number.isFinite(numeric) ? numeric : 0));
    return `${clamped}%`;
  }

  formatScore(value: number | null | undefined): string {
    if (value === null || value === undefined) {
      return '—';
    }
    return Number(value).toFixed(1);
  }

  private load(softwareId: string, instanceId: string): void {
    this.loading.set(true);
    this.error.set(null);
    this.softwareService.get(softwareId).subscribe({
      next: (software) => {
        this.software.set(software);
        this.checklistService.listInstances(softwareId).subscribe({
          next: (instances) => {
            const instance = instances.find((item) => item.id === instanceId);
            if (!instance) {
              this.loading.set(false);
              this.error.set('نمونه چک‌لیست مورد نظر یافت نشد.');
              return;
            }
            this.instance.set(instance);
            this.loadTemplateData(instance);
          },
          error: (err: unknown) => {
            this.loading.set(false);
            this.error.set(firstApiError(err));
          },
        });
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }

  private loadTemplateData(instance: ChecklistInstance): void {
    if (!instance.templateId) {
      this.loading.set(false);
      this.error.set('قالب مربوط به این نمونه چک‌لیست مشخص نیست.');
      return;
    }
    forkJoin({
      detail: this.checklistService.getTemplate(instance.templateId),
      versions: this.checklistService.templateVersions(instance.templateId),
      responses: this.checklistService.listResponses(instance.id),
      score: this.checklistService.getScore(instance.id).pipe(catchError(() => of(null))),
    }).subscribe({
      next: ({ detail, versions, responses, score }) => {
        const version =
          versions.find((item) => item.id === instance.templateVersionId) ??
          versions.find((item) => item.isActive) ??
          versions[0];
        const categories = version?.categories ?? detail.categories ?? [];
        this.templateTitle.set(detail.title);
        this.templateVersion.set(version?.versionNumber ?? instance.versionNumber ?? detail.versionNumber);
        this.categories.set(categories);
        this.score.set(score);
        this.responsesByQuestion.set(
          responses.reduce<Record<string, ChecklistResponse>>((map, response) => {
            map[response.questionId] = response;
            return map;
          }, {}),
        );
        this.restoreEvidence(responses);
        this.buildForm(categories, responses);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }

  private buildForm(categories: ChecklistCategory[], responses: ChecklistResponse[]): void {
    const responseByQuestion = new Map(responses.map((response) => [response.questionId, response]));
    this.responsesArray.clear();
    for (const category of categories) {
      for (const question of category.questions) {
        const existing = responseByQuestion.get(question.id);
        this.responsesArray.push(
          this.fb.group({
            questionId: [question.id],
            answerText: [existing?.answerText ?? ''],
            status: [existing?.status ?? 'تکمیل نشده', Validators.required],
            score: [existing?.score ?? null, [Validators.min(0), Validators.max(100)]],
          }),
        );
      }
    }
  }

  private validateRow(index: number): boolean {
    const row = this.rows()[index];
    if (!row) {
      return false;
    }
    const group = this.rowGroup(index);
    group.markAllAsTouched();
    const answerText = String(group.get('answerText')?.value ?? '').trim();
    const status = String(group.get('status')?.value ?? 'تکمیل نشده');
    const existing = this.responseFor(row.question.id);
    const hasFile = Boolean(existing?.answerFile);
    const doneStatuses = ['تکمیل شده', 'تأیید شده'];
    const requiresAnswer = Boolean(row.question.isRequired) && doneStatuses.includes(status);

    if (requiresAnswer && !answerText && !hasFile) {
      this.setRowError(
        row.question.id,
        'این سؤال اجباری است؛ برای ثبت وضعیت «تکمیل شده» یا «تأیید شده»، پاسخ یا فایل شاهد وارد کنید.',
      );
      return false;
    }
    if (group.invalid) {
      this.setRowError(row.question.id, 'مقدار امتیاز باید عددی بین ۰ تا ۱۰۰ باشد.');
      return false;
    }
    this.clearRowError(row.question.id);
    return true;
  }

  private buildRequest(index: number): ChecklistResponseRequest {
    const row = this.rows()[index];
    const group = this.rowGroup(index);
    const existing = this.responseFor(row.question.id);
    const answerText = String(group.get('answerText')?.value ?? '').trim();
    const status = String(group.get('status')?.value ?? 'تکمیل نشده');
    const rawScore = group.get('score')?.value;
    const numericScore =
      rawScore === null || rawScore === undefined || rawScore === '' ? null : Number(rawScore);
    return {
      questionId: row.question.id,
      answerText: answerText || null,
      answerFile: existing?.answerFile ?? null,
      status,
      score: numericScore !== null && Number.isFinite(numericScore) ? numericScore : null,
    };
  }

  private applySavedResponse(index: number, saved: ChecklistResponse): void {
    const row = this.rows()[index];
    this.responsesByQuestion.update((map) => ({ ...map, [row.question.id]: saved }));
    const group = this.rowGroup(index);
    group.patchValue({
      answerText: saved.answerText ?? '',
      status: saved.status ?? 'تکمیل نشده',
      score: saved.score ?? null,
    });
    this.clearRowError(row.question.id);
  }

  private refreshMeta(): void {
    this.checklistService.getScore(this.instanceId()).subscribe({
      next: (score) => this.score.set(score),
      error: () => undefined,
    });
    this.checklistService.listInstances(this.softwareId()).subscribe({
      next: (instances) => {
        const current = instances.find((item) => item.id === this.instanceId());
        if (current) {
          this.instance.set(current);
        }
      },
      error: () => undefined,
    });
  }

  private setRowError(questionId: string, message: string): void {
    this.rowErrors.update((errors) => ({ ...errors, [questionId]: message }));
  }

  private clearRowError(questionId: string): void {
    if (!this.rowErrors()[questionId]) {
      return;
    }
    this.rowErrors.update((errors) => {
      const next = { ...errors };
      delete next[questionId];
      return next;
    });
  }

  private addEvidence(responseId: string, evidence: ChecklistEvidence): void {
    this.evidenceByResponseId.update((map) => {
      const current = map[responseId] ?? [];
      const next = { ...map, [responseId]: [evidence, ...current] };
      this.persistEvidence(responseId, next[responseId]);
      return next;
    });
  }

  private restoreEvidence(responses: ChecklistResponse[]): void {
    const map: Record<string, ChecklistEvidence[]> = {};
    for (const response of responses) {
      const stored = this.readEvidence(response.id);
      if (stored.length > 0) {
        map[response.id] = stored;
      }
    }
    this.evidenceByResponseId.set(map);
  }

  /**
   * The phase-1 backend exposes evidence upload and download by id but not a
   * list endpoint per response. Uploaded evidence metadata is therefore kept
   * in sessionStorage so download links survive page reloads during a session.
   */
  private persistEvidence(responseId: string, evidence: ChecklistEvidence[]): void {
    try {
      sessionStorage.setItem(`${EVIDENCE_SESSION_PREFIX}${responseId}`, JSON.stringify(evidence));
    } catch {
      // Storage can be unavailable in restricted browser contexts.
    }
  }

  private readEvidence(responseId: string): ChecklistEvidence[] {
    try {
      const raw = sessionStorage.getItem(`${EVIDENCE_SESSION_PREFIX}${responseId}`);
      if (!raw) {
        return [];
      }
      const parsed = JSON.parse(raw) as ChecklistEvidence[];
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }
}
