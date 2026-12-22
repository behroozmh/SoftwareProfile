import { TestBed } from '@angular/core/testing';
import { StatusBadgeComponent } from './status-badge.component';

describe('StatusBadgeComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [StatusBadgeComponent] }).compileComponents();
  });

  function render(value: string | null | undefined, label?: string) {
    const fixture = TestBed.createComponent(StatusBadgeComponent);
    fixture.componentRef.setInput('value', value);
    fixture.componentRef.setInput('label', label);
    fixture.detectChanges();
    return fixture.nativeElement.querySelector('span') as HTMLSpanElement;
  }

  it('renders a success badge for operational and approved statuses', () => {
    const span = render('عملیاتی');
    expect(span.textContent?.trim()).toBe('عملیاتی');
    expect(span.classList).toContain('badge-success');
    expect(span.classList).toContain('badge');
  });

  it('renders a danger badge for stopped and retired statuses', () => {
    expect(render('متوقف‌شده').classList).toContain('badge-danger');
  });

  it('renders a warning badge for in-progress statuses', () => {
    expect(render('در حال توسعه').classList).toContain('badge-warning');
  });

  it('renders a neutral fallback and prefers an explicit label', () => {
    const span = render(null, 'بدون وضعیت');
    expect(span.textContent?.trim()).toBe('بدون وضعیت');
    expect(span.classList).toContain('badge-neutral');
    expect(render('').textContent?.trim()).toBe('—');
  });
});
