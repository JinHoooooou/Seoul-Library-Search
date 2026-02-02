import api from './api';
import { Library, LibrarySearchParams, LibrarySearchResponse } from '@/types/library';

/**
 * 도서관 관련 API 서비스
 */
export const libraryService = {
  /**
   * 도서관 목록 조회
   */
  getLibraries: async (params: LibrarySearchParams): Promise<LibrarySearchResponse> => {
    const response = await api.get<LibrarySearchResponse>('/v1/libraries', {
      params,
    });
    return response.data;
  },

  /**
   * 도서관 상세 조회
   */
  getLibraryById: async (id: number): Promise<Library> => {
    const response = await api.get<Library>(`/v1/libraries/${id}`);
    return response.data;
  },
};
