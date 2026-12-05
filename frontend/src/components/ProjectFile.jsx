import { useEffect, useState } from 'react';
import { Alert, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle } from '@mui/material';
import api from '../api/client';

export default function ProjectFile({ path, name, thumbnail = false }) {
  const [open, setOpen] = useState(false);
  const [file, setFile] = useState(null);
  const [error, setError] = useState(false);
  const load = thumbnail || open;

  useEffect(() => {
    if (!load) return;
    const request = new AbortController();
    let url;
    setFile(null);
    setError(false);
    api.get('/files/' + path, { responseType: 'blob', signal: request.signal })
      .then(({ data }) => {
        if (request.signal.aborted) return;
        url = URL.createObjectURL(data);
        setFile({ url, type: data.type });
      })
      .catch(() => { if (!request.signal.aborted) setError(true); });
    return () => {
      request.abort();
      if (url) URL.revokeObjectURL(url);
    };
  }, [load, path]);

  const image = file && ['image/jpeg', 'image/png'].includes(file.type);
  const filename = name || path.split('/').pop();
  return (
    <>
      <Button size="small" onClick={() => setOpen(true)}>
        {thumbnail && image
          ? <Box component="img" src={file.url} alt={filename} sx={{ width: 48, height: 48, objectFit: 'cover' }} />
          : 'View'}
      </Button>
      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="md">
        <DialogTitle>{filename}</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error">Unable to open this file.</Alert>}
          {!error && !file && 'Loading file…'}
          {image && <Box component="img" src={file.url} alt={filename} sx={{ maxWidth: '100%' }} />}
          {file?.type === 'application/pdf' && (
            <iframe src={file.url} title={filename} style={{ width: '100%', height: '65vh', border: 0 }} />
          )}
          {file && !image && file.type !== 'application/pdf' && 'Download this file to open it.'}
        </DialogContent>
        <DialogActions>
          {file && <Button href={file.url} download={filename}>Download</Button>}
          <Button onClick={() => setOpen(false)}>Close</Button>
        </DialogActions>
      </Dialog>
    </>
  );
}
