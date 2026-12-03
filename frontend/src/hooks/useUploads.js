import { useState } from 'react';
import { API } from '../api/client';
import { useToast } from '../context/ToastContext';

export default function useUploads(folderId, onDone) {
  const [uploads, setUploads] = useState([]);
  const toast = useToast();
  const patch = (id, p) => setUploads((u) => u.map((x) => (x.id === id ? { ...x, ...p } : x)));

  const start = (files) =>
    [...files].forEach(async (file) => {
      const id = crypto.randomUUID();
      setUploads((u) => [...u, { id, name: file.name, pct: 0 }]);
      try {
        await API.upload(file, folderId, (e) => patch(id, { pct: Math.round((e.loaded * 100) / (e.total || file.size)) }));
        patch(id, { pct: 100, done: true });
        onDone();
      } catch (e) {
        patch(id, { error: true });
        toast(`${file.name}: ${e.message}`, 'err');
      }
      setTimeout(() => setUploads((u) => u.filter((x) => x.id !== id)), 3500);
    });

  return { uploads, start };
}
