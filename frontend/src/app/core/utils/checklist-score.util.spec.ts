import { computeAutoScore, isAutoScoreAnswerType } from './checklist-score.util';

const options = [
  { id: 'o1', optionText: 'کامل', score: 100 },
  { id: 'o2', optionText: 'ناقص', score: 50 },
  { id: 'o3', optionText: 'بدون امتیاز', score: null },
];

describe('checklist scoring helpers', () => {
  it('identifies auto-scored answer types', () => {
    expect(isAutoScoreAnswerType('boolean')).toBe(true);
    expect(isAutoScoreAnswerType('CHOICE')).toBe(true);
    expect(isAutoScoreAnswerType('score')).toBe(true);
    expect(isAutoScoreAnswerType('text_long')).toBe(false);
    expect(isAutoScoreAnswerType(null)).toBe(false);
  });

  it('maps boolean answers to 100 or 0', () => {
    expect(computeAutoScore('boolean', [], 'بله')).toEqual({ applies: true, score: 100 });
    expect(computeAutoScore('boolean', [], 'خیر')).toEqual({ applies: true, score: 0 });
    expect(computeAutoScore('boolean', [], '')).toEqual({ applies: true, score: null });
  });

  it('maps choice answers to the selected option score', () => {
    expect(computeAutoScore('choice', options, 'کامل')).toEqual({ applies: true, score: 100 });
    expect(computeAutoScore('choice', options, 'ناقص')).toEqual({ applies: true, score: 50 });
    expect(computeAutoScore('choice', options, 'بدون امتیاز')).toEqual({ applies: true, score: null });
    expect(computeAutoScore('choice', options, 'ناموجود')).toEqual({ applies: true, score: null });
  });

  it('uses numeric answers for number and score types', () => {
    expect(computeAutoScore('score', [], '85.5')).toEqual({ applies: true, score: 85.5 });
    expect(computeAutoScore('number', [], '12')).toEqual({ applies: true, score: 12 });
    expect(computeAutoScore('number', [], 'abc')).toEqual({ applies: true, score: null });
  });

  it('does not apply to manual answer types', () => {
    expect(computeAutoScore('text_long', [], 'توضیح')).toEqual({ applies: false, score: null });
    expect(computeAutoScore('file', [], 'file.pdf')).toEqual({ applies: false, score: null });
    expect(computeAutoScore('link', [], 'https://example.org')).toEqual({ applies: false, score: null });
  });
});
