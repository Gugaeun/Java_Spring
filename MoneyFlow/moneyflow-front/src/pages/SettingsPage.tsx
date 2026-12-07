import { useState } from 'react';
import { Check } from 'lucide-react';
import { api, getErrorMessage } from '../api/client';
import { won } from '../utils/format';

interface Props {
  year: number;
  month: number;
  currentBudget: number;
  onSaved: () => void;
}

/** 부모에서 key(연·월·현재 예산)를 바꿔 다시 마운트하므로, 입력 초기값은 props에서 바로 가져온다. */
export default function SettingsPage({ year, month, currentBudget, onSaved }: Props) {
  const [budgetStr, setBudgetStr] = useState(currentBudget > 0 ? currentBudget.toLocaleString() : '');
  const [status, setStatus] = useState<{ kind: 'ok' | 'error'; text: string } | null>(null);
  const [saving, setSaving] = useState(false);

  const handleChange = (val: string) => {
    const numeric = val.replace(/[^0-9]/g, '');
    setBudgetStr(numeric ? Number(numeric).toLocaleString() : '');
    setStatus(null);
  };

  const handleSave = async () => {
    const targetAmount = Number(budgetStr.replace(/,/g, ''));
    if (!targetAmount) return setStatus({ kind: 'error', text: '예산 금액을 입력하세요.' });

    const ym = `${year}-${String(month).padStart(2, '0')}`;
    setSaving(true);
    try {
      await api.put('/budgets', { yearMonth: ym, targetAmount });
      onSaved();
      setStatus({ kind: 'ok', text: '예산이 반영되었습니다.' });
    } catch (err) {
      setStatus({ kind: 'error', text: getErrorMessage(err) });
    } finally {
      setSaving(false);
    }
  };

  return (
    <section className="card">
      <div className="card-head">
        <h3>{year}년 {month}월 목표 예산</h3>
      </div>
      <p className="muted" style={{ marginBottom: 14 }}>
        {currentBudget > 0 ? <>현재 설정된 예산은 <strong>{won(currentBudget)}</strong>이에요.</> : '아직 설정된 예산이 없어요.'}
      </p>

      <div className="settings-row">
        <div className="amount-wrap">
          <input className="input num" type="text" inputMode="numeric" value={budgetStr}
            onChange={(e) => handleChange(e.target.value)} placeholder="1,500,000" aria-label="목표 예산" />
          <span className="suffix">원</span>
        </div>
        <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
          <Check size={18} /> {saving ? '저장 중...' : '예산 저장'}
        </button>
      </div>

      <p className={`status ${status?.kind ?? ''}`} role="status">{status?.text}</p>
    </section>
  );
}
