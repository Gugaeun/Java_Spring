import type { CalendarDay } from '../types/moneyflow';
import { compactWon, won } from '../utils/format';

interface Props {
  year: number;
  month: number;
  data: CalendarDay[];
}

const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토'];

export default function CalendarPage({ year, month, data }: Props) {
  const byDate = new Map(data.map((d) => [d.date, d]));
  const firstWeekday = new Date(year, month - 1, 1).getDay();
  const daysInMonth = new Date(year, month, 0).getDate();

  const today = new Date();
  const isToday = (day: number) =>
    today.getFullYear() === year && today.getMonth() + 1 === month && today.getDate() === day;

  // 앞쪽 빈칸(null) + 1일~말일
  const cells: (number | null)[] = [
    ...Array.from({ length: firstWeekday }, () => null),
    ...Array.from({ length: daysInMonth }, (_, i) => i + 1),
  ];

  const keyOf = (day: number) => `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
  const totalIncome = data.reduce((s, d) => s + d.income, 0);
  const totalExpense = data.reduce((s, d) => s + d.expense, 0);

  return (
    <section className="card">
      <div className="card-head">
        <h3>{year}년 {month}월 캘린더</h3>
        <div className="cal-summary">
          <div>수입 <strong className="income num">+{won(totalIncome)}</strong></div>
          <div>지출 <strong className="expense num">-{won(totalExpense)}</strong></div>
        </div>
      </div>

      <div className="cal-head">
        {WEEKDAYS.map((w) => <div key={w}>{w}</div>)}
      </div>

      <div className="cal-grid">
        {cells.map((day, idx) => {
          if (day === null) return <div key={`blank-${idx}`} className="cal-cell blank" />;
          const d = byDate.get(keyOf(day));
          return (
            <div key={day} className={`cal-cell ${d ? 'has-data' : ''} ${isToday(day) ? 'today' : ''}`}>
              <div className="cal-day">{day}</div>
              {d && d.income > 0 && (
                <div className="cal-line income num" title={won(d.income)}>
                  +<span className="full">{d.income.toLocaleString()}</span><span className="short">{compactWon(d.income)}</span>
                </div>
              )}
              {d && d.expense > 0 && (
                <div className="cal-line expense num" title={won(d.expense)}>
                  -<span className="full">{d.expense.toLocaleString()}</span><span className="short">{compactWon(d.expense)}</span>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </section>
  );
}
