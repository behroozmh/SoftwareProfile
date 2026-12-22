import { TestBed } from '@angular/core/testing';
import { PaginationComponent } from './pagination.component';

describe('PaginationComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [PaginationComponent] }).compileComponents();
  });

  function createComponent() {
    return TestBed.createComponent(PaginationComponent);
  }

  it('hides navigation when there is only one page', () => {
    const fixture = createComponent();
    fixture.componentRef.setInput('pagination', { page: 0, size: 10, totalElements: 4, totalPages: 1 });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('nav')).toBeNull();
  });

  it('renders current page info and emits page changes through buttons', () => {
    const fixture = createComponent();
    fixture.componentRef.setInput('pagination', { page: 1, size: 10, totalElements: 25, totalPages: 3 });
    const emitted: number[] = [];
    fixture.componentInstance.pageChange.subscribe((page) => emitted.push(page));
    fixture.detectChanges();

    const nav = fixture.nativeElement.querySelector('nav') as HTMLElement;
    expect(nav).toBeTruthy();
    const buttons = Array.from(fixture.nativeElement.querySelectorAll('button')) as HTMLButtonElement[];
    expect(buttons).toHaveLength(2);
    expect(buttons[0].disabled).toBe(false);
    expect(buttons[1].disabled).toBe(false);
    expect(nav.textContent).toContain('صفحه');

    buttons[0].click();
    buttons[1].click();
    expect(emitted).toEqual([0, 2]);
  });

  it('disables the previous button on the first page and the next button on the last page', () => {
    const first = createComponent();
    first.componentRef.setInput('pagination', { page: 0, size: 10, totalElements: 25, totalPages: 3 });
    first.detectChanges();
    const firstButtons = Array.from(first.nativeElement.querySelectorAll('button')) as HTMLButtonElement[];
    expect(firstButtons[0].disabled).toBe(true);
    expect(firstButtons[1].disabled).toBe(false);

    const last = createComponent();
    last.componentRef.setInput('pagination', { page: 2, size: 10, totalElements: 25, totalPages: 3 });
    last.detectChanges();
    const lastButtons = Array.from(last.nativeElement.querySelectorAll('button')) as HTMLButtonElement[];
    expect(lastButtons[0].disabled).toBe(false);
    expect(lastButtons[1].disabled).toBe(true);
  });

  it('ignores out-of-range page changes', () => {
    const fixture = createComponent();
    fixture.componentInstance.pagination = { page: 0, size: 10, totalElements: 25, totalPages: 3 };
    fixture.detectChanges();
    const emitted: number[] = [];
    fixture.componentInstance.pageChange.subscribe((page) => emitted.push(page));
    fixture.componentInstance.change(-1);
    fixture.componentInstance.change(3);
    expect(emitted).toEqual([]);
    fixture.componentInstance.change(2);
    expect(emitted).toEqual([2]);
  });
});
