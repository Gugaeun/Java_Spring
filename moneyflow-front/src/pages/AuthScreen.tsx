import React, { useState } from 'react';
import { Wallet } from 'lucide-react';
import { api, getErrorMessage } from '../api/client';
import { toast } from '../utils/toast';

interface Props {
  onLogin: (token: string) => void;
}

export default function AuthScreen({ onLogin }: Props) {
  const [isSignup, setIsSignup] = useState(false);
  const [email, setEmail] = useState('user@example.com');
  const [password, setPassword] = useState('12345678');
  const [nickname, setNickname] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      if (isSignup) {
        const res = await api.post('/auth/signup', { email, password, nickname });
        if (!res.data.success) return toast.error(res.data.message);
        toast.success('회원가입 완료! 기본 카테고리와 현금 결제수단이 생성되었어요. 로그인해 주세요.');
        setIsSignup(false);
      } else {
        const res = await api.post('/auth/login', { email, password });
        if (!res.data.success) return toast.error(res.data.message);
        localStorage.setItem('accessToken', res.data.data.accessToken);
        onLogin(res.data.data.accessToken);
      }
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-wrap">
      <div className="auth-card">
        <div className="brand">
          <span className="brand-icon"><Wallet size={22} /></span>
          MoneyFlow
        </div>
        <p className="auth-sub">{isSignup ? '1분이면 가계부를 시작할 수 있어요' : '내 돈의 흐름을 한눈에'}</p>

        <div className="seg" role="tablist">
          <button type="button" className={!isSignup ? 'active' : ''} onClick={() => setIsSignup(false)}>로그인</button>
          <button type="button" className={isSignup ? 'active' : ''} onClick={() => setIsSignup(true)}>회원가입</button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="email">이메일</label>
            <input id="email" className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com" autoComplete="email" required />
          </div>
          <div className="field">
            <label htmlFor="password">비밀번호</label>
            <input id="password" className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)}
              placeholder="비밀번호" autoComplete={isSignup ? 'new-password' : 'current-password'} required />
          </div>
          {isSignup && (
            <div className="field">
              <label htmlFor="nickname">닉네임</label>
              <input id="nickname" className="input" type="text" value={nickname} onChange={(e) => setNickname(e.target.value)}
                placeholder="머니플로워" maxLength={50} required />
            </div>
          )}
          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? '잠시만요...' : isSignup ? '회원가입' : '로그인'}
          </button>
        </form>

        {!isSignup && <p className="hint">체험용 계정이 미리 입력되어 있어요. 바로 로그인해 보세요.</p>}
      </div>
    </div>
  );
}
