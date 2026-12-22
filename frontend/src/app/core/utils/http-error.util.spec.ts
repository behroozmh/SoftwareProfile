import { HttpErrorResponse } from '@angular/common/http';
import { extractApiErrors, firstApiError } from './http-error.util';

describe('http error util', () => {
  it('extracts backend errors array', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: { success: false, errors: ['نام الزامی است', 'کد تکراری است'] },
    });
    expect(extractApiErrors(error)).toEqual(['نام الزامی است', 'کد تکراری است']);
  });

  it('maps HTTP status codes to Persian messages', () => {
    expect(firstApiError(new HttpErrorResponse({ status: 403, error: null }))).toContain('دسترسی کافی');
    expect(firstApiError(new HttpErrorResponse({ status: 404, error: null }))).toContain('یافت نشد');
    expect(firstApiError(new HttpErrorResponse({ status: 0, error: null }))).toContain('ارتباط با سرور');
  });

  it('handles string JSON error bodies', () => {
    const error = new HttpErrorResponse({
      status: 409,
      error: JSON.stringify({ errors: ['نام فناوری تکراری است'] }),
    });
    expect(firstApiError(error)).toBe('نام فناوری تکراری است');
  });

  it('returns a fallback for unknown errors', () => {
    expect(firstApiError(null)).toBe('خطای غیرمنتظره‌ای رخ داد.');
  });
});
