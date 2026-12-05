import ProjectFile from '../ProjectFile';
import { useRef, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle,
  FormControl, InputLabel, MenuItem, Select, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, TextField,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import UploadFileIcon from '@mui/icons-material/UploadFile';
import { billApi } from '../../api';
import fmt from '../../utils/currency';

const CATEGORIES = ['RUNNING', 'LABOUR', 'MATERIAL', 'FINAL', 'EXTRA_WORK'];

export default function ProjectBillsTab({ projectId }) {
  const queryClient = useQueryClient();
  const fileRef = useRef();
  const [createOpen, setCreateOpen] = useState(false);
  const [uploadOpen, setUploadOpen] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    category: 'RUNNING', billNumber: '', amount: '',
    billDate: new Date().toISOString().split('T')[0], notes: '',
  });

  const { data: bills } = useQuery({
    queryKey: ['bills', projectId],
    queryFn: () => billApi.list(projectId).then((r) => r.data.data),
  });

  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['bills', projectId] });
    queryClient.invalidateQueries({ queryKey: ['financial-summary', projectId] });
  };

  const createMutation = useMutation({
    mutationFn: (data) => billApi.create(projectId, data),
    onSuccess: () => { invalidate(); setCreateOpen(false); },
    onError: (e) => setError(e.response?.data?.message || 'Failed'),
  });

  const uploadMutation = useMutation({
    mutationFn: (fd) => billApi.upload(projectId, fd),
    onSuccess: () => { invalidate(); setUploadOpen(false); },
    onError: (e) => setError(e.response?.data?.message || 'Upload failed'),
  });

  const handleUpload = () => {
    const file = fileRef.current?.files?.[0];
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    fd.append('category', form.category);
    fd.append('amount', form.amount);
    fd.append('billDate', form.billDate);
    if (form.billNumber) fd.append('billNumber', form.billNumber);
    if (form.notes) fd.append('notes', form.notes);
    uploadMutation.mutate(fd);
  };

  return (
    <Box>
      <Box display="flex" gap={1} mb={2}>
        <Button size="small" startIcon={<AddIcon />} variant="contained" onClick={() => setCreateOpen(true)}>Add Bill</Button>
        <Button size="small" startIcon={<UploadFileIcon />} variant="outlined" onClick={() => setUploadOpen(true)}>Upload</Button>
      </Box>
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Number</TableCell>
              <TableCell>Category</TableCell>
              <TableCell align="right">Amount</TableCell>
              <TableCell>File</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {bills?.length === 0 ? (
              <TableRow><TableCell colSpan={5} align="center">No bills yet</TableCell></TableRow>
            ) : bills?.map((b) => (
              <TableRow key={b.id}>
                <TableCell>{b.billDate}</TableCell>
                <TableCell>{b.billNumber || '—'}</TableCell>
                <TableCell><Chip label={b.category} size="small" /></TableCell>
                <TableCell align="right">{fmt(b.amount)}</TableCell>
                <TableCell>
                  {b.filePath ? <ProjectFile path={b.filePath} name={b.fileName} /> : '—'}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={createOpen} onClose={() => setCreateOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add Bill</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <FormControl fullWidth margin="normal">
            <InputLabel>Category</InputLabel>
            <Select value={form.category} label="Category" onChange={(e) => setForm((p) => ({ ...p, category: e.target.value }))}>
              {CATEGORIES.map((c) => <MenuItem key={c} value={c}>{c.replace('_', ' ')}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth label="Bill Number" margin="normal" value={form.billNumber}
            onChange={(e) => setForm((p) => ({ ...p, billNumber: e.target.value }))} />
          <TextField fullWidth type="number" label="Amount" margin="normal" required value={form.amount}
            onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} />
          <TextField fullWidth type="date" label="Date" margin="normal" value={form.billDate}
            onChange={(e) => setForm((p) => ({ ...p, billDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <TextField fullWidth label="Notes" margin="normal" value={form.notes}
            onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCreateOpen(false)}>Cancel</Button>
          <Button variant="contained" disabled={!form.amount} onClick={() => createMutation.mutate({
            ...form, amount: parseFloat(form.amount),
          })}>Save</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={uploadOpen} onClose={() => setUploadOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Upload Bill Document</DialogTitle>
        <DialogContent>
          <input type="file" ref={fileRef} accept=".pdf,.doc,.docx,.xls,.xlsx,.jpg,.png" style={{ marginTop: 16 }} />
          <FormControl fullWidth margin="normal">
            <InputLabel>Category</InputLabel>
            <Select value={form.category} label="Category" onChange={(e) => setForm((p) => ({ ...p, category: e.target.value }))}>
              {CATEGORIES.map((c) => <MenuItem key={c} value={c}>{c}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth type="number" label="Amount" margin="normal" required value={form.amount}
            onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} />
          <TextField fullWidth type="date" label="Date" margin="normal" value={form.billDate}
            onChange={(e) => setForm((p) => ({ ...p, billDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setUploadOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleUpload}>Upload</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
