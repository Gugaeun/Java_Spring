import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Search, Pencil, Trash2, Inbox } from 'lucide-react';
import { api, getErrorMessage } from '../api/client';
import type { ApiResponse, Category, PaymentMethod, Transaction } from '../types/moneyflow';
import TransactionModal from '../components/TransactionModal';
import { softColor } from '../utils/format';
import { toast } from '../utils/toast';

interface Props {
  year: number;
  month: number;
  categories: Category[];
  paymentMethods: PaymentMethod[];
}

export default function TransactionsPage({ year, month, categories, paymentMethods }: Props) {
  const queryClient = useQueryClient();
  const [typeFilter, setTypeFilter] = useState<string>('');
  const [keyword, setKeyword] = useState<string>('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editTarget, setEditTarget] = useState<Transaction | null>(null);

  const { data: transactions = [], isLoading } = useQuery({
    queryKey: ['transactions', year, month, typeFilter, keyword],
    queryFn: async () => {
      const res = await api.get<ApiResponse<Transaction[]>>('/transactions', {
        params: { year, month, type: typeFilter || undefined, keyword: keyword || undefined },
      });
      return res.data.data;
    },
  });

  const handleSync = () => {
    queryClient.invalidateQueries({ queryKey: ['transactions'] });
    queryClient.invalidateQueries({ queryKey: ['statistics'] });
  };

  const handleDelete = async (id: number) => {
    if (!confirm('이 내역을 삭제하시겠습니까?')) return;
    try {
      await api.delete(`/transactions/${id}`);
      toast.success('거래 내역을 삭제했어요.');
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
    handleSync();
  };

  return (
    <div>
      <div className="toolbar">
        <select className="input" value={typeFilter} onChange={(e) => setTypeFilter(e.target.value)} aria-label="유형 필터">
          <option value="">전체 (수입+지출)</option>
          <option value="EXPENSE">지출</option>
          <option value="INCOME">수입</option>
        </select>

        <div className="search">
          <Search size={17} />
          <input className="input" type="text" placeholder="메모 검색..." value={keyword}
            onChange={(e) => setKeyword(e.target.value)} aria-label="메모 검색" />
        </div>

        <button className="btn btn-primary" onClick={() => { setEditTarget(null); setModalOpen(true); }}>
          <Plus size={18} /> 내역 추가
        </button>
      </div>

      <div className="card table-card">
        {isLoading ? (
          <div className="empty">불러오는 중...</div>
        ) : transactions.length === 0 ? (
          <div className="empty">
            <Inbox size={36} />
            <span>조건에 맞는 거래 내역이 없어요.</span>
          </div>
        ) : (
          <>
            <div className="table-scroll">
              <table className="tx-table">
                <thead>
                  <tr>
                    <th>날짜</th>
                    <th>카테고리</th>
                    <th>메모</th>
                    <th>결제수단</th>
                    <th className="right">금액</th>
                    <th className="center">관리</th>
                  </tr>
                </thead>
                <tbody>
                  {transactions.map((t) => (
                    <tr key={t.id}>
                      <td className="num muted">{t.transactionDate}</td>
                      <td>
                        <span className="chip" style={{ background: softColor(t.categoryColor), color: t.categoryColor }}>
                          {t.categoryName}
                        </span>
                      </td>
                      <td className="memo">{t.memo || <span className="muted">-</span>}</td>
                      <td className="muted">{t.paymentMethodName}</td>
                      <td className={`right amount num ${t.type === 'INCOME' ? 'income' : 'expense'}`}>
                        {t.type === 'INCOME' ? '+' : '-'}{t.amount.toLocaleString()}원
                      </td>
                      <td className="center">
                        <button className="icon-btn" aria-label="수정" title="수정"
                          onClick={() => { setEditTarget(t); setModalOpen(true); }}>
                          <Pencil size={16} />
                        </button>
                        <button className="icon-btn danger" aria-label="삭제" title="삭제" onClick={() => handleDelete(t.id)}>
                          <Trash2 size={16} />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="table-foot">총 {transactions.length}건</div>
          </>
        )}
      </div>

      <TransactionModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        onSuccess={handleSync}
        editTarget={editTarget}
        categories={categories}
        paymentMethods={paymentMethods}
      />
    </div>
  );
}
