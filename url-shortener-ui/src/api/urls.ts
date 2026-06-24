import type { CreateUrlRequest, ProblemDetail, UrlResponse } from "../types";

const BASE = "/api/v1/urls";

/** Error carrying the backend's ProblemDetail message. */
export class ApiError extends Error {
  status: number;
  constructor(message: string, status: number) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

async function parseError(res: Response): Promise<never> {
  let detail = `Request failed with status ${res.status}`;
  try {
    const problem = (await res.json()) as ProblemDetail;
    if (problem?.detail) detail = problem.detail;
  } catch {
    // body was not JSON; keep the default message
  }
  throw new ApiError(detail, res.status);
}

export async function createUrl(body: CreateUrlRequest): Promise<UrlResponse> {
  const res = await fetch(BASE, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (!res.ok) return parseError(res);
  return res.json();
}

export async function listUrls(limit = 50): Promise<UrlResponse[]> {
  const res = await fetch(`${BASE}?limit=${limit}`);
  if (!res.ok) return parseError(res);
  return res.json();
}

export async function getStats(code: string): Promise<UrlResponse> {
  const res = await fetch(`${BASE}/${encodeURIComponent(code)}`);
  if (!res.ok) return parseError(res);
  return res.json();
}

export async function deleteUrl(code: string): Promise<void> {
  const res = await fetch(`${BASE}/${encodeURIComponent(code)}`, {
    method: "DELETE",
  });
  if (!res.ok && res.status !== 204) return parseError(res);
}
