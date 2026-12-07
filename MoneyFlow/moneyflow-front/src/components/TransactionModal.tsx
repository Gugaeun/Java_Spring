import React, { useState, useEffect } from 'react';
import { X } from 'lucide-react';
import { api, getErrorMessage } from '../api/client';
import { toast } from '../utils/toast';
import type { Category, PaymentMethod, Transaction } from '../types/moneyflow';

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
  editTarget?: Transaction | null;
  defaultDate?: string;
  categories: Category[];
  paymentMethods: PaymentMethod[];
}

export default function TransactionModal({
  isOpen, onClose, onSuccess, editTarget, defaultDate, categories, paymentMethods,
}: Props) {
  const [type, setType] = useState<'EXPENSE' | 'INCOME'>('EXPENSE');
  const [amountStr, setAmountStr] = useState('');
  const [transactionDate, setTransactionDate] = useState('2026-12-01');
  const [categoryId, setCategoryId] = useState<number | ''>('');
  const [paymentMethodId, setPaymentMethodId] = useState<number | ''>('');
  const [memo, setMemo] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (editTarget) {
      setType(editTarget.type);
      setAmountStr(editTarget.amount.toLocaleString());
      setTransactionDate(editTarget.transactionDate);
      setCategoryId(editTarget.categoryId ?? '');
      setPaymentMethodId(editTarget.paymentMethodId ?? '');
      setMemo(editTarget.memo || '');
    } else {
      setType('EXPENSE');
      setAmountStr('');
      setTransactionDate(defaultDate || new Date().toISOString().slice(0, 10));
      setCategoryId('');
      setPaymentMethodId(paymentMethods[0]?.id ?? '');
      setMemo('');
    }
  }, [editTarget, defaultDate, isOpen, paymentMethods]);

  // Esc 키로 닫기
  useEffect(() => {
    if (!isOpen) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [isOpen, onClose]);

  if (!isOpen) return null;

  const filteredCategories = categories.filter((c) => c.type === type);

  const handleAmountChange = (val: string) => {
    const numeric = val.replace(/[^0-9]/g, '');
    setAmountStr(numeric ? Number(numeric).toLocaleString() : '');
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const amount = Number(amountStr.replace(/,/g, ''));
    if (amount <= 0) return toast.error('금액을 1원 이상 입력하세요.');

    const payload = {
      type,
      amount,
      transactionDate,
      categoryId: categoryId === '' ? null : Number(categoryId),
      paymentMethodId: paymentMethodId === '' ? null : Number(paymentMethodId),
      memo,
    };

    setSaving(true);
    try {
      if (editTarget) {
        await api.put(`/transactions/${editTarget.id}`, payload);
      } else {
        await api.post('/transactions', payload);
      }
      toast.success(editTarget ? '거래 내역을 수정했어요.' : '거래 내역을 등록했어요.');
    } catch (err) {
      return toast.error(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
    onSuccess();
    onClose();
  };

  return (
    <div className="modal-backdrop" onMouseDown={(e) => { if (e.target === e.currentTarget) onClose(); }}>
      <form className="modal" onSubmit={handleSubmit} role="dialog" aria-modal="true">
        <div className="modal-head">
          <h3>{editTarget ? '거래 내역 수정' : '거래 내역 등록'}</h3>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="닫기"><X size={20} /></button>
        </div>

        <div className="seg" style={{ marginBottom: 18 }}>
          <button type="button" className={`is-expense ${type === 'EXPENSE' ? 'active' : ''}`}
            onClick={() => { setType('EXPENSE'); setCategoryId(''); }}>지출</button>
          <button type="button" className={`is-income ${type === 'INCOME' ? 'active' : ''}`}
            onClick={() => { setType('INCOME'); setCategoryId(''); }}>수입</button>
        </div>

        <div className="field">
          <label htmlFor="tx-amount">금액 *</label>
          <div className="amount-wrap">
            <input id="tx-amount" className="input num" type="text" inputMode="numeric" value={amountStr}
              onChange={(e) => handleAmountChange(e.target.value)} placeholder="12,000" required autoFocus />
            <span className="suffix">원</span>
          </div>
        </div>

        <div className="field">
          <label htmlFor="tx-date">거래 일자 *</label>
          <input id="tx-date" className="input" type="date" value={transactionDate}
            onChange={(e) => setTransactionDate(e.target.value)} required />
        </div>

        <div className="field">
          <label htmlFor="tx-category">카테고리</label>
          <select id="tx-category" className="input" value={categoryId}
            onChange={(e) => setCategoryId(e.target.value ? Number(e.target.value) : '')}>
            <option value="">선택 안함 (미분류)</option>
            {filteredCategories.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
        </div>

        <div className="field">
          <label htmlFor="tx-payment">결제수단</label>
          <select id="tx-payment" className="input" value={paymentMethodId}
            onChange={(e) => setPaymentMethodId(e.target.value ? Number(e.target.value) : '')}>
            <option value="">선택 안함</option>
            {paymentMethods.filter((pm) => pm.isActive).map((pm) => (
              <option key={pm.id} value={pm.id}>{pm.name}</option>
            ))}
          </select>
        </div>

        <div className="field">
          <label htmlFor="tx-memo">메모</label>
          <input id="tx-memo" className="input" type="text" value={memo} maxLength={255}
            onChange={(e) => setMemo(e.target.value)} placeholder="점심 김치찌개" />
        </div>

        <div className="modal-actions">
          <button type="button" className="btn btn-ghost" onClick={onClose}>취소</button>
          <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? '저장 중...' : '저장하기'}</button>
        </div>
      </form>
    </div>
  );
}
