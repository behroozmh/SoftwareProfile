export interface SoftwareRequest {
  nameFa: string;
  nameEn?: string | null;
  description?: string | null;
  ownerUnit?: string | null;
  productOwner?: string | null;
  projectManager?: string | null;
  technicalManager?: string | null;
  productionTeam?: string | null;
  startDate?: string | null;
  goLiveDate?: string | null;
  lifecycleStatus?: string | null;
  importanceLevel?: string | null;
  sensitivityLevel?: string | null;
  businessGroup?: string | null;
}

export interface SoftwareResponse extends SoftwareRequest {
  id: string;
  code: string;
  isActive?: boolean;
  version?: number;
  createdBy?: string | null;
  createdDate?: string | null;
  lastModifiedBy?: string | null;
  lastModifiedDate?: string | null;
}

export interface SoftwareVersionRequest {
  versionNumber: string;
  releaseDate?: string | null;
  changesSummary?: string | null;
  lifecycleStatus?: string | null;
}

export interface SoftwareVersionResponse extends SoftwareVersionRequest {
  id: string;
  softwareId: string;
  isActive?: boolean;
  createdBy?: string | null;
  createdDate?: string | null;
}

export interface SoftwareListParams {
  name?: string;
  ownerUnit?: string;
  lifecycleStatus?: string;
  page?: number;
  size?: number;
  [key: string]: string | number | boolean | null | undefined;
}

export const LIFECYCLE_STATUSES = [
  'پیشنهادی',
  'در حال تحلیل',
  'در حال طراحی',
  'در حال توسعه',
  'آماده بهره‌برداری',
  'عملیاتی',
  'در حال نگهداری',
  'در حال بازطراحی',
  'متوقف‌شده',
  'بازنشسته',
] as const;

export const IMPORTANCE_LEVELS = [
  { value: 'LOW', label: 'کم' },
  { value: 'MEDIUM', label: 'متوسط' },
  { value: 'HIGH', label: 'زیاد' },
  { value: 'CRITICAL', label: 'بحرانی' },
] as const;

export const SENSITIVITY_LEVELS = [
  { value: 'LOW', label: 'کم' },
  { value: 'MEDIUM', label: 'متوسط' },
  { value: 'HIGH', label: 'زیاد' },
] as const;

export function levelLabel(
  value: string | null | undefined,
  options: readonly { value: string; label: string }[],
): string {
  if (!value) {
    return '—';
  }
  return options.find((item) => item.value === value)?.label ?? value;
}
