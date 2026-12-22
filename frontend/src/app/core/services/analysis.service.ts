import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AnalysisDocumentLinkRequest,
  AnalysisDocumentLinkResponse,
  AnalysisOverview,
  AnalysisSection,
} from '../models/analysis.model';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class AnalysisService {
  private readonly api = inject(ApiService);

  getOverview(softwareId: string): Observable<AnalysisOverview> {
    return this.api.get<AnalysisOverview>(`/v1/analysis/${softwareId}`);
  }

  updateSection(softwareId: string, category: string, content: string | null): Observable<AnalysisSection> {
    return this.api.put<AnalysisSection>(`/v1/analysis/${softwareId}/${category}`, { content });
  }

  linkDocument(softwareId: string, request: AnalysisDocumentLinkRequest): Observable<AnalysisDocumentLinkResponse> {
    return this.api.post<AnalysisDocumentLinkResponse>(`/v1/analysis/${softwareId}/documents`, request);
  }
}
