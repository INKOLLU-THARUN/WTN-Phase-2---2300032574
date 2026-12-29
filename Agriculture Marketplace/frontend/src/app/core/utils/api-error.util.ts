import { HttpErrorResponse } from '@angular/common/http';

export function extractApiErrorMessage(err: unknown, fallbackMessage = 'An unexpected error occurred.'): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Unable to reach the server. Please verify the backend is running and try again.';
    }
    const serverMsg = typeof err.error === 'object' && err.error !== null ? err.error.message : null;
    if (err.status === 400) {
      return serverMsg || 'Invalid request. Please check your input and try again.';
    }
    if (err.status === 401) {
      return serverMsg || 'Your session has expired or you are not signed in. Please sign in again.';
    }
    if (err.status === 403) {
      return serverMsg || 'You do not have permission to perform this action.';
    }
    if (err.status === 404) {
      return serverMsg || 'The requested resource could not be found.';
    }
    if (err.status >= 500) {
      return serverMsg || 'A server error occurred. Please try again later.';
    }
    return serverMsg || err.message || fallbackMessage;
  }
  if (err instanceof Error && err.message) {
    return err.message;
  }
  return fallbackMessage;
}
