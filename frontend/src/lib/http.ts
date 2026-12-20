/** A field-level validation error, as returned in the `errors` array of a problem response. */
export interface FieldError {
  field: string;
  message: string;
}

/** RFC 9457 problem details, as returned by the backend's GlobalExceptionHandler. */
export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  errors?: FieldError[];
}

/** A non-2xx HTTP response, with a message that can be shown to the user. */
export class ApiError extends Error {
  readonly status: number;
  readonly problem: ProblemDetail | null;

  constructor(status: number, message: string, problem: ProblemDetail | null = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.problem = problem;
  }
}

export function isAbortError(error: unknown): boolean {
  return error instanceof DOMException && error.name === 'AbortError';
}

/** GETs JSON from the API. Throws {@link ApiError} for a non-2xx response. */
export async function getJson<T>(url: string, options: { signal?: AbortSignal } = {}): Promise<T> {
  const response = await fetch(url, {
    method: 'GET',
    headers: { Accept: 'application/json' },
    ...(options.signal ? { signal: options.signal } : {}),
  });
  if (!response.ok) {
    throw await toApiError(response);
  }
  return (await response.json()) as T;
}

async function toApiError(response: Response): Promise<ApiError> {
  const fallback = `Request failed (HTTP ${response.status}).`;
  let problem: ProblemDetail | null = null;
  try {
    problem = (await response.json()) as ProblemDetail;
  } catch {
    // Not JSON (for example, a proxy error page): fall back to a generic message.
  }
  return new ApiError(response.status, problemMessage(problem) ?? fallback, problem);
}

function problemMessage(problem: ProblemDetail | null): string | null {
  if (!problem) return null;
  if (problem.errors?.length) {
    return problem.errors.map((e) => `${e.field} ${e.message}`).join('; ');
  }
  return problem.detail ?? problem.title ?? null;
}
