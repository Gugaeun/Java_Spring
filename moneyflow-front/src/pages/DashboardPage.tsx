import type { ReactNode } from 'react';
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer } from 'recharts';
import { TrendingUp, TrendingDown, PiggyBank, ChartPie } from 'lucide-react';
import type { CategoryStat, Summary } from '../types/moneyflow';
import { won } from '../utils/format';

interface Props {
  summary: Summary | undefined;
  catStats: CategoryStat[];
}

function Kpi({ icon, tone, label, value }: { icon: ReactNode; tone: 'income' | 'expense' | 'net'; label: string; value: string }) {
  return (
    <div className="card kpi">
      <div className={`kpi-icon ${tone}`}>{icon}</div>
      <div>
        <div className="kpi-label">{label}</div>
        <div className={`kpi-value num ${tone === 'net' ? '' : tone}`}>{value}</div>
      </div>
    </div>
  );
}

export default function DashboardPage({ summary, catStats }: Props) {
  if (!summary) {
    return <div className="empty">불러오는 중...</div>;
  }

  const rate = summary.budgetUsageRate;
  const state = rate > 100 ? 'over' : rate >= 80 ? 'warn' : 'ok';
  const badgeLabel = state === 'over' ? '예산 초과' : state === 'warn' ? '주의' : '여유';
  const remaining = summary.targetBudget - summary.totalExpense;
  const totalExpense = catStats.reduce((sum, c) => sum + c.value, 0);

  return (
    <div className="stack">
      <div className="kpi-grid">
        <Kpi tone="income" icon={<TrendingUp size={22} />} label="총수입" value={`+${won(summary.totalIncome)}`} />
        <Kpi tone="expense" icon={<TrendingDown size={22} />} label="총지출" value={`-${won(summary.totalExpense)}`} />
        <Kpi tone="net" icon={<PiggyBank size={22} />} label="순수익" value={won(summary.netIncome)} />
      </div>

      <section className="card">
        <div className="card-head">
          <h3>월 예산 소진율</h3>
          {summary.targetBudget > 0 && <span className={`badge badge-${state}`}>{badgeLabel} · {rate}%</span>}
        </div>

        {summary.targetBudget > 0 ? (
          <>
            <div className="progress" role="progressbar" aria-valuenow={Math.min(rate, 100)} aria-valuemin={0} aria-valuemax={100}>
              <div className={`progress-bar ${state}`} style={{ width: `${Math.min(rate, 100)}%` }} />
            </div>
            <div className="budget-meta">
              <span><strong className="num">{won(summary.totalExpense)}</strong> 사용</span>
              <span>예산 <strong className="num">{won(summary.targetBudget)}</strong></span>
            </div>
            <p className={`budget-msg ${remaining < 0 ? 'expense' : 'muted'}`}>
              {remaining < 0 ? `예산을 ${won(-remaining)} 초과했어요.` : `예산이 ${won(remaining)} 남았어요.`}
            </p>
          </>
        ) : (
          <p className="muted">이번 달 예산이 아직 없어요. <strong>기초 설정</strong> 탭에서 목표 예산을 등록해 보세요.</p>
        )}
      </section>

      <section className="card">
        <div className="card-head">
          <h3>카테고리별 지출 비중</h3>
        </div>

        {catStats.length === 0 ? (
          <div className="empty">
            <ChartPie size={36} />
            <span>이번 달 지출 내역이 없어요.</span>
          </div>
        ) : (
          <div className="donut-wrap">
            <div className="donut">
              <ResponsiveContainer width="100%" height={230}>
                <PieChart>
                  <Pie data={catStats} dataKey="value" nameKey="name" innerRadius={66} outerRadius={98} paddingAngle={2} stroke="none">
                    {catStats.map((entry) => (
                      <Cell key={entry.name} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip formatter={(v) => won(Number(v))} />
                </PieChart>
              </ResponsiveContainer>
              <div className="donut-center">
                <span>총 지출</span>
                <strong className="num">{won(totalExpense)}</strong>
              </div>
            </div>

            <ul className="legend">
              {catStats.map((c) => (
                <li key={c.name}>
                  <span className="dot" style={{ background: c.color }} />
                  <span>{c.name}</span>
                  <span className="num">{won(c.value)}</span>
                  <span className="pct num">{totalExpense > 0 ? Math.round((c.value / totalExpense) * 100) : 0}%</span>
                </li>
              ))}
            </ul>
          </div>
        )}
      </section>
    </div>
  );
}
