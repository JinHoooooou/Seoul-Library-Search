import api from './api';
import {
  Book,
  BookSearchParams,
  BookSearchResponse,
  AutocompleteResponse,
  LibraryBook,
  BookstoreInfo,
} from '@/types/book';

/**
 * 도서 관련 API 서비스
 */
export const bookService = {
  /**
   * 도서 검색
   */
  search: async (params: BookSearchParams): Promise<BookSearchResponse> => {
    const response = await api.get<BookSearchResponse>('/v1/books/search', {
      params,
    });
    return response.data;
  },

  /**
   * 검색어 자동완성
   */
  autocomplete: async (query: string): Promise<AutocompleteResponse> => {
    const response = await api.get<AutocompleteResponse>('/v1/books/autocomplete', {
      params: { q: query },
    });
    return response.data;
  },

  /**
   * 도서 상세 조회
   */
  getBookById: async (id: number): Promise<Book> => {
    const response = await api.get<Book>(`/v1/books/${id}`);
    return response.data;
  },

  /**
   * 도서관 소장 정보 조회
   */
  getLibraries: async (bookId: number, latitude?: number, longitude?: number): Promise<LibraryBook[]> => {
    const response = await api.get<LibraryBook[]>(`/v1/books/${bookId}/libraries`, {
      params: { latitude, longitude },
    });
    return response.data;
  },

  /**
   * 서점 정보 조회
   */
  getBookstores: async (bookId: number): Promise<BookstoreInfo[]> => {
    const response = await api.get<BookstoreInfo[]>(`/v1/books/${bookId}/stores`);
    return response.data;
  },
};
