import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DownloadResult, PageResult } from '../models/api.model';
import {
  ChecklistEvidence,
  ChecklistInstance,
  ChecklistInstanceRequest,
  ChecklistResponse,
  ChecklistResponseRequest,
  ChecklistScore,
  ChecklistTemplateDetail,
  ChecklistTemplateRequest,
  ChecklistTemplateSummary,
  ChecklistTemplateVersion,
} from '../models/checklist.model';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class ChecklistService {
  private readonly api = inject(ApiService);

  listTemplates(page = 0, size = 20): Observable<PageResult<ChecklistTemplateSummary>> {
    return this.api.getPage<ChecklistTemplateSummary>('/v1/checklist/templates', { page, size });
  }

  getTemplate(id: string): Observable<ChecklistTemplateDetail> {
    return this.api.get<ChecklistTemplateDetail>(`/v1/checklist/templates/${id}`);
  }

  createTemplate(request: ChecklistTemplateRequest): Observable<ChecklistTemplateDetail> {
    return this.api.post<ChecklistTemplateDetail>('/v1/checklist/templates', request);
  }

  templateVersions(id: string): Observable<ChecklistTemplateVersion[]> {
    return this.api.get<ChecklistTemplateVersion[]>(`/v1/checklist/templates/${id}/versions`);
  }

  createTemplateVersion(id: string, description: string | null): Observable<ChecklistTemplateVersion> {
    return this.api.post<ChecklistTemplateVersion>(`/v1/checklist/templates/${id}/versions`, { description });
  }

  listInstances(softwareId: string): Observable<ChecklistInstance[]> {
    return this.api.get<ChecklistInstance[]>('/v1/checklist/instances', { softwareId });
  }

  createInstance(request: ChecklistInstanceRequest): Observable<ChecklistInstance> {
    return this.api.post<ChecklistInstance>('/v1/checklist/instances', request);
  }

  listResponses(instanceId: string): Observable<ChecklistResponse[]> {
    return this.api.get<ChecklistResponse[]>(`/v1/checklist/instances/${instanceId}/responses`);
  }

  upsertResponse(instanceId: string, request: ChecklistResponseRequest): Observable<ChecklistResponse> {
    return this.api.post<ChecklistResponse>(`/v1/checklist/instances/${instanceId}/responses`, request);
  }

  uploadEvidence(responseId: string, file: File, description: string | null): Observable<ChecklistEvidence> {
    const formData = new FormData();
    formData.append('file', file);
    if (description) {
      formData.append('description', description);
    }
    return this.api.postForm<ChecklistEvidence>(`/v1/checklist/responses/${responseId}/evidence`, formData);
  }

  downloadEvidence(evidenceId: string): Observable<DownloadResult> {
    return this.api.download(`/v1/checklist/evidence/${evidenceId}/download`);
  }

  getScore(instanceId: string): Observable<ChecklistScore> {
    return this.api.get<ChecklistScore>(`/v1/checklist/instances/${instanceId}/score`);
  }
}
