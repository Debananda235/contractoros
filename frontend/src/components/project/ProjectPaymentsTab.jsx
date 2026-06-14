import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle,
  FormControl, InputLabel, MenuItem, Select, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, TextField,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { personApi, projectPaymentApi } from '../../api';
import fmt from '../../utils/currency';

const PAYMENT_TYPES = [
  { value: 'CLIENT', label: 'Client Payment' },
  { value: 'SUPPLIER', label: 'Supplier Payment' },
  { value: 'REFUND', label: 'Refund' },
  { value: 'ADJUSTMENT', label: 'Adjustment' },
];

const METHODS = ['CASH', 'UPI', 'BANK_TRANSFER', 'CHEQUE'];

export default function ProjectPaymentsTab({ projectId }) {
  const queryClient = useQueryClient();
  const [open, setOpen] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    paymentType: 'CLIENT', amount: '', paymentDate: new Date().toISOString().split('T')[0],
    paymentMethod: 'CASH', personId: '', notes: '',
  });

  const { data: payments } = useQuery({
    queryKey: ['project-payments', projectId],
    queryFn: () => projectPaymentApi.list(projectId).then((r) => r.data.data),
  });

  const { data: persons } = useQuery({
    queryKey: ['persons'],
    queryFn: () => personApi.list().then((r) => r.data.data),
  });

  const mutation = useMutation({
    mutationFn: (data) => projectPaymentApi.create(projectId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['project-payments', projectId] });
      queryClient.invalidateQueries({ queryKey: ['financial-summary', projectId] });
      setOpen(false);
      setError('');
    },
    onError: (e) => setError(e.response?.data?.message || 'Failed'),
  });

  return (
    <Box>
      <Button size="small" startIcon={<AddIcon />} variant="contained" sx={{ mb: 2 }} onClick={() => setOpen(true)}>
        Record Payment
      </Button>
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Type</TableCell>
              <TableCell>Person</TableCell>
              <TableCell>Method</TableCell>
              <TableCell align="right">Amount</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {payments?.length === 0 ? (
              <TableRow><TableCell colSpan={5} align="center">No payments recorded</TableCell></TableRow>
            ) : payments?.map((p) => (
              <TableRow key={p.id}>
                <TableCell>{p.paymentDate}</TableCell>
                <TableCell><Chip label={p.paymentType} size="small" /></TableCell>
                <TableCell>{p.personName || '—'}</TableCell>
                <TableCell>{p.paymentMethod?.replace('_', ' ')}</TableCell>
                <TableCell align="right">{fmt(p.amount)}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Record Payment</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <FormControl fullWidth margin="normal">
            <InputLabel>Type</InputLabel>
            <Select value={form.paymentType} label="Type" onChange={(e) => setForm((p) => ({ ...p, paymentType: e.target.value }))}>
              {PAYMENT_TYPES.map((t) => <MenuItem key={t.value} value={t.value}>{t.label}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth type="number" label="Amount" margin="normal" required value={form.amount}
            onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} />
          <TextField fullWidth type="date" label="Date" margin="normal" value={form.paymentDate}
            onChange={(e) => setForm((p) => ({ ...p, paymentDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <FormControl fullWidth margin="normal">
            <InputLabel>Method</InputLabel>
            <Select value={form.paymentMethod} label="Method" onChange={(e) => setForm((p) => ({ ...p, paymentMethod: e.target.value }))}>
              {METHODS.map((m) => <MenuItem key={m} value={m}>{m.replace('_', ' ')}</MenuItem>)}
            </Select>
          </FormControl>
          <FormControl fullWidth margin="normal">
            <InputLabel>Person (optional)</InputLabel>
            <Select value={form.personId} label="Person (optional)" onChange={(e) => setForm((p) => ({ ...p, personId: e.target.value }))}>
              <MenuItem value="">None</MenuItem>
              {persons?.map((p) => <MenuItem key={p.id} value={p.id}>{p.name}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth label="Notes" margin="normal" value={form.notes}
            onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" disabled={!form.amount} onClick={() => mutation.mutate({
            paymentType: form.paymentType,
            amount: parseFloat(form.amount),
            paymentDate: form.paymentDate,
            paymentMethod: form.paymentMethod,
            personId: form.personId ? Number(form.personId) : undefined,
            notes: form.notes || undefined,
          })}>Save</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
