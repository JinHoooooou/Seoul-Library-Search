import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import { User } from '@/types/user';

/**
 * 인증 상태 인터페이스
 */
interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
}

/**
 * 인증 액션 인터페이스
 */
interface AuthActions {
  setAuth: (user: User, accessToken: string, refreshToken: string) => void;
  clearAuth: () => void;
  updateUser: (user: Partial<User>) => void;
}

/**
 * 인증 스토어
 * - 사용자 정보, JWT 토큰 관리
 * - 로컬 스토리지에 자동 저장 (새로고침 시 유지)
 */
export const useAuthStore = create<AuthState & AuthActions>()(
  persist(
    (set) => ({
      // 초기 상태
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,

      // 로그인 성공 시 호출
      setAuth: (user, accessToken, refreshToken) => {
        // 로컬 스토리지에 토큰 저장 (api.ts에서 사용)
        localStorage.setItem('accessToken', accessToken);
        localStorage.setItem('refreshToken', refreshToken);

        set({
          user,
          accessToken,
          refreshToken,
          isAuthenticated: true,
        });
      },

      // 로그아웃 시 호출
      clearAuth: () => {
        // 로컬 스토리지에서 토큰 제거
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');

        set({
          user: null,
          accessToken: null,
          refreshToken: null,
          isAuthenticated: false,
        });
      },

      // 사용자 정보 업데이트
      updateUser: (userData) =>
        set((state) => ({
          user: state.user ? { ...state.user, ...userData } : null,
        })),
    }),
    {
      name: 'auth-storage', // 로컬 스토리지 키 이름
      partialize: (state) => ({
        // 토큰은 별도 저장하므로 제외, user만 저장
        user: state.user,
        isAuthenticated: state.isAuthenticated,
      }),
    }
  )
);
