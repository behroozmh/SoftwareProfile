import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-forbidden-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="page-card forbidden-card">
      <div class="empty-state-icon" aria-hidden="true">⛔</div>
      <h1>دسترسی غیرمجاز</h1>
      <p>نقش فعلی شما اجازه مشاهده این بخش را ندارد. در صورت نیاز با مدیر سامانه تماس بگیرید.</p>
      <a class="btn btn-primary" routerLink="/dashboard">بازگشت به داشبورد</a>
    </section>
  `,
})
export class ForbiddenPage {}
