/**
 * 알림 정보
 */
export interface Notification {
  id: number;
  userId: number;
  bookId: number;
  bookTitle: string;
  libraryId: number;
  libraryName: string;
  status: 'ACTIVE' | 'NOTIFIED' | 'CANCELLED';
  createdAt: string;
  notifiedAt?: string;
}

/**
 * 알림 신청 요청
 */
export interface NotificationCreateRequest {
  bookId: number;
  libraryId: number;
  channel: 'EMAIL' | 'SMS' | 'PUSH';
}

/**
 * 알림 목록 응답
 */
export interface NotificationListResponse {
  notifications: Notification[];
  totalCount: number;
}
