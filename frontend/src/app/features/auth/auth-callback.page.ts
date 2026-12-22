import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { firstApiError } from '../../core/utils/http-error.util';

@Component({
  selector: 'app-auth-callback-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="auth-page">
      <div class="auth-card callback-card">
        @if (error()) {
          <h2>ورود ناموفق بود</h2>
          <div class="alert alert-error" role="alert">{{ error() }}</div>
          <a class="btn btn-primary btn-block" routerLink="/login">بازگشت به صفحه ورود</a>
        } @else {
          <span class="spinner" aria-hidden="true"></span>
          <h2>در حال اعتبارسنجی توکن SSO...</h2>
          <p class="muted">لطفاً چند لحظه صبر کنید.</p>
        }
      </div>
    </section>
  `,
})
export class AuthCallbackPage implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    try {
      this.auth.completeSsoCallback().subscribe({
        next: () => {
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
          void this.router.navigateByUrl(returnUrl && returnUrl.startsWith('/') ? returnUrl : '/dashboard');
        },
        error: (err: unknown) => this.error.set(firstApiError(err)),
      });
    } catch (err: unknown) {
      this.error.set(firstApiError(err));
    }
  }
}
