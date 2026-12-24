import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { LoginPage } from './login.page';

describe('LoginPage', () => {
  let fixture: ComponentFixture<LoginPage>;
  let component: LoginPage;
  let loginDevMock: ReturnType<typeof vi.fn>;
  let startSsoLoginMock: ReturnType<typeof vi.fn>;
  let navigateSpy: ReturnType<typeof vi.spyOn>;

  async function setup(queryParams: Record<string, string> = {}): Promise<void> {
    loginDevMock = vi.fn().mockReturnValue(
      of({ id: '1', username: 'dev-admin', displayName: 'مدیر', roles: ['ADMIN'] }),
    );
    startSsoLoginMock = vi.fn();
    await TestBed.configureTestingModule({
      imports: [LoginPage],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: { loginDev: loginDevMock, startSsoLogin: startSsoLoginMock },
        },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap(queryParams) } },
        },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(LoginPage);
    component = fixture.componentInstance;
    navigateSpy = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fixture.detectChanges();
  }

  it('renders the dev login form with all roles', async () => {
    await setup();
    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(text).toContain('ورود به سامانه');
    expect(fixture.nativeElement.querySelector('#username')).toBeTruthy();
    expect(fixture.nativeElement.querySelectorAll('#roles option').length).toBeGreaterThan(3);
  });

  it('marks the form as touched and skips login when the form is invalid', async () => {
    await setup();
    component.form.controls.username.setValue('');

    component.submitDevLogin();

    expect(loginDevMock).not.toHaveBeenCalled();
    expect(component.form.controls.username.touched).toBe(true);
    expect(component.loading()).toBe(false);
  });

  it('logs in and redirects to a valid internal returnUrl', async () => {
    await setup({ returnUrl: '/software?page=2' });
    component.form.setValue({ username: 'dev-admin', roles: 'ADMIN' });

    component.submitDevLogin();

    expect(loginDevMock).toHaveBeenCalledWith('dev-admin', 'ADMIN');
    expect(component.loading()).toBe(false);
    expect(navigateSpy).toHaveBeenCalledWith('/software?page=2');
  });

  it('falls back to the dashboard when returnUrl is missing or external', async () => {
    await setup({ returnUrl: 'https://evil.example' });
    component.submitDevLogin();

    expect(navigateSpy).toHaveBeenCalledWith('/dashboard');
  });

  it('uses the default dashboard when no returnUrl is provided', async () => {
    await setup();
    component.submitDevLogin();

    expect(navigateSpy).toHaveBeenCalledWith('/dashboard');
  });

  it('shows an error and stops loading when dev login fails', async () => {
    await setup();
    loginDevMock.mockReturnValue(throwError(() => new Error('ورود ناموفق')));

    component.submitDevLogin();
    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('ورود ناموفق');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('ورود ناموفق');
  });

  it('delegates to the SSO login flow and clears previous errors', async () => {
    await setup();
    component.error.set('قبلی');

    component.loginWithSso();

    expect(component.error()).toBeNull();
    expect(startSsoLoginMock).toHaveBeenCalled();
  });
});
