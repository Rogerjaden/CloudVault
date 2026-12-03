import axios from 'axios';

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080' });

api.interceptors.request.use((c) => {
  const t = localStorage.getItem('token');
  if (t) c.headers.Authorization = `Bearer ${t}`;
  return c;
});
api.interceptors.response.use(
  (r) => r,
  (e) => {
    if (e.response?.status === 401 && localStorage.getItem('token')) {
      localStorage.removeItem('token'); // JWT lives 15 min and has no refresh endpoint
      window.dispatchEvent(new Event('auth:expired'));
    }
    e.message = e.response?.data?.message || e.message;
    return Promise.reject(e);
  }
);

const data = (p) => p.then((r) => r.data.data);
const blob = (url) => api.get(url, { responseType: 'blob' }).then((r) => r.data);

export const API = {
  login: (b) => data(api.post('/api/auth/login', b)),
  register: (b) => data(api.post('/api/auth/register', b)),
  me: () => data(api.get('/api/users/me')),

  roots: () => data(api.get('/api/folders')),
  contents: (id) => data(api.get(`/api/folders/${id}/contents`)),
  createFolder: (b) => data(api.post('/api/folders', b)),
  renameFolder: (id, name) => data(api.patch(`/api/folders/${id}/rename`, { name })),
  delFolder: (id) => data(api.delete(`/api/folders/${id}`)),
  searchFolders: (q) => data(api.get('/api/folders/search', { params: { q, size: 100 } })),

  searchFiles: (q) => data(api.get('/api/files/search', { params: { q, size: 100 } })),
  upload: (file, folderId, onUploadProgress) => {
    const fd = new FormData();
    fd.append('file', file);
    if (folderId) fd.append('folderId', folderId);
    return data(api.post('/api/files/upload', fd, { onUploadProgress }));
  },
  download: (id) => blob(`/api/files/${id}/download`),
  renameFile: (id, name) => data(api.patch(`/api/files/${id}/rename`, { name })),
  delFile: (id) => data(api.delete(`/api/files/${id}`)),

  shares: (id) => data(api.get(`/api/files/${id}/shares`)),
  receivedShares: () => data(api.get('/api/shares/received')),
  previewEmailShare: (fileId) => blob(`/api/shared/email/${fileId}/preview`),
  downloadEmailShare: (fileId) => blob(`/api/shared/email/${fileId}/download`),
  shareLink: (id, b) => data(api.post(`/api/files/${id}/shares/link`, b)),
  shareEmail: (id, b) => data(api.post(`/api/files/${id}/shares/email`, b)),
  revoke: (id) => data(api.delete(`/api/shares/${id}`)),
  sharedMeta: (token) => data(api.get(`/api/shared/${encodeURIComponent(token)}`)),
  sharedDownload: (token) => blob(`/api/shared/${encodeURIComponent(token)}/download`),
};
