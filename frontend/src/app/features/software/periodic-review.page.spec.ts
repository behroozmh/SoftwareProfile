import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { PeriodicReviewPage } from './periodic-review.page';

describe('PeriodicReviewPage', () => {
  let fixture: ComponentFixture<PeriodicReviewPage>;
  let listPeriodicReviewsMock: ReturnType<typeof vi.fn>;
  let infoMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    listPeriodicReviewsMock = vi.fn().mockReturnValue(
      of({
        items: [
          {
            id: 'sw-1',
            softwareName: 'سامانه جامع مالی',
            lastReviewDate: '2026-01-01',
            nextReviewDate: '2026-07-01',
            status: 'ACTIVE',
          },
        ],
      }),
    );
    infoMock = vi.fn();
    await TestBed.configureTestingModule({
      imports: [PeriodicReviewPage],
      providers: [
        { provide: SoftwareService, useValue: { listPeriodicReviews: listPeriodicReviewsMock } },
        { provide: NotificationService, useValue: { info: infoMock } },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(PeriodicReviewPage);
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('loads and renders periodic review items', () => {
    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.items()).toHaveLength(1);
    expect(text()).toContain('سامانه جامع مالی');
  });

  it('shows an empty state when there are no reviews', () => {
    listPeriodicReviewsMock.mockReturnValue(of({ items: [] }));

    fixture.detectChanges();

    expect(fixture.componentInstance.items()).toEqual([]);
    expect(text()).toContain('بازرسی_ACTIVE scheduled softwareFound');
  });

  it('shows an error when loading fails', () => {
    listPeriodicReviewsMock.mockReturnValue(throwError(() => new Error('خطای بازرسی')));

    fixture.detectChanges();

    expect(fixture.componentInstance.loading()).toBe(false);
    expect(fixture.componentInstance.error()).toBe('خطای بازرسی');
  });

  it('notifies when a review is triggered for an item', () => {
    fixture.detectChanges();
    fixture.componentInstance.onReview({ nameFa: 'سامانه جامع مالی' });

    expect(infoMock).toHaveBeenCalledWith('بازرسی نرم‌افزار سامانه جامع مالی برنامه‌ریزی شده است');
  });
});
