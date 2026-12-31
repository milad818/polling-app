export function getHttpErrorMessage(error: unknown, fallback: string): string {
  if (!error || typeof error !== 'object') return fallback;

  if ('status' in error && error.status === 0) {
    return 'Cannot connect to the server. Please try again.';
  }

  if ('error' in error) {
    const body = error.error;
    if (typeof body === 'string' && body.trim()) return body;
    if (body && typeof body === 'object' && 'message' in body && typeof body.message === 'string') {
      return body.message || fallback;
    }
  }

  return fallback;
}
