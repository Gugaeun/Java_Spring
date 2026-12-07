import { BarChart, Bar, XAxis, YAxis, Tooltip, Legend, CartesianGrid, ResponsiveContainer } from 'recharts';
import { ChartColumn } from 'lucide-react';
import type { TrendPoint } from '../types/moneyflow';
import { compactWon, won } from '../utils/format';

interface Props {
  trends: TrendPoint[];
}

export default function StatisticsPage({ trends }: Props) {
  return (
    <section className="card">
      <div className="card-head">
        <h3>최근 6개월 수입 · 지출 추이</h3>
      </div>

      {trends.length === 0 ? (
        <div className="empty">
          <ChartColumn size={36} />
          <span>표시할 거래 내역이 없어요.</span>
        </div>
      ) : (
        <div style={{ width: '100%', height: 340 }}>
          <ResponsiveContainer>
            <BarChart data={trends} margin={{ top: 8, right: 8, left: 0, bottom: 0 }} barGap={6}>
              <CartesianGrid vertical={false} stroke="#e7e9f0" />
              <XAxis dataKey="ym" tickLine={false} axisLine={false} tick={{ fill: '#6b7280', fontSize: 12 }} />
              <YAxis width={56} tickLine={false} axisLine={false} tick={{ fill: '#6b7280', fontSize: 12 }} tickFormatter={compactWon} />
              <Tooltip formatter={(v) => won(Number(v))} cursor={{ fill: '#f3f4f6' }} />
              <Legend iconType="circle" />
              <Bar dataKey="income" name="수입" fill="#2563eb" radius={[6, 6, 0, 0]} maxBarSize={44} />
              <Bar dataKey="expense" name="지출" fill="#e11d48" radius={[6, 6, 0, 0]} maxBarSize={44} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}
    </section>
  );
}
