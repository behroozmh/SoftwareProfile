import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-status-badge',
  standalone: true,
  template: `<span class="badge" [class]="badgeClass">{{ label || value || '—' }}</span>`,
})
export class StatusBadgeComponent {
  @Input() value: string | null | undefined;
  @Input() label: string | null | undefined;

  get badgeClass(): string {
    const normalized = (this.value || '').toLowerCase();
    if (
      normalized.includes('عملیاتی') ||
      normalized.includes('تأیید') ||
      normalized.includes('تکمیل شده') ||
      normalized === 'approved' ||
      normalized === 'active' ||
      normalized.includes('آماده')
    ) {
      return 'badge badge-success';
    }
    if (
      normalized.includes('اصلاح') ||
      normalized.includes('توقف') ||
      normalized.includes('بازنشسته') ||
      normalized.includes('نیازمند') ||
      normalized === 'irrelevant' ||
      normalized === 'inactive'
    ) {
      return 'badge badge-danger';
    }
    if (
      normalized.includes('در حال') ||
      normalized.includes('تکمیل') ||
      normalized.includes('تحلیل') ||
      normalized.includes('طراحی') ||
      normalized.includes('توسعه') ||
      normalized.includes('نگهداری')
    ) {
      return 'badge badge-warning';
    }
    return 'badge badge-neutral';
  }
}
