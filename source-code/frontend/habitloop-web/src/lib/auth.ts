// File for Centralized Token and User session management.

export interface AuthUser {
  userId: string;
  tenantId: string;
  fullName: string;
  email: string;
  role: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  userId: string;
  tenantId: string;
  fullName: string;
  email: string;
  role: string;
}

const TOKEN_KEY = 'accessToken';
const USER_KEY = 'user';

export function saveAuth(response: LoginResponse): void {
  if (typeof window === 'undefined') return;

  const user: AuthUser = {
    userId: response.userId,
    tenantId: response.tenantId,
    fullName: response.fullName,
    email: response.email,
    role: response.role
  };

  sessionStorage.setItem(TOKEN_KEY, response.accessToken);
  sessionStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function getAccessToken(): string | null {
  if (typeof window === 'undefined') return null;

  return sessionStorage.getItem(TOKEN_KEY);
}

export function getCurrentUser(): AuthUser | null {
  if (typeof window === 'undefined') return null;

  const user = sessionStorage.getItem(USER_KEY);

  if (!user) return null;

  try {
    return JSON.parse(user) as AuthUser;
  } catch {
    return null;
  }
}

export function isAuthenticated(): boolean {
  return !!getAccessToken();
}

export function clearAuth(): void {
  if (typeof window === 'undefined') return;

  sessionStorage.removeItem(TOKEN_KEY);
  sessionStorage.removeItem(USER_KEY);
}

export async function apiFetch(
  input: RequestInfo | URL,
  init: RequestInit = {}
): Promise<Response> {
  const token = getAccessToken();

  const headers = new Headers(init.headers);

  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  // SvelteKit's CSRF check rejects mutating requests without a Content-Type
  // (e.g. a body-less DELETE) when the Origin header doesn't match.
  const method = (init.method ?? 'GET').toUpperCase();
  if (!['GET', 'HEAD'].includes(method) && !headers.has('Content-Type') && init.body == null) {
    headers.set('Content-Type', 'application/json');
  }

  return fetch(input, {
    ...init,
    headers
  });
}
