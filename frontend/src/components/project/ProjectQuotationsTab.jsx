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
import { quotationApi } from '../../api';
import fmt from '../../utils/currency';

const STATUSES = ['DRAFT', 'SUBMITTED', 'ACCEPTED', 'REJECTED', 'REVISED'];
const STATUS_COLORS = { DRAFT: 'default', SUBMITTED: 'info', ACCEPTED: 'success', REJECTED: 'error', REVISED: 'warning' };

export default function ProjectQuotationsTab({ projectId }) {
  const queryClient = useQueryClient();
  const fileRef = useRef();
  const [createOpen, setCreateOpen] = useState(false);
  const [uploadOpen, setUploadOpen] = useState(false);
  const [form, setForm] = useState({ quotationDate: new Date().toISOString().split('T')[0], amount: '', remarks: '' });
  const [error, setError] = useState('');

  const { data: quotations } = useQuery({
    queryKey: ['quotations', projectId],
    queryFn: () => quotationApi.list(projectId).then((r) => r.data.data),
  });

  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['quotations', projectId] });
    queryClient.invalidateQueries({ queryKey: ['financial-summary', projectId] });
  };

  const createMutation = useMutation({
    mutationFn: (data) => quotationApi.create(projectId, data),
    onSuccess: () => { invalidate(); setCreateOpen(false); setError(''); },
    onError: (e) => setError(e.response?.data?.message || 'Failed'),
  });

  const uploadMutation = useMutation({
    mutationFn: (fd) => quotationApi.upload(projectId, fd),
    onSuccess: () => { invalidate(); setUploadOpen(false); setError(''); },
    onError: (e) => setError(e.response?.data?.message || 'Upload failed'),
  });

  const statusMutation = useMutation({
    mutationFn: ({ id, status }) => quotationApi.updateStatus(projectId, id, status),
    onSuccess: invalidate,
  });

  const reviseMutation = useMutation({
    mutationFn: (id) => quotationApi.revise(projectId, id),
    onSuccess: invalidate,
  });

  const handleUpload = (e) => {
    e.preventDefault();
    const file = fileRef.current?.files?.[0];
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    if (form.quotationDate) fd.append('quotationDate', form.quotationDate);
    if (form.amount) fd.append('amount', form.amount);
    if (form.remarks) fd.append('remarks', form.remarks);
    uploadMutation.mutate(fd);
  };

  return (
    <Box>
      <Box display="flex" gap={1} mb={2}>
        <Button size="small" startIcon={<AddIcon />} variant="contained" onClick={() => setCreateOpen(true)}>Create</Button>
        <Button size="small" startIcon={<UploadFileIcon />} variant="outlined" onClick={() => setUploadOpen(true)}>Upload File</Button>
      </Box>

      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Ver</TableCell>
              <TableCell>Date</TableCell>
              <TableCell>Amount</TableCell>
              <TableCell>Status</TableCell>
              <TableCell>Source</TableCell>
              <TableCell>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {quotations?.length === 0 ? (
              <TableRow><TableCell colSpan={6} align="center">No quotations yet</TableCell></TableRow>
            ) : quotations?.map((q) => (
              <TableRow key={q.id}>
                <TableCell>v{q.version}</TableCell>
                <TableCell>{q.quotationDate}</TableCell>
                <TableCell>{fmt(q.amount)}</TableCell>
                <TableCell><Chip label={q.status} size="small" color={STATUS_COLORS[q.status] || 'default'} /></TableCell>
                <TableCell>{q.source}</TableCell>
                <TableCell>
                  <FormControl size="small" sx={{ minWidth: 110, mr: 1 }}>
                    <Select value={q.status} onChange={(e) => statusMutation.mutate({ id: q.id, status: e.target.value })}>
                      {STATUSES.map((s) => <MenuItem key={s} value={s}>{s}</MenuItem>)}
                    </Select>
                  </FormControl>
                  {q.filePath && (
                    <ProjectFile path={q.filePath} name={q.fileName} />
                  )}
                  <Button size="small" onClick={() => reviseMutation.mutate(q.id)}>Revise</Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={createOpen} onClose={() => setCreateOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Create Quotation</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <TextField fullWidth type="date" label="Date" margin="normal" value={form.quotationDate}
            onChange={(e) => setForm((p) => ({ ...p, quotationDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <TextField fullWidth type="number" label="Amount" margin="normal" value={form.amount}
            onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} />
          <TextField fullWidth label="Remarks" margin="normal" multiline rows={2} value={form.remarks}
            onChange={(e) => setForm((p) => ({ ...p, remarks: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCreateOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={() => createMutation.mutate({
            quotationDate: form.quotationDate,
            amount: form.amount ? parseFloat(form.amount) : null,
            remarks: form.remarks || undefined,
          })}>Save</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={uploadOpen} onClose={() => setUploadOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Upload Quotation (PDF, Word, Excel)</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <input type="file" ref={fileRef} accept=".pdf,.doc,.docx,.xls,.xlsx" style={{ marginTop: 16 }} />
          <TextField fullWidth type="date" label="Date" margin="normal" value={form.quotationDate}
            onChange={(e) => setForm((p) => ({ ...p, quotationDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <TextField fullWidth type="number" label="Amount" margin="normal" value={form.amount}
            onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setUploadOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleUpload}>Upload</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
