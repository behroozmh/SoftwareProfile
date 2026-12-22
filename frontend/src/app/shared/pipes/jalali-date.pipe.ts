import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'jalaliDate' })
export class JalaliDatePipe implements PipeTransform {
  transform(value: string | Date | null | undefined, includeTime = false): string {
    if (!value) {
      return '—';
    }
    const date = value instanceof Date ? value : new Date(value);
    if (Number.isNaN(date.getTime())) {
      return '—';
    }
    try {
      const options: Intl.DateTimeFormatOptions = includeTime
        ? {
            calendar: 'persian',
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit',
          }
        : { calendar: 'persian', year: 'numeric', month: '2-digit', day: '2-digit' };
      return new Intl.DateTimeFormat('fa-IR-u-ca-persian', options).format(date);
    } catch {
      return date.toLocaleDateString('fa-IR');
    }
  }
}
