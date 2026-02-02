import { create } from 'zustand';
import { persist } from 'zustand/middleware';

/**
 * 검색 히스토리 항목
 */
interface SearchHistoryItem {
  query: string;
  type: 'TITLE' | 'AUTHOR' | 'ISBN';
  timestamp: number;
}

/**
 * 검색 상태 인터페이스
 */
interface SearchState {
  searchHistory: SearchHistoryItem[];
  recentSearches: string[];
}

/**
 * 검색 액션 인터페이스
 */
interface SearchActions {
  addSearchHistory: (query: string, type: 'TITLE' | 'AUTHOR' | 'ISBN') => void;
  clearSearchHistory: () => void;
  removeSearchHistoryItem: (query: string) => void;
}

/**
 * 검색 스토어
 * - 검색 기록 관리 (최대 10개)
 * - 로컬 스토리지에 자동 저장
 */
export const useSearchStore = create<SearchState & SearchActions>()(
  persist(
    (set) => ({
      // 초기 상태
      searchHistory: [],
      recentSearches: [],

      // 검색 기록 추가
      addSearchHistory: (query, type) =>
        set((state) => {
          // 중복 제거
          const filteredHistory = state.searchHistory.filter(
            (item) => item.query !== query
          );

          // 새 항목 추가 (최신 항목이 앞에 오도록)
          const newHistory = [
            { query, type, timestamp: Date.now() },
            ...filteredHistory,
          ];

          // 최대 10개까지만 유지
          const limitedHistory = newHistory.slice(0, 10);

          // recentSearches 업데이트 (쿼리만 저장)
          const recentSearches = limitedHistory.map((item) => item.query);

          return {
            searchHistory: limitedHistory,
            recentSearches,
          };
        }),

      // 검색 기록 전체 삭제
      clearSearchHistory: () =>
        set({
          searchHistory: [],
          recentSearches: [],
        }),

      // 특정 검색 기록 삭제
      removeSearchHistoryItem: (query) =>
        set((state) => {
          const filteredHistory = state.searchHistory.filter(
            (item) => item.query !== query
          );

          return {
            searchHistory: filteredHistory,
            recentSearches: filteredHistory.map((item) => item.query),
          };
        }),
    }),
    {
      name: 'search-storage',
    }
  )
);
