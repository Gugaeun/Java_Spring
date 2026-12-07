import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Wallet, LayoutDashboard, Receipt, CalendarDays, ChartColumn, Settings, LogOut, ChevronLeft, ChevronRight } from 'lucide-react';
import type { LucideIcon } from 'lucide-react';
import { api } from './api/client';
import type { ApiResponse, CalendarDay, Category, CategoryStat, PaymentMethod, Summary, TrendPoint } from './types/moneyflow';
import AuthScreen from './pages/AuthScreen';
import DashboardPage from './pages/DashboardPage';
import TransactionsPage from './pages/TransactionsPage';
import CalendarPage from './pages/CalendarPage';
import StatisticsPage from './pages/StatisticsPage';
import SettingsPage from './pages/SettingsPage';
import ManagePage from './pages/ManagePage';

type Tab = 'dashboard' | 'transactions' | 'calendar' | 'statistics' | 'settings';

const TABS: { key: Tab; label: string; icon: LucideIcon }[] = [
  { key: 'dashboard', label: '대시보드', icon: LayoutDashboard },
  { key: 'transactions', label: '거래 내역', icon: Receipt },
  { key: 'calendar', label: '월간 캘린더', icon: CalendarDays },
  { key: 'statistics', label: '통계 분석', icon: ChartColumn },
  { key: 'settings', label: '기초 설정', icon: Settings },
];

export default function App() {
  const queryClient = useQueryClient();
  const [token, setToken] = useState<string | null>(localStorage.getItem('accessToken'));

  // 공통 기준 연·월 상태 및 메뉴 탭
  const [year, setYear] = useState(() => new Date().getFullYear());
  const [month, setMonth] = useState(() => new Date().getMonth() + 1);
  const [tab, setTab] = useState<Tab>('dashboard');

  const handleMonthChange = (diff: number) => {
    const d = new Date(year, month - 1 + diff, 1);
    setYear(d.getFullYear());
    setMonth(d.getMonth() + 1);
  };

  // 기초 데이터 및 통계 쿼리 (enabled: !!token)
  const { data: categories = [] } = useQuery({
    queryKey: ['categories'],
    enabled: !!token,
    queryFn: async () => (await api.get<ApiResponse<Category[]>>('/categories')).data.data,
  });

  const { data: paymentMethods = [] } = useQuery({
    queryKey: ['paymentMethods'],
    enabled: !!token,
    queryFn: async () => (await api.get<ApiResponse<PaymentMethod[]>>('/payment-methods')).data.data,
  });

  const { data: summary } = useQuery({
    queryKey: ['statistics', 'summary', year, month],
    enabled: !!token,
    queryFn: async () => (await api.get<ApiResponse<Summary>>('/statistics/summary', { params: { year, month } })).data.data,
  });

  const { data: catStats = [] } = useQuery({
    queryKey: ['statistics', 'categories', year, month],
    enabled: !!token,
    queryFn: async () =>
      (await api.get<ApiResponse<CategoryStat[]>>('/statistics/categories', { params: { year, month, type: 'EXPENSE' } })).data.data,
  });

  const { data: trends = [] } = useQuery({
    queryKey: ['statistics', 'trends', year, month],
    enabled: !!token,
    queryFn: async () => (await api.get<ApiResponse<TrendPoint[]>>('/statistics/trends', { params: { year, month } })).data.data,
  });

  const { data: calendarData = [] } = useQuery({
    queryKey: ['statistics', 'calendar', year, month],
    enabled: !!token,
    queryFn: async () => (await api.get<ApiResponse<CalendarDay[]>>('/statistics/calendar', { params: { year, month } })).data.data,
  });

  // 4단계: 로그인 / 회원가입 화면
  if (!token) {
    return <AuthScreen onLogin={setToken} />;
  }

  return (
    <div className="app">
      {/* 공통 상단 바 */}
      <header className="topbar">
        <div className="brand">
          <span className="brand-icon"><Wallet size={19} /></span>
          MoneyFlow
        </div>

        <div className="month-nav">
          <button className="icon-btn" onClick={() => handleMonthChange(-1)} aria-label="이전 달"><ChevronLeft size={18} /></button>
          <span className="label">{year}년 {month}월</span>
          <button className="icon-btn" onClick={() => handleMonthChange(1)} aria-label="다음 달"><ChevronRight size={18} /></button>
        </div>

        <div className="topbar-right">
          <button className="btn btn-ghost" onClick={() => { localStorage.removeItem('accessToken'); setToken(null); }}>
            <LogOut size={16} /> 로그아웃
          </button>
        </div>
      </header>

      {/* 메뉴 네비게이션 */}
      <nav className="tabs">
        {TABS.map(({ key, label, icon: Icon }) => (
          <button key={key} className={`tab ${tab === key ? 'active' : ''}`} onClick={() => setTab(key)}>
            <Icon size={17} /> {label}
          </button>
        ))}
      </nav>

      <main>
        {tab === 'dashboard' && <DashboardPage summary={summary} catStats={catStats} />}

        {tab === 'transactions' && (
          <TransactionsPage year={year} month={month} categories={categories} paymentMethods={paymentMethods} />
        )}

        {tab === 'calendar' && <CalendarPage year={year} month={month} data={calendarData} />}

        {tab === 'statistics' && <StatisticsPage trends={trends} />}

        {tab === 'settings' && (
          <ManagePage categories={categories} paymentMethods={paymentMethods} />
        )}

        {tab === 'settings' && (
          <SettingsPage
            key={`${year}-${month}-${summary?.targetBudget ?? 0}`}
            year={year}
            month={month}
            currentBudget={summary?.targetBudget ?? 0}
            onSaved={() => queryClient.invalidateQueries({ queryKey: ['statistics'] })}
          />
        )}
      </main>
    </div>
  );
}
