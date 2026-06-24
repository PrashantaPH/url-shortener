// Mirrors com.learning.urlshortener.dto.UrlResponse
export interface UrlResponse {
  shortCode: string;
  shortLink: string;
  originalUrl: string;
  clickCount: number;
  createdAt: string; // ISO instant
  expiresAt: string | null;
}

// Request body for POST /api/v1/urls (CreateUrlRequest)
export interface CreateUrlRequest {
  url: string;
  ttlDays?: number;
}

// Spring's ProblemDetail error shape
export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
}
