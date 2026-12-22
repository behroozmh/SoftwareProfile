import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/**
 * Requires a non-empty value after trimming whitespace. The control value is
 * intentionally not mutated; payload normalization trims values on submit.
 */
export const trimmedRequired: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value = control.value;
  if (value === null || value === undefined) {
    return { required: true };
  }
  if (typeof value === 'string' && value.trim().length === 0) {
    return { required: true };
  }
  return null;
};

export const trimmedMinLength =
  (minLength: number): ValidatorFn =>
  (control: AbstractControl): ValidationErrors | null => {
    const value = typeof control.value === 'string' ? control.value.trim() : '';
    if (value.length === 0) {
      return null;
    }
    return value.length < minLength ? { minlength: { requiredLength: minLength, actualLength: value.length } } : null;
  };

export const httpUrlValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value = control.value;
  if (value === null || value === undefined || (typeof value === 'string' && value.trim().length === 0)) {
    return null;
  }
  if (typeof value !== 'string') {
    return { url: true };
  }
  try {
    const parsed = new URL(value.trim());
    return parsed.protocol === 'http:' || parsed.protocol === 'https:' ? null : { url: true };
  } catch {
    return { url: true };
  }
};

export const dateRangeValidator: ValidatorFn = (group: AbstractControl): ValidationErrors | null => {
  const start = group.get('startDate')?.value;
  const goLive = group.get('goLiveDate')?.value;
  if (start && goLive && typeof start === 'string' && typeof goLive === 'string' && goLive < start) {
    return { dateRange: true };
  }
  return null;
};

export function allowedFileValidator(
  allowedExtensions: readonly string[],
  maxSizeMB: number,
): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value: unknown = control.value;
    if (!value) {
      return null;
    }
    const file = value instanceof File ? value : null;
    if (!file) {
      return null;
    }
    const normalizedAllowed = new Set(allowedExtensions.map((ext) => ext.toLowerCase()));
    const extension = file.name.includes('.') ? file.name.split('.').pop()?.toLowerCase() ?? '' : '';
    if (!normalizedAllowed.has(extension)) {
      return { fileType: { allowed: allowedExtensions, actual: extension } };
    }
    if (file.size > maxSizeMB * 1024 * 1024) {
      return { fileSize: { maxSizeMB, actualSizeMB: file.size / (1024 * 1024) } };
    }
    return null;
  };
}
