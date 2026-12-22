import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DownloadResult } from '../models/api.model';
import { DocumentVersion, SoftwareDocument } from '../models/document.model';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class DocumentService {
  private readonly api = inject(ApiService);

  listBySoftware(softwareId: string): Observable<SoftwareDocument[]> {
    return this.api.get<SoftwareDocument[]>('/v1/documents', { softwareId });
  }

  upload(softwareId: string, title: string, documentType: string | null, file: File): Observable<SoftwareDocument> {
    const formData = new FormData();
    formData.append('softwareId', softwareId);
    formData.append('title', title);
    if (documentType) {
      formData.append('documentType', documentType);
    }
    formData.append('file', file);
    return this.api.postForm<SoftwareDocument>('/v1/documents/upload', formData);
  }

  addVersion(documentId: string, file: File): Observable<DocumentVersion> {
    const formData = new FormData();
    formData.append('file', file);
    return this.api.postForm<DocumentVersion>(`/v1/documents/${documentId}/versions`, formData);
  }

  versions(documentId: string): Observable<DocumentVersion[]> {
    return this.api.get<DocumentVersion[]>(`/v1/documents/${documentId}/versions`);
  }

  download(documentId: string, version?: number): Observable<DownloadResult> {
    return this.api.download(`/v1/documents/${documentId}/download`, version ? { version } : undefined);
  }

  approve(documentId: string): Observable<SoftwareDocument> {
    return this.api.put<SoftwareDocument>(`/v1/documents/${documentId}/approve`, {});
  }
}
