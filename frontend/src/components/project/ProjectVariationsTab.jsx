import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle,
  FormControl, InputLabel, MenuItem, Select, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, TextField,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { variationApi } from '../../api';
import fmt from '../../utils/currency';

const TYPES = [
  { value: 'EXTRA_WORK', label: 'Extra Work' },
  { value: 'REDUCED_WORK', label: 'Reduced Work' },
  { value: 'SCOPE_CHANGE', label: 'Scope Change' },
  { value: 'RATE_REVISION', label: 'Rate Revision' },
];

export default function ProjectVariationsTab({ projectId }) {
  const queryClient = useQueryClient();
  const [open, setOpen] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    variationType: 'EXTRA_WORK', title: '', description: '', amount: '',
    effectiveDate: new Date().toISOString().split('T')[0], notes: '',
  });

  const { data: variations } = useQuery({
    queryKey: ['variations', projectId],
    queryFn: () => variationApi.list(projectId).then((r) => r.data.data),
  });

  const mutation = useMutation({
    mutationFn: (data) => variationApi.create(projectId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['variations', projectId] });
      queryClient.invalidateQueries({ queryKey: ['financial-summary', projectId] });
      setOpen(false);
      setError('');
    },
    onError: (e) => setError(e.response?.data?.message || 'Failed'),
  });

  return (
    <Box>
      <Button size="small" startIcon={<AddIcon />} variant="contained" sx={{ mb: 2 }} onClick={() => setOpen(true)}>
        Add Variation
      </Button>
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Type</TableCell>
              <TableCell>Title</TableCell>
              <TableCell align="right">Amount</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {variations?.length === 0 ? (
              <TableRow><TableCell colSpan={4} align="center">No variations recorded</TableCell></TableRow>
            ) : variations?.map((v) => (
              <TableRow key={v.id}>
                <TableCell>{v.effectiveDate}</TableCell>
                <TableCell><Chip label={v.variationType.replace('_', ' ')} size="small" /></TableCell>
                <TableCell>{v.title}</TableCell>
                <TableCell align="right">{fmt(v.amount)}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Record Variation / Extra Work</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <FormControl fullWidth margin="normal">
            <InputLabel>Type</InputLabel>
            <Select value={form.variationType} label="Type"
              onChange={(e) => setForm((p) => ({ ...p, variationType: e.target.value }))}>
              {TYPES.map((t) => <MenuItem key={t.value} value={t.value}>{t.label}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth label="Title" margin="normal" required value={form.title}
            onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))} />
          <TextField fullWidth label="Description" margin="normal" multiline rows={2} value={form.description}
            onChange={(e) => setForm((p) => ({ ...p, description: e.target.value }))} />
          <TextField fullWidth type="number" label="Amount" margin="normal" value={form.amount}
            onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} />
          <TextField fullWidth type="date" label="Effective Date" margin="normal" value={form.effectiveDate}
            onChange={(e) => setForm((p) => ({ ...p, effectiveDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" disabled={!form.title} onClick={() => mutation.mutate({
            ...form,
            amount: form.amount ? parseFloat(form.amount) : null,
          })}>Save</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
