import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-loading',
  standalone: true,
  template: `
    <div class="loading-state" role="status" [attr.aria-label]="label">
      <span class="spinner" aria-hidden="true"></span>
      <span>{{ label }}</span>
    </div>
  `,
})
export class LoadingComponent {
  @Input() label = 'در حال بارگذاری...';
}
