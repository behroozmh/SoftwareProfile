import { JalaliDatePipe } from './jalali-date.pipe';

describe('JalaliDatePipe', () => {
  const pipe = new JalaliDatePipe();

  it('returns a placeholder for empty or invalid dates', () => {
    expect(pipe.transform(null)).toBe('—');
    expect(pipe.transform('')).toBe('—');
    expect(pipe.transform('not-a-date')).toBe('—');
  });

  it('formats a valid date in the Persian calendar with Persian digits', () => {
    const formatted = pipe.transform('2026-03-21T10:30:00');
    expect(formatted).not.toBe('—');
    expect(formatted).toMatch(/[۰-۹]/);
    expect(formatted).not.toMatch(/[0-9]/);
  });

  it('includes time when requested', () => {
    const dateOnly = pipe.transform('2026-03-21T10:30:00');
    const withTime = pipe.transform('2026-03-21T10:30:00', true);
    expect(withTime.length).toBeGreaterThan(dateOnly.length);
  });
});
