import { Component } from '@angular/core';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  template: `
    <section class="page-header">
      <div>
        <h1>داشبورد مدیریتی</h1>
        <p>نمای کلی سبد نرم‌افزارهای سازمان؛ کارت‌های آماری در تسک بعدی تکمیل می‌شوند.</p>
      </div>
    </section>
    <section class="page-card">
      <p>پایه فرانت‌اند (Core، Shared، Auth و Routing) آماده است.</p>
    </section>
  `,
})
export class DashboardPage {}
