export interface ChecklistOption {
  id: string;
  optionText: string;
  score?: number | null;
  displayOrder?: number | null;
}

export interface ChecklistQuestion {
  id: string;
  categoryId?: string;
  questionText: string;
  answerType: string;
  isRequired?: boolean;
  weight?: number | null;
  acceptanceCriteria?: string | null;
  responsibleRole?: string | null;
  dependsOnQuestionId?: string | null;
  displayOrder?: number | null;
  options: ChecklistOption[];
}

export interface ChecklistCategory {
  id: string;
  code?: string | null;
  title: string;
  description?: string | null;
  displayOrder?: number | null;
  questions: ChecklistQuestion[];
}

export interface ChecklistTemplateSummary {
  id: string;
  title: string;
  description?: string | null;
  version?: number | null;
  isActive?: boolean;
  createdDate?: string | null;
  lastModifiedDate?: string | null;
}

export interface ChecklistTemplateDetail {
  id: string;
  templateVersionId: string;
  versionNumber: number;
  title: string;
  description?: string | null;
  isActive?: boolean;
  createdDate?: string | null;
  categories: ChecklistCategory[];
}

export interface ChecklistTemplateVersion {
  id: string;
  templateId: string;
  versionNumber: number;
  description?: string | null;
  isActive?: boolean;
  createdDate?: string | null;
  categories: ChecklistCategory[];
}

export interface ChecklistTemplateRequest {
  title: string;
  description?: string | null;
  categories: {
    code?: string | null;
    title: string;
    description?: string | null;
    displayOrder?: number;
    questions: {
      questionText: string;
      answerType: string;
      isRequired?: boolean;
      weight?: number;
      acceptanceCriteria?: string | null;
      responsibleRole?: string | null;
      displayOrder?: number;
      options?: { optionText: string; score?: number | null; displayOrder?: number }[];
    }[];
  }[];
}

export interface ChecklistInstance {
  id: string;
  softwareId: string;
  templateId?: string | null;
  templateVersionId?: string | null;
  versionNumber?: number | null;
  status?: string | null;
  totalScore?: number | null;
  assessedBy?: string | null;
  assessedDate?: string | null;
  approvedBy?: string | null;
  approvedDate?: string | null;
  createdDate?: string | null;
  lastModifiedDate?: string | null;
}

export interface ChecklistInstanceRequest {
  softwareId: string;
  templateId?: string | null;
  templateVersionId?: string | null;
}

export interface ChecklistResponse {
  id: string;
  instanceId: string;
  questionId: string;
  answerText?: string | null;
  answerFile?: string | null;
  status?: string | null;
  score?: number | null;
  assessedBy?: string | null;
  assessedDate?: string | null;
  createdDate?: string | null;
  lastModifiedDate?: string | null;
}

export interface ChecklistResponseRequest {
  questionId: string;
  answerText?: string | null;
  answerFile?: string | null;
  status?: string | null;
  score?: number | null;
}

export interface ChecklistEvidence {
  id: string;
  responseId: string;
  documentVersionId?: string | null;
  fileName: string;
  fileType?: string | null;
  fileSize?: number | null;
  description?: string | null;
  uploadedBy?: string | null;
  uploadedDate?: string | null;
}

export interface CategoryScore {
  categoryId: string;
  categoryCode?: string | null;
  categoryTitle: string;
  score: number;
  totalWeight: number;
  questionCount: number;
}

export interface ChecklistScore {
  instanceId: string;
  overallScore: number;
  totalWeight: number;
  status?: string | null;
  categoryScores: CategoryScore[];
}

export const CHECKLIST_STATUSES = [
  'تکمیل نشده',
  'در حال تکمیل',
  'تکمیل شده',
  'نیازمند اصلاح',
  'تأیید شده',
  'نامرتبط',
] as const;

export const DONE_CHECKLIST_STATUSES: readonly string[] = ['تکمیل شده', 'تأیید شده', 'نامرتبط'];

export const ANSWER_TYPES: { value: string; label: string }[] = [
  { value: 'boolean', label: 'بله / خیر' },
  { value: 'choice', label: 'انتخابی' },
  { value: 'text_short', label: 'متن کوتاه' },
  { value: 'text_long', label: 'متن بلند' },
  { value: 'number', label: 'عدد' },
  { value: 'score', label: 'امتیاز (۰ تا ۱۰۰)' },
  { value: 'date', label: 'تاریخ' },
  { value: 'file', label: 'فایل' },
  { value: 'link', label: 'پیوند' },
  { value: 'table', label: 'جدول' },
];

export function answerTypeLabel(type: string | null | undefined): string {
  if (!type) {
    return '—';
  }
  return ANSWER_TYPES.find((item) => item.value === type.toLowerCase())?.label ?? type;
}
