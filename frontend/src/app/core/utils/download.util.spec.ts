import { triggerBrowserDownload } from './download.util';

describe('triggerBrowserDownload', () => {
  let anchor: HTMLAnchorElement | null;
  let createObjectURLMock: ReturnType<typeof vi.fn>;
  let revokeObjectURLMock: ReturnType<typeof vi.fn>;
  let clickSpy: ReturnType<typeof vi.spyOn>;

  beforeEach(() => {
    vi.useFakeTimers();
    anchor = null;
    createObjectURLMock = vi.fn(() => 'blob:test-url');
    revokeObjectURLMock = vi.fn();
    Object.defineProperty(URL, 'createObjectURL', {
      value: createObjectURLMock,
      writable: true,
      configurable: true,
    });
    Object.defineProperty(URL, 'revokeObjectURL', {
      value: revokeObjectURLMock,
      writable: true,
      configurable: true,
    });
    clickSpy = vi
      .spyOn(HTMLAnchorElement.prototype, 'click')
      .mockImplementation(function (this: HTMLAnchorElement) {
        anchor = this;
      });
  });

  afterEach(() => {
    vi.useRealTimers();
    vi.restoreAllMocks();
  });

  it('creates a temporary link, clicks it, and revokes the object URL later', () => {
    const blob = new Blob(['content'], { type: 'text/plain' });

    triggerBrowserDownload({ blob, fileName: 'report.xlsx' });

    expect(createObjectURLMock).toHaveBeenCalledWith(blob);
    expect(clickSpy).toHaveBeenCalledTimes(1);
    expect(anchor).not.toBeNull();
    expect(anchor?.href).toContain('blob:test-url');
    expect(anchor?.download).toBe('report.xlsx');
    expect(anchor?.style.display).toBe('none');
    expect(document.body.contains(anchor)).toBe(false);
    expect(revokeObjectURLMock).not.toHaveBeenCalled();

    vi.advanceTimersByTime(1000);

    expect(revokeObjectURLMock).toHaveBeenCalledWith('blob:test-url');
  });

  it('falls back to the default download name when filename is empty', () => {
    triggerBrowserDownload({ blob: new Blob(['x']), fileName: '' });

    expect(anchor?.download).toBe('download');
  });
});
