/**
 * 사용자 타입 정의
 */
export interface User {
  id: number;
  email: string;
  name: string;
  role: 'USER' | 'ADMIN';
  createdAt: string;
}

/**
 * 로그인 요청 DTO
 */
export interface LoginRequest {
  email: string;
  password: string;
}

/**
 * 로그인 응답 DTO
 */
export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  user: User;
}

/**
 * 회원가입 요청 DTO
 */
export interface SignupRequest {
  email: string;
  password: string;
  name: string;
}
