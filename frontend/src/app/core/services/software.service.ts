import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { PageResult } from '../models/api.model';
import {
  SoftwareListParams,
  SoftwareRequest,
  SoftwareResponse,
  SoftwareVersionRequest,
  SoftwareVersionResponse,
} from '../models/software.model';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class SoftwareService {
  private readonly api = inject(ApiService);

  list(params: SoftwareListParams = {}): Observable<PageResult<SoftwareResponse>> {
    return this.api.getPage<SoftwareResponse>('/v1/software', params);
  }

  get(id: string): Observable<SoftwareResponse> {
    return this.api.get<SoftwareResponse>(`/v1/software/${id}`);
  }

  create(request: SoftwareRequest): Observable<SoftwareResponse> {
    return this.api.post<SoftwareResponse>('/v1/software', request);
  }

  update(id: string, request: SoftwareRequest): Observable<SoftwareResponse> {
    return this.api.put<SoftwareResponse>(`/v1/software/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.api.delete(`/v1/software/${id}`);
  }

  versions(id: string): Observable<SoftwareVersionResponse[]> {
    return this.api.get<SoftwareVersionResponse[]>(`/v1/software/${id}/versions`);
  }

  addVersion(id: string, request: SoftwareVersionRequest): Observable<SoftwareVersionResponse> {
    return this.api.post<SoftwareVersionResponse>(`/v1/software/${id}/versions`, request);
  }

  listPeriodicReviews(): Observable<PageResult<PeriodicReviewItem>> {
    return this.api.getPage<PeriodicReviewItem>('/v1/software/periodic-reviews');
  }
}

export interface PeriodicReviewItem {
  id: string;
  softwareName: string;
  lastReviewDate?: string | null;
  nextReviewDate?: string | null;
  status: string;
}
