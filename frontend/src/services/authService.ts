import api from './api';
import { LoginRequest, LoginResponse, SignupRequest } from '@/types/user';

/**
 * 인증 관련 API 서비스
 */
export const authService = {
  /**
   * 로그인
   */
  login: async (data: LoginRequest): Promise<LoginResponse> => {
    const response = await api.post<LoginResponse>('/v1/auth/login', data);
    return response.data;
  },

  /**
   * 회원가입
   */
  signup: async (data: SignupRequest): Promise<LoginResponse> => {
    const response = await api.post<LoginResponse>('/v1/auth/signup', data);
    return response.data;
  },

  /**
   * 로그아웃
   */
  logout: async (): Promise<void> => {
    await api.post('/v1/auth/logout');
  },

  /**
   * 토큰 갱신
   */
  refresh: async (refreshToken: string): Promise<{ accessToken: string; refreshToken: string }> => {
    const response = await api.post('/v1/auth/refresh', { refreshToken });
    return response.data;
  },

  /**
   * 현재 사용자 정보 조회
   */
  getCurrentUser: async () => {
    const response = await api.get('/v1/auth/me');
    return response.data;
  },
};
