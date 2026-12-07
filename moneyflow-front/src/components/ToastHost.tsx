import { useEffect, useState } from 'react';
import { CheckCircle2, Info, XCircle } from 'lucide-react';
import { subscribeToast, takeQueuedToast } from '../utils/toast';
import type { ToastItem } from '../utils/toast';

const ICONS = { success: CheckCircle2, error: XCircle, info: Info };

// 새로고침 직전에 예약된 메시지는 모듈 로드 시 한 번만 꺼낸다(StrictMode 이중 실행 대비).
const queued = takeQueuedToast();
const FIRST: ToastItem[] = queued ? [{ id: 0, kind: 'info', text: queued }] : [];

export default function ToastHost() {
  const [items, setItems] = useState<ToastItem[]>(FIRST);

  useEffect(() => {
    const unsubscribe = subscribeToast((t) => {
      setItems((prev) => [...prev.slice(-2), t]);
      window.setTimeout(() => setItems((prev) => prev.filter((x) => x.id !== t.id)), 3500);
    });
    const t0 = window.setTimeout(() => setItems((prev) => prev.filter((x) => x.id !== 0)), 4500);
    return () => { unsubscribe(); window.clearTimeout(t0); };
  }, []);

  return (
    <div className="toast-host" aria-live="polite">
      {items.map((t) => {
        const Icon = ICONS[t.kind];
        return (
          <div key={t.id} className={`toast ${t.kind}`} role="status">
            <Icon size={18} /> <span>{t.text}</span>
          </div>
        );
      })}
    </div>
  );
}
