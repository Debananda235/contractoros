import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle,
  FormControl, InputLabel, MenuItem, Select, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, TextField,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { materialApi, personApi } from '../../api';
import fmt from '../../utils/currency';

const RESPONSIBILITIES = ['CONTRACTOR', 'CLIENT', 'SUPPLIER'];

export default function ProjectMaterialsTab({ projectId }) {
  const queryClient = useQueryClient();
  const [createOpen, setCreateOpen] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    name: '', quantity: '', unit: '', unitCost: '', totalCost: '',
    responsibility: 'CONTRACTOR', supplierPersonId: '', notes: '',
  });

  const { data: materials } = useQuery({
    queryKey: ['materials', projectId],
    queryFn: () => materialApi.list(projectId).then((r) => r.data.data),
  });

  const { data: persons } = useQuery({
    queryKey: ['persons'],
    queryFn: () => personApi.list().then((r) => r.data.data),
  });

  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['materials', projectId] });
    queryClient.invalidateQueries({ queryKey: ['financial-summary', projectId] });
    queryClient.invalidateQueries({ queryKey: ['timeline', projectId] });
  };

  const createMutation = useMutation({
    mutationFn: (data) => materialApi.create(projectId, data),
    onSuccess: () => { invalidate(); setCreateOpen(false); setError(''); },
    onError: (e) => setError(e.response?.data?.message || 'Failed'),
  });

  const handleSave = () => {
    const qty = form.quantity ? parseFloat(form.quantity) : undefined;
    const unitCost = form.unitCost ? parseFloat(form.unitCost) : undefined;
    let totalCost = form.totalCost ? parseFloat(form.totalCost) : undefined;
    if (!totalCost && qty && unitCost) totalCost = qty * unitCost;

    createMutation.mutate({
      name: form.name,
      quantity: qty,
      unit: form.unit || undefined,
      unitCost,
      totalCost,
      responsibility: form.responsibility,
      supplierPersonId: form.supplierPersonId ? Number(form.supplierPersonId) : undefined,
      notes: form.notes || undefined,
    });
  };

  return (
    <Box>
      <Box display="flex" gap={1} mb={2}>
        <Button size="small" startIcon={<AddIcon />} variant="contained" onClick={() => setCreateOpen(true)}>
          Add Material
        </Button>
      </Box>
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Name</TableCell>
              <TableCell>Qty</TableCell>
              <TableCell>Responsibility</TableCell>
              <TableCell>Supplier</TableCell>
              <TableCell align="right">Cost</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {materials?.length === 0 ? (
              <TableRow><TableCell colSpan={5} align="center">No materials tracked yet</TableCell></TableRow>
            ) : materials?.map((m) => (
              <TableRow key={m.id}>
                <TableCell>{m.name}</TableCell>
                <TableCell>{m.quantity ? `${m.quantity} ${m.unit || ''}` : '—'}</TableCell>
                <TableCell>
                  <Chip label={m.responsibility} size="small"
                    color={m.responsibility === 'CONTRACTOR' ? 'warning' : 'default'} />
                </TableCell>
                <TableCell>{m.supplierName || '—'}</TableCell>
                <TableCell align="right">{fmt(m.totalCost)}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={createOpen} onClose={() => setCreateOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add Material</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <TextField fullWidth label="Material Name" margin="normal" required value={form.name}
            onChange={(e) => setForm((p) => ({ ...p, name: e.target.value }))} />
          <Box display="flex" gap={2}>
            <TextField fullWidth type="number" label="Quantity" margin="normal" value={form.quantity}
              onChange={(e) => setForm((p) => ({ ...p, quantity: e.target.value }))} />
            <TextField fullWidth label="Unit" margin="normal" value={form.unit}
              onChange={(e) => setForm((p) => ({ ...p, unit: e.target.value }))} />
          </Box>
          <Box display="flex" gap={2}>
            <TextField fullWidth type="number" label="Unit Cost" margin="normal" value={form.unitCost}
              onChange={(e) => setForm((p) => ({ ...p, unitCost: e.target.value }))} />
            <TextField fullWidth type="number" label="Total Cost" margin="normal" value={form.totalCost}
              onChange={(e) => setForm((p) => ({ ...p, totalCost: e.target.value }))} />
          </Box>
          <FormControl fullWidth margin="normal">
            <InputLabel>Responsibility</InputLabel>
            <Select value={form.responsibility} label="Responsibility"
              onChange={(e) => setForm((p) => ({ ...p, responsibility: e.target.value }))}>
              {RESPONSIBILITIES.map((r) => <MenuItem key={r} value={r}>{r}</MenuItem>)}
            </Select>
          </FormControl>
          {form.responsibility === 'SUPPLIER' && (
            <FormControl fullWidth margin="normal">
              <InputLabel>Supplier</InputLabel>
              <Select value={form.supplierPersonId} label="Supplier"
                onChange={(e) => setForm((p) => ({ ...p, supplierPersonId: e.target.value }))}>
                {persons?.map((p) => (
                  <MenuItem key={p.id} value={p.id}>{p.name}</MenuItem>
                ))}
              </Select>
            </FormControl>
          )}
          <TextField fullWidth label="Notes" margin="normal" value={form.notes}
            onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCreateOpen(false)}>Cancel</Button>
          <Button variant="contained" disabled={!form.name} onClick={handleSave}>Save</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
