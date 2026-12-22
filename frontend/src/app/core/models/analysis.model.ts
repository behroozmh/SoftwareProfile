export interface AnalysisSection {
  category: string;
  title: string;
  content?: string | null;
  updatedBy?: string | null;
  updatedDate?: string | null;
  documentIds: string[];
}

export interface AnalysisOverview {
  softwareId: string;
  sections: AnalysisSection[];
}

export interface AnalysisDocumentLinkResponse {
  id: string;
  softwareId: string;
  category: string;
  documentId: string;
  createdDate?: string | null;
}

export interface AnalysisUpdateRequest {
  content: string | null;
}

export interface AnalysisDocumentLinkRequest {
  category: string;
  documentId: string;
}

export const ANALYSIS_CATEGORY_META: Record<string, { label: string; icon: string; hint: string }> = {
  BA: { label: 'شناخت کسب‌وکار', icon: '🏢', hint: 'اهداف، دامنه و فرآیندهای کلان کسب‌وکار' },
  RE: { label: 'تحلیل نیازمندی‌ها', icon: '📋', hint: 'نیازمندی‌های عملکردی و غیرعملکردی' },
  PR: { label: 'تحلیل فرآیندها', icon: '🔁', hint: 'جریان‌های کاری و سناریوهای کاربر' },
  AR: { label: 'طراحی معماری', icon: '🏗️', hint: 'معماری نرم‌افزار، لایه‌ها و تصمیم‌های معماری' },
  MD: { label: 'طراحی ماژول‌ها', icon: '🧩', hint: 'تقسیم ماژول‌ها و مسئولیت‌ها' },
  DB: { label: 'طراحی پایگاه داده', icon: '🗄️', hint: 'موجودیت‌ها، روابط و راهبرد ذخیره‌سازی' },
  AP: { label: 'طراحی API', icon: '🔌', hint: 'سرویس‌ها، قراردادها و یکپارچگی‌ها' },
  SE: { label: 'طراحی امنیت', icon: '🛡️', hint: 'احراز هویت، مجوزها و ملاحظات امنیتی' },
  UI: { label: 'طراحی UI', icon: '🎨', hint: 'تجربه کاربری، صفحات و استانداردهای ظاهری' },
  TS: { label: 'طراحی تست', icon: '✅', hint: 'راهبرد تست، سناریوها و معیار پذیرش' },
  DE: { label: 'طراحی استقرار', icon: '🚀', hint: 'محیط‌ها، زیرساخت و فرآیند انتشار' },
};
