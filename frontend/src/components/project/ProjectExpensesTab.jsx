import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle,
  FormControl, InputLabel, MenuItem, Select, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, TextField,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { expenseApi } from '../../api';
import fmt from '../../utils/currency';

const PAYMENT_METHODS = ['CASH', 'BANK_TRANSFER', 'UPI', 'CHEQUE', 'OTHER'];

export default function ProjectExpensesTab({ projectId }) {
  const queryClient = useQueryClient();
  const [createOpen, setCreateOpen] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    category: '', description: '', amount: '',
    expenseDate: new Date().toISOString().split('T')[0],
    paymentMethod: 'CASH', notes: '',
  });

  const { data: expenses } = useQuery({
    queryKey: ['expenses', projectId],
    queryFn: () => expenseApi.list(projectId).then((r) => r.data.data),
  });

  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['expenses', projectId] });
    queryClient.invalidateQueries({ queryKey: ['financial-summary', projectId] });
    queryClient.invalidateQueries({ queryKey: ['timeline', projectId] });
  };

  const createMutation = useMutation({
    mutationFn: (data) => expenseApi.create(projectId, data),
    onSuccess: () => { invalidate(); setCreateOpen(false); setError(''); },
    onError: (e) => setError(e.response?.data?.message || 'Failed'),
  });

  return (
    <Box>
      <Box display="flex" gap={1} mb={2}>
        <Button size="small" startIcon={<AddIcon />} variant="contained" onClick={() => setCreateOpen(true)}>
          Add Expense
        </Button>
      </Box>
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Description</TableCell>
              <TableCell>Category</TableCell>
              <TableCell>Method</TableCell>
              <TableCell align="right">Amount</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {expenses?.length === 0 ? (
              <TableRow><TableCell colSpan={5} align="center">No expenses yet</TableCell></TableRow>
            ) : expenses?.map((e) => (
              <TableRow key={e.id}>
                <TableCell>{e.expenseDate}</TableCell>
                <TableCell>{e.description}</TableCell>
                <TableCell>{e.category || '—'}</TableCell>
                <TableCell>{e.paymentMethod?.replace('_', ' ') || '—'}</TableCell>
                <TableCell align="right">{fmt(e.amount)}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={createOpen} onClose={() => setCreateOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add Expense</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <TextField fullWidth label="Description" margin="normal" required value={form.description}
            onChange={(e) => setForm((p) => ({ ...p, description: e.target.value }))} />
          <TextField fullWidth label="Category" margin="normal" value={form.category}
            onChange={(e) => setForm((p) => ({ ...p, category: e.target.value }))} />
          <TextField fullWidth type="number" label="Amount" margin="normal" required value={form.amount}
            onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} />
          <TextField fullWidth type="date" label="Date" margin="normal" value={form.expenseDate}
            onChange={(e) => setForm((p) => ({ ...p, expenseDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <FormControl fullWidth margin="normal">
            <InputLabel>Payment Method</InputLabel>
            <Select value={form.paymentMethod} label="Payment Method"
              onChange={(e) => setForm((p) => ({ ...p, paymentMethod: e.target.value }))}>
              {PAYMENT_METHODS.map((m) => <MenuItem key={m} value={m}>{m.replace('_', ' ')}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth label="Notes" margin="normal" value={form.notes}
            onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCreateOpen(false)}>Cancel</Button>
          <Button variant="contained" disabled={!form.description || !form.amount} onClick={() => createMutation.mutate({
            ...form,
            amount: parseFloat(form.amount),
            category: form.category || undefined,
            notes: form.notes || undefined,
          })}>Save</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
