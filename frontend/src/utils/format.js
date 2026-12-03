export const fmtSize = (b = 0) => {
  if (!b) return '0 B';
  const i = Math.min(Math.floor(Math.log(b) / Math.log(1024)), 4);
  return `${(b / 1024 ** i).toFixed(i ? 1 : 0)} ${['B', 'KB', 'MB', 'GB', 'TB'][i]}`;
};
export const fmtDate = (d) =>
  d ? new Date(d).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' }) : '';

export const kind = (m = '') =>
  m.startsWith('image/') ? 'image' : m.startsWith('video/') ? 'video' : m.startsWith('audio/') ? 'audio'
  : m === 'application/pdf' ? 'pdf' : /zip|rar|7z|tar|gzip/.test(m) ? 'archive'
  : m.startsWith('text/') || /json|xml/.test(m) ? 'text' : 'file';

export const saveBlob = (blob, name) => {
  const a = Object.assign(document.createElement('a'), { href: URL.createObjectURL(blob), download: name });
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 1000);
};
