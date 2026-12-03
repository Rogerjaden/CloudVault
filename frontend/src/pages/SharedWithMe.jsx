import { useCallback, useEffect, useState } from 'react';
import { Download, RefreshCw, Users, Eye, ShieldCheck, Clock3 } from 'lucide-react';
import { API } from '../api/client';
import { useToast } from '../context/ToastContext';
import FileIcon from '../components/FileIcon';
import PreviewModal from '../components/PreviewModal';
import { fmtDate, fmtSize, kind, saveBlob } from '../utils/format';

const canDownload = (permission) =>
  ['DOWNLOAD', 'EDIT', 'SHARE'].includes(permission);

export default function SharedWithMe() {
  const toast = useToast();
  const [shares, setShares] = useState([]);
  const [loading, setLoading] = useState(true);
  const [downloading, setDownloading] = useState(null);
  const [previewFile, setPreviewFile] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const result = await API.receivedShares();
      setShares(Array.isArray(result) ? result : (result?.content || result?.shares || []));
    } catch (error) {
      toast(error.message || 'Could not load files shared with you', 'err');
    } finally {
      setLoading(false);
    }
  }, [toast]);

  useEffect(() => { load(); }, [load]);

  const download = async (share) => {
    if (!canDownload(share.permission) || downloading) return;
    setDownloading(share.shareId);
    try {
      const blob = await API.downloadEmailShare(share.fileId);
      saveBlob(blob, share.fileName);
    } catch (error) {
      toast(error.message || 'You do not have permission to download this file', 'err');
    } finally {
      setDownloading(null);
    }
  };

  return (
    <section className="max-w-6xl mx-auto w-full">
      <div className="flex flex-wrap items-start justify-between gap-4 mb-7">
        <div>
          <div className="flex items-center gap-2 text-violet-500 mb-2">
            <Users size={19} />
            <span className="text-xs font-bold uppercase tracking-[0.18em]">Your shared workspace</span>
          </div>
          <h1 className="text-2xl md:text-3xl font-extrabold">Shared with me</h1>
          <p className="opacity-60 text-sm mt-2">Files other CloudVault users have shared with this account.</p>
        </div>
        <button type="button" onClick={load} disabled={loading} className="btn-ghost glass">
          <RefreshCw size={16} className={loading ? 'animate-spin' : ''} /> Refresh
        </button>
      </div>

      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {Array.from({ length: 3 }).map((_, i) => <div key={i} className="glass rounded-2xl h-44 animate-pulse" />)}
        </div>
      ) : shares.length === 0 ? (
        <div className="glass rounded-3xl p-10 md:p-16 text-center">
          <div className="mx-auto mb-5 grid place-items-center w-16 h-16 rounded-2xl bg-violet-500/10 text-violet-500">
            <Users size={30} />
          </div>
          <h2 className="text-xl font-bold">Nothing shared with you yet</h2>
          <p className="opacity-60 text-sm max-w-md mx-auto mt-2">
            When someone shares a file with your registered email address, it will appear here automatically.
          </p>
        </div>
      ) : (
        <>
          <div className="flex items-center justify-between mb-4">
            <p className="text-sm opacity-60">{shares.length} {shares.length === 1 ? 'file' : 'files'} shared with you</p>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
            {shares.map((share) => (
              <article key={share.shareId} className="glass rounded-2xl p-5 flex flex-col min-w-0">
                <div className="flex items-start gap-3">
                  <div className="shrink-0"><FileIcon type={kind(share.mimeType)} size={48} /></div>
                  <div className="min-w-0 flex-1">
                    <h2 className="font-bold truncate" title={share.fileName}>{share.fileName}</h2>
                    <p className="text-xs opacity-55 mt-1">{fmtSize(share.sizeBytes)}</p>
                  </div>
                </div>

                <div className="mt-5 space-y-2 text-sm">
                  <div className="flex items-center gap-2 opacity-75">
                    <Users size={14} className="shrink-0" />
                    <span className="truncate">From {share.ownerName} · {share.ownerEmail}</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <ShieldCheck size={14} className="text-violet-500 shrink-0" />
                    <span className="font-semibold">{share.permission} access</span>
                  </div>
                  <div className="flex items-center gap-2 opacity-60 text-xs">
                    <Clock3 size={13} className="shrink-0" />
                    <span>Shared {fmtDate(share.sharedAt)}</span>
                  </div>
                  {share.expiresAt && (
                    <div className="text-xs opacity-60">Expires {fmtDate(share.expiresAt)}</div>
                  )}
                </div>

                <div className="mt-auto pt-5 space-y-2">
                  <button
                    type="button"
                    onClick={() => setPreviewFile({
                      id: share.fileId,
                      name: share.fileName,
                      mimeType: share.mimeType,
                      sizeBytes: share.sizeBytes,
                      shared: true,
                      canDownload: canDownload(share.permission),
                    })}
                    className="btn-ghost glass w-full"
                  >
                    <Eye size={16} /> Preview file
                  </button>
                  {canDownload(share.permission) ? (
                    <button
                      type="button"
                      onClick={() => download(share)}
                      disabled={downloading === share.shareId}
                      className="btn-primary w-full"
                    >
                      {downloading === share.shareId
                        ? <RefreshCw size={16} className="animate-spin" />
                        : <Download size={16} />}
                      {downloading === share.shareId ? 'Preparing download…' : 'Download file'}
                    </button>
                  ) : (
                    <div className="rounded-xl bg-violet-500/10 text-violet-600 dark:text-violet-300 p-3 text-xs flex items-start gap-2">
                      <ShieldCheck size={15} className="shrink-0 mt-0.5" />
                      <span>View-only access. You can preview supported file types, but downloading is not permitted.</span>
                    </div>
                  )}
                </div>
              </article>
            ))}
          </div>
        </>
      )}
      {previewFile && (
        <PreviewModal file={previewFile} onClose={() => setPreviewFile(null)} />
      )}
    </section>
  );
}
