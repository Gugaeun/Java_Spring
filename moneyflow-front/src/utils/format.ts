/** 12,000원 */
export const won = (n: number): string => `${n.toLocaleString('ko-KR')}원`;

/** 차트 축용 축약 표기: 35만, 1.2억 */
export const compactWon = (n: number): string => {
  const abs = Math.abs(n);
  if (abs >= 100_000_000) return `${(n / 100_000_000).toFixed(1)}억`;
  if (abs >= 10_000) return `${(Math.round((n / 10_000) * 10) / 10).toLocaleString('ko-KR')}만`;
  return n.toLocaleString('ko-KR');
};

/** 카테고리 색(#RRGGBB)을 옅은 배경색으로 */
export const softColor = (hex: string): string => (/^#[0-9a-fA-F]{6}$/.test(hex) ? `${hex}1f` : '#f3f4f6');
