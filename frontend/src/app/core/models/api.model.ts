export interface PageMeta {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ApiResponse<T> {
  success: boolean;
  timestamp?: string;
  traceId?: string;
  data: T;
  pagination?: PageMeta;
  errors?: string[] | null;
}

export interface PageResult<T> {
  items: T[];
  pagination: PageMeta;
}

export interface DownloadResult {
  blob: Blob;
  fileName: string;
}
