export type ToastKind = 'success' | 'error' | 'info';

export interface ToastItem {
  id: number;
  kind: ToastKind;
  text: string;
}

type Listener = (t: ToastItem) => void;

const listeners = new Set<Listener>();
let seq = 0;

/** ToastHost가 구독한다. 해제 함수를 돌려준다. */
export function subscribeToast(fn: Listener): () => void {
  listeners.add(fn);
  return () => { listeners.delete(fn); };
}

const emit = (kind: ToastKind, text: string) => {
  const item = { id: ++seq, kind, text };
  listeners.forEach((fn) => fn(item));
};

export const toast = {
  success: (text: string) => emit('success', text),
  error: (text: string) => emit('error', text),
  info: (text: string) => emit('info', text),
};

/** 페이지를 새로고침해도 보여줄 메시지(세션 만료 안내 등) */
const PENDING_KEY = 'pendingToast';
export const queueToastForReload = (text: string) => sessionStorage.setItem(PENDING_KEY, text);
export const takeQueuedToast = (): string | null => {
  const v = sessionStorage.getItem(PENDING_KEY);
  if (v) sessionStorage.removeItem(PENDING_KEY);
  return v;
};
