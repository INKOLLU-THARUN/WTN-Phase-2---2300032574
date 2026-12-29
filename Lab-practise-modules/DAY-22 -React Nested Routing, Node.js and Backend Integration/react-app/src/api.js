const nodeApiUrl = (import.meta.env.VITE_NODE_API_URL || 'http://localhost:3001').replace(/\/$/, '');
const springApiUrl = (import.meta.env.VITE_SPRING_API_URL || 'http://localhost:8080').replace(/\/$/, '');
export const useMockApi = (import.meta.env.VITE_USE_MOCK_API ?? 'true') !== 'false';

export const endpoints = {
  nodeStudents: '/api/students',
  springStudents: '/api/students'
};

async function parseResponse(response) {
  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('json') ? await response.json() : null;
  if (!response.ok) {
    throw new Error(data?.message || data?.error || `Request failed (${response.status})`);
  }
  return data;
}

export async function fetchNodeStudents() {
  const response = await fetch(`${nodeApiUrl}${endpoints.nodeStudents}`);
  const data = await parseResponse(response);
  return data.students || [];
}

export async function fetchNodeStudent(id) {
  const response = await fetch(`${nodeApiUrl}${endpoints.nodeStudents}/${encodeURIComponent(id)}`);
  const data = await parseResponse(response);
  return data.student;
}

export async function springRequest(path, options = {}) {
  const response = await fetch(`${springApiUrl}${path}`, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }
  });
  return parseResponse(response);
}

