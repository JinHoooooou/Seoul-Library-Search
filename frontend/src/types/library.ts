/**
 * 도서관 정보
 */
export interface Library {
  id: number;
  name: string;
  district: string;
  address: string;
  phoneNumber?: string;
  latitude: number;
  longitude: number;
  openingHours?: string;
  closedDays?: string;
  website?: string;
  distance?: number;
}

/**
 * 도서관 검색 파라미터
 */
export interface LibrarySearchParams {
  district?: string;
  latitude?: number;
  longitude?: number;
  radius?: number; // km
  page?: number;
  limit?: number;
}

/**
 * 도서관 검색 응답
 */
export interface LibrarySearchResponse {
  libraries: Library[];
  totalCount: number;
  page: number;
  limit: number;
  hasNext: boolean;
}
