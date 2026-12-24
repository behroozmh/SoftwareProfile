import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ForbiddenPage } from '../../features/errors/forbidden.page';
import { NotificationService } from '../../core/services/notification.service';
import { EmptyStateComponent } from './empty-state.component';
import { LoadingComponent } from './loading.component';

describe('Small shared components and helpers', () => {
  it('renders the loading label', async () => {
    await TestBed.configureTestingModule({ imports: [LoadingComponent] }).compileComponents();
    const fixture = TestBed.createComponent(LoadingComponent);
    fixture.componentRef.setInput('label', 'در حال بارگذاری...');
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('در حال بارگذاری...');
  });

  it('renders the empty state title, description, and projected content', async () => {
    await TestBed.configureTestingModule({
      imports: [EmptyStateComponent],
      providers: [provideRouter([])],
    }).compileComponents();
    const fixture = TestBed.createComponent(EmptyStateComponent);
    fixture.componentRef.setInput('title', 'موردی یافت نشد');
    fixture.componentRef.setInput('description', 'توضیح حالت خالی');
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('موردی یافت نشد');
    expect(text).toContain('توضیح حالت خالی');
  });

  it('renders the forbidden page with a link back to the dashboard', async () => {
    await TestBed.configureTestingModule({
      imports: [ForbiddenPage],
      providers: [provideRouter([])],
    }).compileComponents();
    const fixture = TestBed.createComponent(ForbiddenPage);
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('دسترسی غیرمجاز');
    expect(fixture.nativeElement.querySelector('a[href="/dashboard"]')).toBeTruthy();
  });

  it('manages notification state for all notification kinds', () => {
    const service = TestBed.inject(NotificationService);

    service.success('ذخیره شد');
    expect(service.notification()).toEqual({ message: 'ذخیره شد', kind: 'success', traceId: undefined });

    service.error('خطای سرور', 'trace-1');
    expect(service.notification()).toEqual({ message: 'خطای سرور', kind: 'error', traceId: 'trace-1' });

    service.info('اطلاع‌رسانی');
    expect(service.notification()?.kind).toBe('info');

    service.show('پیش‌فرض');
    expect(service.notification()?.kind).toBe('info');

    service.clear();
    expect(service.notification()).toBeNull();
  });
});
