import axios from 'axios';
import { queueToastForReload } from '../utils/toast';

export const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

// 4단계 JWT 로그인 후 저장된 Access Token을 모든 요청 헤더에 자동 첨부
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 401(토큰 없음/만료/위조): 저장된 토큰을 지우고 로그인 화면으로 되돌린다.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (axios.isAxiosError(error) && error.response?.status === 401 && localStorage.getItem('accessToken')) {
      localStorage.removeItem('accessToken');
      queueToastForReload(error.response.data?.message ?? '로그인이 만료되었습니다. 다시 로그인해 주세요.');
      window.location.reload();
    }
    return Promise.reject(error);
  },
);

// 서버의 공통 에러 포맷({ success:false, message, errorCode })에서 사용자에게 보여줄 문구를 꺼낸다.
export function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    if (error.response) {
      return error.response.data?.message ?? `요청에 실패했습니다. (HTTP ${error.response.status})`;
    }
    return '서버에 연결할 수 없습니다. 백엔드 실행 여부를 확인하세요.';
  }
  return '알 수 없는 오류가 발생했습니다.';
}
