import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Download, Eye, ShieldAlert } from 'lucide-react';
import { API } from '../api/client';
import FileIcon from '../components/FileIcon';
import Loader from '../components/Loader';
import Logo from '../components/Logo';
import { useToast } from '../context/ToastContext';
import { fmtDate, fmtSize, kind, saveBlob } from '../utils/format';

export default function SharedFile() {
  const { token } = useParams();
  const toast = useToast();
  const [file, setFile] = useState(null);
  const [err, setErr] = useState('');
  const [downloading, setDownloading] = useState(false);

  useEffect(() => {
    let alive = true;
    setFile(null);
    setErr('');
    API.sharedMeta(token)
      .then((result) => { if (alive) setFile(result?.file || result); })
      .catch((error) => { if (alive) setErr(error.message || 'This sharing link is unavailable'); });
    return () => { alive = false; };
  }, [token]);

  const download = async () => {
    if (downloading) return;
    setDownloading(true);
    try {
      const blob = await API.sharedDownload(token);
      saveBlob(blob, file.name);
    } catch (error) {
      toast(error.message || 'You do not have permission to download this file', 'err');
    } finally {
      setDownloading(false);
    }
  };

  if (!file && !err) return <Loader />;
  const permission = file?.permission || file?.sharePermission || file?.accessPermission;
  const canDownload = !permission || permission === 'DOWNLOAD' || permission === 'EDIT' || permission === 'SHARE';
  const mimeType = file?.mimeType || file?.contentType;

  return (
    <div className="min-h-screen grid place-items-center p-4">
      <motion.div initial={{ opacity: 0, y: 40, scale: 0.9 }} animate={{ opacity: 1, y: 0, scale: 1 }} className="glass rounded-[2rem] p-8 w-full max-w-md text-center">
        <Link to="/" className="inline-block mb-8"><Logo /></Link>
        {err ? (
          <>
            <div className="mx-auto mb-4 grid place-items-center w-16 h-16 rounded-2xl bg-rose-500/10 text-rose-500"><ShieldAlert size={30} /></div>
            <h1 className="text-2xl font-extrabold">Link unavailable</h1>
            <p className="opacity-60 mt-2 text-sm">{err}. It may have expired, been revoked, or be invalid.</p>
          </>
        ) : (
          <>
            <motion.div animate={{ y: [0, -10, 0] }} transition={{ repeat: Infinity, duration: 3 }} className="inline-block">
              <FileIcon type={kind(mimeType)} size={88} />
            </motion.div>
            <h1 className="text-2xl font-extrabold mt-5 break-words">{file.name}</h1>
            {file.sizeBytes != null && <p className="opacity-60 mt-1">{fmtSize(file.sizeBytes)}</p>}
            {file.createdAt && <p className="opacity-60 text-sm">Uploaded {fmtDate(file.createdAt)}</p>}
            {permission && (
              <p className="inline-flex items-center gap-1.5 mt-4 px-3 py-1.5 rounded-full bg-violet-500/10 text-violet-500 text-xs font-semibold">
                <Eye size={13} /> {permission} access
              </p>
            )}
            {canDownload ? (
              <button onClick={download} disabled={downloading} className="btn-primary w-full mt-6 !py-3">
                <Download size={18} /> {downloading ? 'Preparing download…' : 'Download file'}
              </button>
            ) : (
              <p className="mt-6 rounded-xl bg-amber-500/10 text-amber-600 dark:text-amber-300 p-3 text-sm">
                This share allows viewing only. Download access has not been granted.
              </p>
            )}
          </>
        )}
      </motion.div>
    </div>
  );
}
