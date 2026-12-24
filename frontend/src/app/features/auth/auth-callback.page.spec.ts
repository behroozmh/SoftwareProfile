import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { Subject, of, throwError } from 'rxjs';
import { UserResponse } from '../../core/models/identity.model';
import { AuthService } from '../../core/services/auth.service';
import { AuthCallbackPage } from './auth-callback.page';

const user: UserResponse = { id: '1', username: 'dev-admin', roles: ['ADMIN'] };

describe('AuthCallbackPage', () => {
  let fixture: ComponentFixture<AuthCallbackPage>;
  let completeSsoCallbackMock: ReturnType<typeof vi.fn>;
  let navigateSpy: ReturnType<typeof vi.spyOn>;

  async function setup(queryParams: Record<string, string> = {}): Promise<void> {
    completeSsoCallbackMock = vi.fn().mockReturnValue(of(user));
    await TestBed.configureTestingModule({
      imports: [AuthCallbackPage],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { completeSsoCallback: completeSsoCallbackMock } },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap(queryParams) } },
        },
      ],
    }).compileComponents();
    navigateSpy = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fixture = TestBed.createComponent(AuthCallbackPage);
  }

  it('shows a spinner while the SSO token is being validated and navigates on success', async () => {
    const pending = new Subject<UserResponse>();
    await setup();
    completeSsoCallbackMock.mockReturnValue(pending);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('در حال اعتبارسنجی توکن SSO...');

    pending.next(user);

    expect(navigateSpy).toHaveBeenCalledWith('/dashboard');
  });

  it('navigates to a valid internal returnUrl after callback', async () => {
    await setup({ returnUrl: '/reports/analytical' });

    fixture.detectChanges();

    expect(completeSsoCallbackMock).toHaveBeenCalled();
    expect(navigateSpy).toHaveBeenCalledWith('/reports/analytical');
  });

  it('ignores an external returnUrl and uses the dashboard', async () => {
    await setup({ returnUrl: 'https://evil.example' });

    fixture.detectChanges();

    expect(navigateSpy).toHaveBeenCalledWith('/dashboard');
  });

  it('displays an API error when token exchange fails', async () => {
    await setup();
    completeSsoCallbackMock.mockReturnValue(throwError(() => new Error('تبادل توکن ناموفق')));

    fixture.detectChanges();

    expect(fixture.componentInstance.error()).toBe('تبادل توکن ناموفق');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('ورود ناموفق بود');
    expect(navigateSpy).not.toHaveBeenCalled();
  });

  it('displays an error when the callback throws synchronously', async () => {
    await setup();
    completeSsoCallbackMock.mockImplementation(() => {
      throw new Error('وضعیت بازگشتی SSO معتبر نیست');
    });

    fixture.detectChanges();

    expect(fixture.componentInstance.error()).toBe('وضعیت بازگشتی SSO معتبر نیست');
    expect(fixture.nativeElement.querySelector('a[href="/login"]')).toBeTruthy();
  });
});
