import { useRef, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle,
  FormControl, InputLabel, MenuItem, Select, Tab, Tabs, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, TextField,
} from '@mui/material';
import UploadFileIcon from '@mui/icons-material/UploadFile';
import { documentApi } from '../../api';

const DOC_TYPES = ['DOCUMENT', 'PHOTO'];

export default function ProjectDocumentsTab({ projectId }) {
  const queryClient = useQueryClient();
  const fileRef = useRef();
  const [uploadOpen, setUploadOpen] = useState(false);
  const [filter, setFilter] = useState('ALL');
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    docType: 'DOCUMENT', title: '', category: '', notes: '',
  });

  const { data: documents } = useQuery({
    queryKey: ['documents', projectId],
    queryFn: () => documentApi.list(projectId).then((r) => r.data.data),
  });

  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['documents', projectId] });
    queryClient.invalidateQueries({ queryKey: ['timeline', projectId] });
  };

  const uploadMutation = useMutation({
    mutationFn: (fd) => documentApi.upload(projectId, fd),
    onSuccess: () => { invalidate(); setUploadOpen(false); setError(''); },
    onError: (e) => setError(e.response?.data?.message || 'Upload failed'),
  });

  const filtered = documents?.filter((d) => filter === 'ALL' || d.docType === filter) ?? [];

  const handleUpload = () => {
    const file = fileRef.current?.files?.[0];
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    fd.append('docType', form.docType);
    if (form.title) fd.append('title', form.title);
    if (form.category) fd.append('category', form.category);
    if (form.notes) fd.append('notes', form.notes);
    uploadMutation.mutate(fd);
  };

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <Tabs value={filter} onChange={(_, v) => setFilter(v)}>
          <Tab label="All" value="ALL" />
          <Tab label="Documents" value="DOCUMENT" />
          <Tab label="Photos" value="PHOTO" />
        </Tabs>
        <Button size="small" startIcon={<UploadFileIcon />} variant="contained" onClick={() => setUploadOpen(true)}>
          Upload
        </Button>
      </Box>

      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Type</TableCell>
              <TableCell>Title</TableCell>
              <TableCell>Category</TableCell>
              <TableCell>File</TableCell>
              <TableCell>Date</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {filtered.length === 0 ? (
              <TableRow><TableCell colSpan={5} align="center">No documents yet</TableCell></TableRow>
            ) : filtered.map((d) => (
              <TableRow key={d.id}>
                <TableCell><Chip label={d.docType} size="small" color={d.docType === 'PHOTO' ? 'secondary' : 'default'} /></TableCell>
                <TableCell>{d.title || d.fileName || '—'}</TableCell>
                <TableCell>{d.category || '—'}</TableCell>
                <TableCell>
                  {d.filePath ? (
                    d.docType === 'PHOTO' ? (
                      <Box component="img" src={`/api/files/${d.filePath}`} alt={d.title}
                        sx={{ width: 48, height: 48, objectFit: 'cover', borderRadius: 1 }} />
                    ) : (
                      <Button size="small" href={`/api/files/${d.filePath}`} target="_blank">View</Button>
                    )
                  ) : '—'}
                </TableCell>
                <TableCell>{d.createdAt?.split('T')[0] || '—'}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={uploadOpen} onClose={() => setUploadOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Upload Document or Photo</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <input type="file" ref={fileRef} accept=".pdf,.doc,.docx,.jpg,.jpeg,.png,.webp" style={{ marginTop: 16 }} />
          <FormControl fullWidth margin="normal">
            <InputLabel>Type</InputLabel>
            <Select value={form.docType} label="Type"
              onChange={(e) => setForm((p) => ({ ...p, docType: e.target.value }))}>
              {DOC_TYPES.map((t) => <MenuItem key={t} value={t}>{t}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth label="Title" margin="normal" value={form.title}
            onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))} />
          <TextField fullWidth label="Category" margin="normal" value={form.category}
            onChange={(e) => setForm((p) => ({ ...p, category: e.target.value }))} />
          <TextField fullWidth label="Notes" margin="normal" value={form.notes}
            onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setUploadOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleUpload} disabled={uploadMutation.isPending}>Upload</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
