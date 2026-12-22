export interface DocumentVersion {
  id: string;
  documentId?: string | null;
  fileName: string;
  fileType?: string | null;
  fileSize?: number | null;
  versionNumber?: number | null;
  uploadedBy?: string | null;
  uploadedDate?: string | null;
  isActive?: boolean;
}

export interface SoftwareDocument {
  id: string;
  softwareId: string;
  title: string;
  documentType?: string | null;
  uploadedBy?: string | null;
  uploadDate?: string | null;
  approvedBy?: string | null;
  approvedDate?: string | null;
  isActive?: boolean;
  latestVersion?: DocumentVersion | null;
}
