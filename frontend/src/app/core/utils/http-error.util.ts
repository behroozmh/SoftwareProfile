import { HttpErrorResponse } from '@angular/common/http';

export function extractApiErrors(error: unknown): string[] {
  if (error instanceof HttpErrorResponse) {
    const body = error.error;
    if (body && typeof body === 'object' && 'errors' in body) {
      const errors = (body as { errors?: unknown }).errors;
      if (Array.isArray(errors)) {
        const messages = errors.filter((item): item is string => typeof item === 'string' && item.trim().length > 0);
        if (messages.length > 0) {
          return messages;
        }
      }
      if (typeof errors === 'string' && errors.trim()) {
        return [errors];
      }
    }
    if (typeof body === 'string' && body.trim()) {
      try {
        const parsed = JSON.parse(body) as { errors?: string[] };
        if (Array.isArray(parsed.errors) && parsed.errors.length > 0) {
          return parsed.errors;
        }
      } catch {
        return [body];
      }
    }
    switch (error.status) {
      case 0:
        return ['ارتباط با سرور برقرار نشد. دسترسی شبکه یا وضعیت سرویس بک‌اند را بررسی کنید.'];
      case 400:
        return ['اطلاعات ارسال‌شده معتبر نیست.'];
      case 401:
        return ['نشست شما منقضی شده یا احراز هویت انجام نشده است.'];
      case 403:
        return ['دسترسی کافی برای انجام این عملیات ندارید.'];
      case 404:
        return ['منبع درخواستی یافت نشد.'];
      case 409:
        return ['اطلاعات ارسالی با داده‌های موجود تضاد دارد.'];
      case 413:
        return ['حجم فایل بیشتر از حد مجاز است.'];
      case 500:
      case 502:
      case 503:
        return ['خطای داخلی سرور رخ داد. لطفاً دوباره تلاش کنید.'];
      default:
        return [error.message || 'خطای ناشناخته در ارتباط با سرور رخ داد.'];
    }
  }
  if (error instanceof Error && error.message) {
    return [error.message];
  }
  return ['خطای غیرمنتظره‌ای رخ داد.'];
}

export function firstApiError(error: unknown): string {
  return extractApiErrors(error)[0] ?? 'خطای غیرمنتظره‌ای رخ داد.';
}
