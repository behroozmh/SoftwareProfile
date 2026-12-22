export interface UserResponse {
  id: string;
  username: string;
  email?: string | null;
  displayName?: string | null;
  isActive?: boolean;
  roles: string[];
}

export interface LoginRequest {
  token?: string;
  username?: string;
}

export interface RoleResponse {
  id: string;
  code: string;
  nameFa: string;
  description?: string | null;
  isActive?: boolean;
}

export const APP_ROLES = [
  'ADMIN',
  'SOFTWARE_OWNER',
  'ARCHITECT',
  'ANALYST',
  'SECURITY_EXPERT',
  'QA_MANAGER',
  'VIEWER',
] as const;

export const ROLE_LABELS: Record<string, string> = {
  ADMIN: 'مدیر سامانه',
  SOFTWARE_OWNER: 'مالک نرم‌افزار',
  ARCHITECT: 'معمار',
  ANALYST: 'تحلیل‌گر',
  SECURITY_EXPERT: 'کارشناس امنیت',
  QA_MANAGER: 'مدیر تضمین کیفیت',
  VIEWER: 'بازدیدکننده',
};
