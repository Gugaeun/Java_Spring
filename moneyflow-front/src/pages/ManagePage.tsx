import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { Plus, Trash2 } from 'lucide-react';
import { api, getErrorMessage } from '../api/client';
import type { Category, PaymentMethod } from '../types/moneyflow';
import { softColor } from '../utils/format';
import { toast } from '../utils/toast';

interface Props {
  categories: Category[];
  paymentMethods: PaymentMethod[];
}

const PALETTE = ['#EF4444', '#F97316', '#EAB308', '#22C55E', '#14B8A6', '#3B82F6', '#6366F1', '#A855F7', '#EC4899', '#64748B'];

const PAYMENT_TYPES: { value: string; label: string }[] = [
  { value: 'CASH', label: '현금' },
  { value: 'CHECK_CARD', label: '체크카드' },
  { value: 'CREDIT_CARD', label: '신용카드' },
  { value: 'ACCOUNT', label: '계좌' },
];
const paymentLabel = (t: string) => PAYMENT_TYPES.find((p) => p.value === t)?.label ?? t;

export default function ManagePage({ categories, paymentMethods }: Props) {
  const queryClient = useQueryClient();

  const [catType, setCatType] = useState<'EXPENSE' | 'INCOME'>('EXPENSE');
  const [catName, setCatName] = useState('');
  const [catColor, setCatColor] = useState(PALETTE[5]);
  const [pmName, setPmName] = useState('');
  const [pmType, setPmType] = useState('CHECK_CARD');
  const [busy, setBusy] = useState(false);

  const run = async (job: () => Promise<unknown>, okText: string, keys: string[]) => {
    setBusy(true);
    try {
      await job();
      toast.success(okText);
      keys.forEach((k) => queryClient.invalidateQueries({ queryKey: [k] }));
      return true;
    } catch (err) {
      toast.error(getErrorMessage(err));
      return false;
    } finally {
      setBusy(false);
    }
  };

  const addCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!catName.trim()) return toast.error('카테고리 이름을 입력하세요.');
    const ok = await run(
      () => api.post('/categories', { name: catName.trim(), type: catType, colorCode: catColor }),
      '카테고리를 추가했어요.', ['categories'],
    );
    if (ok) setCatName('');
  };

  const deleteCategory = (c: Category) => {
    if (!confirm(`'${c.name}' 카테고리를 삭제할까요?\n기존 거래는 미분류로 남습니다.`)) return;
    run(() => api.delete(`/categories/${c.id}`), '카테고리를 삭제했어요.', ['categories', 'transactions', 'statistics']);
  };

  const addPayment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!pmName.trim()) return toast.error('결제수단 이름을 입력하세요.');
    const ok = await run(
      () => api.post('/payment-methods', { name: pmName.trim(), type: pmType }),
      '결제수단을 추가했어요.', ['paymentMethods'],
    );
    if (ok) setPmName('');
  };

  const togglePayment = (pm: PaymentMethod) =>
    run(() => api.patch(`/payment-methods/${pm.id}/toggle`), pm.isActive ? '비활성화했어요.' : '다시 활성화했어요.', ['paymentMethods']);

  const shown = categories.filter((c) => c.type === catType);

  return (
    <>
      <section className="card">
        <div className="card-head"><h3>카테고리 관리</h3></div>

        <div className="seg" style={{ marginBottom: 14, maxWidth: 220 }}>
          <button type="button" className={`is-expense ${catType === 'EXPENSE' ? 'active' : ''}`} onClick={() => setCatType('EXPENSE')}>지출</button>
          <button type="button" className={`is-income ${catType === 'INCOME' ? 'active' : ''}`} onClick={() => setCatType('INCOME')}>수입</button>
        </div>

        <div className="manage-list">
          {shown.length === 0 && <p className="muted">등록된 카테고리가 없어요.</p>}
          {shown.map((c) => (
            <span key={c.id} className="chip manage-chip" style={{ background: softColor(c.colorCode), color: c.colorCode }}>
              <i className="dot" style={{ background: c.colorCode }} />
              {c.name}
              <button type="button" className="chip-x" onClick={() => deleteCategory(c)} disabled={busy} aria-label={`${c.name} 삭제`}>
                <Trash2 size={13} />
              </button>
            </span>
          ))}
        </div>

        <form className="manage-form" onSubmit={addCategory}>
          <input className="input" value={catName} onChange={(e) => setCatName(e.target.value)} maxLength={50}
            placeholder={`새 ${catType === 'EXPENSE' ? '지출' : '수입'} 카테고리 이름`} aria-label="카테고리 이름" />
          <div className="swatches" role="radiogroup" aria-label="색상">
            {PALETTE.map((c) => (
              <button key={c} type="button" role="radio" aria-checked={catColor === c} aria-label={c}
                className={`swatch ${catColor === c ? 'on' : ''}`} style={{ background: c }} onClick={() => setCatColor(c)} />
            ))}
          </div>
          <button className="btn btn-primary" type="submit" disabled={busy}><Plus size={17} /> 추가</button>
        </form>
      </section>

      <section className="card">
        <div className="card-head"><h3>결제수단 관리</h3></div>

        <ul className="pm-list">
          {paymentMethods.map((pm) => (
            <li key={pm.id} className={pm.isActive ? '' : 'off'}>
              <span><strong>{pm.name}</strong> <span className="muted">· {paymentLabel(pm.type)}</span></span>
              <button type="button" className="btn btn-ghost" onClick={() => togglePayment(pm)} disabled={busy}>
                {pm.isActive ? '사용 중지' : '다시 사용'}
              </button>
            </li>
          ))}
        </ul>

        <form className="manage-form" onSubmit={addPayment}>
          <input className="input" value={pmName} onChange={(e) => setPmName(e.target.value)} maxLength={50}
            placeholder="새 결제수단 이름 (예: 우리카드)" aria-label="결제수단 이름" />
          <select className="input" value={pmType} onChange={(e) => setPmType(e.target.value)} aria-label="결제수단 유형">
            {PAYMENT_TYPES.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
          </select>
          <button className="btn btn-primary" type="submit" disabled={busy}><Plus size={17} /> 추가</button>
        </form>
      </section>
    </>
  );
}
