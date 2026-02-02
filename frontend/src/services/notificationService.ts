import api from './api';
import {
  Notification,
  NotificationCreateRequest,
  NotificationListResponse,
} from '@/types/notification';

/**
 * 알림 관련 API 서비스
 */
export const notificationService = {
  /**
   * 알림 신청
   */
  createNotification: async (data: NotificationCreateRequest): Promise<Notification> => {
    const response = await api.post<Notification>('/v1/notifications', data);
    return response.data;
  },

  /**
   * 내 알림 목록 조회
   */
  getNotifications: async (): Promise<NotificationListResponse> => {
    const response = await api.get<NotificationListResponse>('/v1/notifications');
    return response.data;
  },

  /**
   * 알림 취소
   */
  deleteNotification: async (id: number): Promise<void> => {
    await api.delete(`/v1/notifications/${id}`);
  },
};
