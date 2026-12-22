import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  IMPORTANCE_LEVELS,
  LIFECYCLE_STATUSES,
  SENSITIVITY_LEVELS,
  SoftwareRequest,
  SoftwareResponse,
} from '../../core/models/software.model';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { firstApiError } from '../../core/utils/http-error.util';
import { LoadingComponent } from '../../shared/components/loading.component';
import { dateRangeValidator, trimmedRequired } from '../../shared/validators/form-validators';

@Component({
  selector: 'app-software-form-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, LoadingComponent],
  templateUrl: './software-form.page.html',
})
export class SoftwareFormPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly softwareService = inject(SoftwareService);
  private readonly notifications = inject(NotificationService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly statuses = LIFECYCLE_STATUSES;
  readonly importanceLevels = IMPORTANCE_LEVELS;
  readonly sensitivityLevels = SENSITIVITY_LEVELS;

  readonly softwareId = signal<string | null>(null);
  readonly loading = signal(false);
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);
  readonly isEdit = computed(() => this.softwareId() !== null);

  readonly form = this.fb.nonNullable.group(
    {
      nameFa: ['', [trimmedRequired, Validators.maxLength(200)]],
      nameEn: ['', [Validators.maxLength(200)]],
      description: [''],
      ownerUnit: ['', [Validators.maxLength(200)]],
      productOwner: ['', [Validators.maxLength(200)]],
      projectManager: ['', [Validators.maxLength(200)]],
      technicalManager: ['', [Validators.maxLength(200)]],
      productionTeam: ['', [Validators.maxLength(200)]],
      startDate: [''],
      goLiveDate: [''],
      lifecycleStatus: ['پیشنهادی', [Validators.maxLength(50)]],
      importanceLevel: ['MEDIUM', [Validators.maxLength(20)]],
      sensitivityLevel: ['MEDIUM', [Validators.maxLength(20)]],
      businessGroup: ['', [Validators.maxLength(100)]],
    },
    { validators: [dateRangeValidator] },
  );

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      return;
    }
    this.softwareId.set(id);
    this.loading.set(true);
    this.softwareService.get(id).subscribe({
      next: (software) => {
        this.patchForm(software);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('لطفاً خطاهای اعتبارسنجی فرم را برطرف کنید.');
      return;
    }
    this.error.set(null);
    this.submitting.set(true);
    const payload = this.toRequest();
    const id = this.softwareId();
    const request$ = id
      ? this.softwareService.update(id, payload)
      : this.softwareService.create(payload);

    request$.subscribe({
      next: (saved) => {
        this.submitting.set(false);
        this.notifications.success(id ? 'شناسنامه نرم‌افزار با موفقیت به‌روزرسانی شد.' : `نرم‌افزار با کد ${saved.code} ثبت شد.`);
        void this.router.navigate(['/software', saved.id]);
      },
      error: (err: unknown) => {
        this.submitting.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }

  hasError(controlName: string, errorName?: string): boolean {
    const control = this.form.get(controlName);
    if (!control || !(control.touched || control.dirty) || !control.invalid) {
      return false;
    }
    return errorName ? control.hasError(errorName) : true;
  }

  showDateRangeError(): boolean {
    return (this.form.touched || this.form.dirty) && this.form.hasError('dateRange');
  }

  private patchForm(software: SoftwareResponse): void {
    this.form.patchValue({
      nameFa: software.nameFa ?? '',
      nameEn: software.nameEn ?? '',
      description: software.description ?? '',
      ownerUnit: software.ownerUnit ?? '',
      productOwner: software.productOwner ?? '',
      projectManager: software.projectManager ?? '',
      technicalManager: software.technicalManager ?? '',
      productionTeam: software.productionTeam ?? '',
      startDate: software.startDate ?? '',
      goLiveDate: software.goLiveDate ?? '',
      lifecycleStatus: software.lifecycleStatus ?? 'پیشنهادی',
      importanceLevel: software.importanceLevel ?? '',
      sensitivityLevel: software.sensitivityLevel ?? '',
      businessGroup: software.businessGroup ?? '',
    });
  }

  private toRequest(): SoftwareRequest {
    const raw = this.form.getRawValue();
    const optional = (value: string): string | null => {
      const trimmed = value.trim();
      return trimmed.length > 0 ? trimmed : null;
    };
    return {
      nameFa: raw.nameFa.trim(),
      nameEn: optional(raw.nameEn),
      description: optional(raw.description),
      ownerUnit: optional(raw.ownerUnit),
      productOwner: optional(raw.productOwner),
      projectManager: optional(raw.projectManager),
      technicalManager: optional(raw.technicalManager),
      productionTeam: optional(raw.productionTeam),
      startDate: optional(raw.startDate),
      goLiveDate: optional(raw.goLiveDate),
      lifecycleStatus: optional(raw.lifecycleStatus),
      importanceLevel: optional(raw.importanceLevel),
      sensitivityLevel: optional(raw.sensitivityLevel),
      businessGroup: optional(raw.businessGroup),
    };
  }
}
