import { ChecklistOption } from '../models/checklist.model';

export interface AutoScoreResult {
  /** Whether the answer type produces a score that can be derived automatically. */
  applies: boolean;
  /** Derived score, or null when the answer is empty / not derivable. */
  score: number | null;
}

const AUTO_SCORE_TYPES = new Set(['boolean', 'choice', 'select', 'multiple_choice', 'number', 'score']);
const TRUTHY_BOOLEAN_ANSWERS = new Set(['بله', 'true', 'yes', '1']);

export function isAutoScoreAnswerType(answerType: string | null | undefined): boolean {
  return AUTO_SCORE_TYPES.has((answerType ?? '').toLowerCase());
}

/**
 * Mirrors the backend scoring contract for answers that can be converted to a
 * 0..100 score on the client: boolean yes => 100 / no => 0, choice => option
 * score, number/score => numeric value. Other answer types are manual.
 */
export function computeAutoScore(
  answerType: string | null | undefined,
  options: readonly ChecklistOption[],
  answerText: string,
): AutoScoreResult {
  const type = (answerType ?? '').toLowerCase();
  if (!AUTO_SCORE_TYPES.has(type)) {
    return { applies: false, score: null };
  }
  const answer = answerText.trim();
  if (!answer) {
    return { applies: true, score: null };
  }
  if (type === 'boolean') {
    return {
      applies: true,
      score: TRUTHY_BOOLEAN_ANSWERS.has(answer.toLowerCase()) ? 100 : 0,
    };
  }
  if (type === 'choice' || type === 'select' || type === 'multiple_choice') {
    const option = options.find(
      (item) => (item.optionText ?? '').trim().toLowerCase() === answer.toLowerCase(),
    );
    return { applies: true, score: option?.score ?? null };
  }
  const numeric = Number(answer);
  return { applies: true, score: Number.isFinite(numeric) ? numeric : null };
}
