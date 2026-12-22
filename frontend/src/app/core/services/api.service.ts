import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, DownloadResult, PageResult } from '../models/api.model';

export type QueryValue = string | number | boolean | null | undefined;

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiBaseUrl.replace(/\/$/, '');

  url(path: string): string {
    if (/^https?:\/\//i.test(path)) {
      return path;
    }
    const normalized = path.startsWith('/') ? path : `/${path}`;
    return `${this.baseUrl}${normalized}`;
  }

  get<T>(path: string, params?: Record<string, QueryValue>): Observable<T> {
    return this.http
      .get<ApiResponse<T>>(this.url(path), { params: this.toParams(params) })
      .pipe(map((response) => this.unwrap(response)));
  }

  getPage<T>(path: string, params?: Record<string, QueryValue>): Observable<PageResult<T>> {
    return this.http
      .get<ApiResponse<T[]>>(this.url(path), { params: this.toParams(params) })
      .pipe(
        map((response) => {
          const items = this.unwrap(response);
          const pagination = response.pagination ?? {
            page: 0,
            size: items.length,
            totalElements: items.length,
            totalPages: 1,
          };
          return { items, pagination };
        }),
      );
  }

  post<T>(path: string, body: unknown): Observable<T> {
    return this.http
      .post<ApiResponse<T>>(this.url(path), body)
      .pipe(map((response) => this.unwrap(response)));
  }

  postForm<T>(path: string, formData: FormData): Observable<T> {
    return this.http
      .post<ApiResponse<T>>(this.url(path), formData)
      .pipe(map((response) => this.unwrap(response)));
  }

  put<T>(path: string, body: unknown): Observable<T> {
    return this.http
      .put<ApiResponse<T>>(this.url(path), body)
      .pipe(map((response) => this.unwrap(response)));
  }

  delete(path: string): Observable<void> {
    return this.http.delete<void>(this.url(path));
  }

  download(path: string, params?: Record<string, QueryValue>): Observable<DownloadResult> {
    return this.http
      .get(this.url(path), {
        params: this.toParams(params),
        observe: 'response',
        responseType: 'blob',
      })
      .pipe(
        map((response: HttpResponse<Blob>) => ({
          blob: response.body ?? new Blob(),
          fileName: this.fileNameFromResponse(response) ?? 'download',
        })),
      );
  }

  private unwrap<T>(response: ApiResponse<T>): T {
    if (!response.success) {
      const message = response.errors?.join('، ') || 'پاسخ ناموفق از سرور دریافت شد.';
      throw new Error(message);
    }
    return response.data;
  }

  private toParams(params?: Record<string, QueryValue>): HttpParams {
    let httpParams = new HttpParams();
    if (!params) {
      return httpParams;
    }
    for (const [key, value] of Object.entries(params)) {
      if (value !== null && value !== undefined && value !== '') {
        httpParams = httpParams.set(key, String(value));
      }
    }
    return httpParams;
  }

  private fileNameFromResponse(response: HttpResponse<Blob>): string | null {
    const disposition = response.headers.get('Content-Disposition');
    if (!disposition) {
      return null;
    }
    const utf8Match = /filename\*=UTF-8''([^;]+)/i.exec(disposition);
    if (utf8Match?.[1]) {
      try {
        return decodeURIComponent(utf8Match[1]);
      } catch {
        return utf8Match[1];
      }
    }
    const simpleMatch = /filename="?([^";]+)"?/i.exec(disposition);
    return simpleMatch?.[1] ?? null;
  }
}
