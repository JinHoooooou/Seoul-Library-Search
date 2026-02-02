import { create } from 'zustand';

/**
 * Toast 메시지 타입
 */
export type ToastType = 'success' | 'error' | 'warning' | 'info';

/**
 * Toast 메시지
 */
export interface Toast {
  id: string;
  type: ToastType;
  message: string;
  duration?: number;
}

/**
 * UI 상태 인터페이스
 */
interface UIState {
  isLoading: boolean;
  toasts: Toast[];
  isMobileMenuOpen: boolean;
}

/**
 * UI 액션 인터페이스
 */
interface UIActions {
  setLoading: (loading: boolean) => void;
  showToast: (type: ToastType, message: string, duration?: number) => void;
  removeToast: (id: string) => void;
  toggleMobileMenu: () => void;
  closeMobileMenu: () => void;
}

/**
 * UI 스토어
 * - 로딩 상태, Toast 메시지, 모바일 메뉴 상태 관리
 */
export const useUIStore = create<UIState & UIActions>()((set) => ({
  // 초기 상태
  isLoading: false,
  toasts: [],
  isMobileMenuOpen: false,

  // 로딩 상태 설정
  setLoading: (loading) => set({ isLoading: loading }),

  // Toast 메시지 표시
  showToast: (type, message, duration = 3000) =>
    set((state) => {
      const id = `toast-${Date.now()}-${Math.random()}`;
      const newToast: Toast = { id, type, message, duration };

      // 자동 제거 타이머 설정
      if (duration > 0) {
        setTimeout(() => {
          set((state) => ({
            toasts: state.toasts.filter((t) => t.id !== id),
          }));
        }, duration);
      }

      return {
        toasts: [...state.toasts, newToast],
      };
    }),

  // Toast 메시지 제거
  removeToast: (id) =>
    set((state) => ({
      toasts: state.toasts.filter((t) => t.id !== id),
    })),

  // 모바일 메뉴 토글
  toggleMobileMenu: () =>
    set((state) => ({
      isMobileMenuOpen: !state.isMobileMenuOpen,
    })),

  // 모바일 메뉴 닫기
  closeMobileMenu: () => set({ isMobileMenuOpen: false }),
}));
