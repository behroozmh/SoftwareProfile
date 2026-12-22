import { Component, EventEmitter, Input, Output } from '@angular/core';
import { PageMeta } from '../../core/models/api.model';

@Component({
  selector: 'app-pagination',
  standalone: true,
  template: `
    @if (pagination && pagination.totalPages > 1) {
      <nav class="pagination" aria-label="صفحه‌بندی">
        <button
          type="button"
          class="btn btn-ghost btn-sm"
          [disabled]="pagination.page <= 0"
          (click)="change(pagination.page - 1)"
        >
          قبلی
        </button>
        <span class="pagination-info">
          صفحه {{ toPersianNumber(pagination.page + 1) }} از {{ toPersianNumber(pagination.totalPages) }} —
          {{ toPersianNumber(pagination.totalElements) }} مورد
        </span>
        <button
          type="button"
          class="btn btn-ghost btn-sm"
          [disabled]="pagination.page >= pagination.totalPages - 1"
          (click)="change(pagination.page + 1)"
        >
          بعدی
        </button>
      </nav>
    }
  `,
})
export class PaginationComponent {
  @Input() pagination: PageMeta | null = null;
  @Output() pageChange = new EventEmitter<number>();

  change(page: number): void {
    if (this.pagination && page >= 0 && page < this.pagination.totalPages) {
      this.pageChange.emit(page);
    }
  }

  toPersianNumber(value: number): string {
    return new Intl.NumberFormat('fa-IR').format(value);
  }
}
