import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { environment } from '../../../environments/environment';
import { APP_ROLES, ROLE_LABELS } from '../../core/models/identity.model';
import { firstApiError } from '../../core/utils/http-error.util';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './login.page.html',
  styleUrl: './login.page.css',
})
export class LoginPage {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly devMode = environment.security.devMode;
  readonly roles = APP_ROLES;
  readonly roleLabels = ROLE_LABELS;
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    username: [environment.security.devUser || 'dev-admin', [Validators.required, Validators.maxLength(100)]],
    roles: [environment.security.devRoles || 'ADMIN', [Validators.required]],
  });

  submitDevLogin(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.error.set(null);
    this.loading.set(true);
    const { username, roles } = this.form.getRawValue();
    this.auth.loginDev(username, roles).subscribe({
      next: () => {
        this.loading.set(false);
        void this.router.navigateByUrl(this.returnUrl());
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }

  loginWithSso(): void {
    this.error.set(null);
    this.auth.startSsoLogin();
  }

  private returnUrl(): string {
    const candidate = this.route.snapshot.queryParamMap.get('returnUrl');
    return candidate && candidate.startsWith('/') ? candidate : '/dashboard';
  }
}
