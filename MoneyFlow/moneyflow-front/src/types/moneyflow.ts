export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message: string;
  errorCode: string | null;
}

export interface Transaction {
  id: number;
  type: 'INCOME' | 'EXPENSE';
  amount: number;
  transactionDate: string;
  categoryId: number | null;
  categoryName: string;
  categoryColor: string;
  paymentMethodId: number | null;
  paymentMethodName: string;
  memo: string;
}

export interface Category {
  id: number;
  name: string;
  type: 'INCOME' | 'EXPENSE';
  colorCode: string;
}

export interface PaymentMethod {
  id: number;
  name: string;
  type: string;
  isActive: boolean;
}

// 통계 API 응답
export interface Summary {
  totalIncome: number;
  totalExpense: number;
  netIncome: number;
  targetBudget: number;
  budgetUsageRate: number;
}

export interface CategoryStat {
  name: string;
  color: string;
  value: number;
}

export interface TrendPoint {
  ym: string;
  income: number;
  expense: number;
}

export interface CalendarDay {
  date: string;
  income: number;
  expense: number;
}
