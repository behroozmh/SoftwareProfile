import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { PageMeta } from '../../core/models/api.model';
import { SoftwareService } from '../../core/services/software.service';
import { NotificationService } from '../../core/services/notification.service';
import { firstApiError } from '../../core/utils/http-error.util';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';
import { StatusBadgeComponent } from '../../shared/components/status-badge.component';

@Component({
  selector: 'app-periodic-review-page',
  standalone: true,
  imports: [CommonModule, RouterLink, JalaliDatePipe, StatusBadgeComponent],
  templateUrl: './periodic-review.page.html',
})
export class PeriodicReviewPage implements OnInit {
  private readonly softwareService = inject(SoftwareService);
  private readonly notifications = inject(NotificationService);

  readonly items = signal<any[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.softwareService
      .listPeriodicReviews()
      .subscribe({
        next: (result) => {
          this.items.set(result.items);
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.loading.set(false);
          this.error.set(firstApiError(err));
        },
      });
  }

  onReview(item: any): void {
    this.notifications.info(`بازرسی نرم‌افزار ${item.nameFa} برنامه‌ریزی شده است`);
    // Navigate to review details or trigger review workflow
  }
}