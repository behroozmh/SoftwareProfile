import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { PageMeta } from '../../core/models/api.model';
import {
  LIFECYCLE_STATUSES,
  SoftwareResponse,
  levelLabel,
  IMPORTANCE_LEVELS,
} from '../../core/models/software.model';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { firstApiError } from '../../core/utils/http-error.util';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { PaginationComponent } from '../../shared/components/pagination.component';
import { StatusBadgeComponent } from '../../shared/components/status-badge.component';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';

@Component({
  selector: 'app-software-list-page',
  standalone: true,
  imports: [
    FormsModule,
    RouterLink,
    LoadingComponent,
    EmptyStateComponent,
    PaginationComponent,
    StatusBadgeComponent,
    JalaliDatePipe,
  ],
  templateUrl: './software-list.page.html',
})
export class SoftwareListPage implements OnInit {
  private readonly softwareService = inject(SoftwareService);
  private readonly notifications = inject(NotificationService);
  readonly auth = inject(AuthService);

  readonly statuses = LIFECYCLE_STATUSES;
  readonly importanceLevels = IMPORTANCE_LEVELS;
  readonly levelLabel = levelLabel;

  readonly items = signal<SoftwareResponse[]>([]);
  readonly pagination = signal<PageMeta | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly deletingId = signal<string | null>(null);

  readonly filterName = signal('');
  readonly filterOwnerUnit = signal('');
  readonly filterStatus = signal('');
  readonly page = signal(0);

  readonly canEdit = computed(() =>
    this.auth.hasAnyRole(['ADMIN', 'SOFTWARE_OWNER', 'ANALYST', 'ARCHITECT']),
  );
  readonly canDelete = computed(() => this.auth.hasAnyRole(['ADMIN', 'SOFTWARE_OWNER']));

  ngOnInit(): void {
    this.load();
  }

  applyFilters(): void {
    this.page.set(0);
    this.load();
  }

  resetFilters(): void {
    this.filterName.set('');
    this.filterOwnerUnit.set('');
    this.filterStatus.set('');
    this.page.set(0);
    this.load();
  }

  onPageChange(page: number): void {
    this.page.set(page);
    this.load();
  }

  deleteSoftware(item: SoftwareResponse): void {
    const confirmed = window.confirm(`آیا از حذف منطقی «${item.nameFa}» مطمئن هستید؟`);
    if (!confirmed) {
      return;
    }
    this.deletingId.set(item.id);
    this.softwareService.delete(item.id).subscribe({
      next: () => {
        this.deletingId.set(null);
        this.notifications.success('نرم‌افزار به‌صورت منطقی حذف شد.');
        if (this.items().length === 1 && this.page() > 0) {
          this.page.update((value) => value - 1);
        }
        this.load();
      },
      error: (err: unknown) => {
        this.deletingId.set(null);
        this.error.set(firstApiError(err));
      },
    });
  }

  private load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.softwareService
      .list({
        name: this.filterName().trim() || undefined,
        ownerUnit: this.filterOwnerUnit().trim() || undefined,
        lifecycleStatus: this.filterStatus() || undefined,
        page: this.page(),
        size: 10,
      })
      .subscribe({
        next: (result) => {
          this.items.set(result.items);
          this.pagination.set(result.pagination);
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.loading.set(false);
          this.error.set(firstApiError(err));
        },
      });
  }
}
