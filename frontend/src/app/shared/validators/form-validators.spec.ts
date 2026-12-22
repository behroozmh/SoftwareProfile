import { FormControl, FormGroup } from '@angular/forms';
import {
  allowedFileValidator,
  dateRangeValidator,
  httpUrlValidator,
  trimmedMinLength,
  trimmedRequired,
} from './form-validators';

function fileOf(name: string, size: number): File {
  const file = new File(['x'], name, { type: 'application/octet-stream' });
  Object.defineProperty(file, 'size', { value: size });
  return file;
}

describe('form validators', () => {
  describe('trimmedRequired', () => {
    it('rejects empty and whitespace-only strings', () => {
      expect(trimmedRequired(new FormControl(''))).toEqual({ required: true });
      expect(trimmedRequired(new FormControl('   '))).toEqual({ required: true });
      expect(trimmedRequired(new FormControl(null))).toEqual({ required: true });
    });

    it('accepts a non-blank string', () => {
      expect(trimmedRequired(new FormControl('سامانه'))).toBeNull();
    });
  });

  describe('trimmedMinLength', () => {
    const validator = trimmedMinLength(5);
    it('ignores empty values so required decides', () => {
      expect(validator(new FormControl('   '))).toBeNull();
    });
    it('reports the trimmed length', () => {
      expect(validator(new FormControl('  abc  '))).toEqual({
        minlength: { requiredLength: 5, actualLength: 3 },
      });
      expect(validator(new FormControl('  abcde  '))).toBeNull();
    });
  });

  describe('httpUrlValidator', () => {
    it('allows empty values and valid http/https URLs', () => {
      expect(httpUrlValidator(new FormControl(''))).toBeNull();
      expect(httpUrlValidator(new FormControl('https://example.org/path'))).toBeNull();
      expect(httpUrlValidator(new FormControl('http://localhost:8080'))).toBeNull();
    });
    it('rejects non-http protocols and malformed URLs', () => {
      expect(httpUrlValidator(new FormControl('ftp://example.org'))).toEqual({ url: true });
      expect(httpUrlValidator(new FormControl('not a url'))).toEqual({ url: true });
    });
  });

  describe('dateRangeValidator', () => {
    it('accepts a valid range or missing bounds', () => {
      const group = new FormGroup({
        startDate: new FormControl('2026-01-01'),
        goLiveDate: new FormControl('2026-06-01'),
      });
      expect(dateRangeValidator(group)).toBeNull();
      const partial = new FormGroup({ startDate: new FormControl('2026-01-01'), goLiveDate: new FormControl('') });
      expect(dateRangeValidator(partial)).toBeNull();
    });
    it('rejects goLiveDate before startDate', () => {
      const group = new FormGroup({
        startDate: new FormControl('2026-06-01'),
        goLiveDate: new FormControl('2026-01-01'),
      });
      expect(dateRangeValidator(group)).toEqual({ dateRange: true });
    });
  });

  describe('allowedFileValidator', () => {
    const validator = allowedFileValidator(['pdf', 'PNG'], 1);

    it('accepts empty controls and allowed files under the size limit', () => {
      expect(validator(new FormControl(null))).toBeNull();
      expect(validator(new FormControl(fileOf('report.PDF', 1024)))).toBeNull();
      expect(validator(new FormControl(fileOf('shot.png', 1024)))).toBeNull();
    });

    it('rejects disallowed extensions case-insensitively', () => {
      const result = validator(new FormControl(fileOf('script.exe', 10)));
      expect(result?.['fileType']).toBeTruthy();
    });

    it('rejects files larger than the limit', () => {
      const result = validator(new FormControl(fileOf('big.pdf', 2 * 1024 * 1024)));
      expect(result?.['fileSize']).toBeTruthy();
    });
  });
});
