/**
 * 도서 정보
 */
export interface Book {
  id: number;
  isbn: string;
  title: string;
  author: string;
  publisher: string;
  publishedDate?: string;
  description?: string;
  coverImageUrl?: string;
  category?: string;
}

/**
 * 도서 검색 타입
 */
export type SearchType = 'TITLE' | 'AUTHOR' | 'ISBN';

/**
 * 도서 검색 요청 파라미터
 */
export interface BookSearchParams {
  q: string;
  type?: SearchType;
  page?: number;
  limit?: number;
  sort?: 'relevance' | 'title' | 'author' | 'publishedDate';
}

/**
 * 도서 검색 응답
 */
export interface BookSearchResponse {
  books: Book[];
  totalCount: number;
  page: number;
  limit: number;
  hasNext: boolean;
}

/**
 * 자동완성 응답
 */
export interface AutocompleteResponse {
  suggestions: string[];
}

/**
 * 도서관별 소장 정보
 */
export interface LibraryBook {
  libraryId: number;
  libraryName: string;
  district: string;
  address: string;
  latitude: number;
  longitude: number;
  availableCopies: number;
  totalCopies: number;
  status: 'AVAILABLE' | 'ON_LOAN' | 'RESERVED';
  returnDate?: string;
  distance?: number;
}

/**
 * 서점 정보
 */
export interface BookstoreInfo {
  storeName: string;
  price: number;
  stock: 'IN_STOCK' | 'OUT_OF_STOCK' | 'PREORDER';
  url: string;
  shippingFee?: number;
}
