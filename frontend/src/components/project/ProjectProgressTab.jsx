import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle,
  LinearProgress, Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  TextField, Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { progressApi } from '../../api';

export default function ProjectProgressTab({ projectId }) {
  const queryClient = useQueryClient();
  const [createOpen, setCreateOpen] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    title: '', description: '', progressPercent: 0,
    reportedDate: new Date().toISOString().split('T')[0], notes: '',
  });

  const { data: entries } = useQuery({
    queryKey: ['progress', projectId],
    queryFn: () => progressApi.list(projectId).then((r) => r.data.data),
  });

  const { data: latestPercent } = useQuery({
    queryKey: ['progress-latest', projectId],
    queryFn: () => progressApi.latest(projectId).then((r) => r.data.data),
  });

  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['progress', projectId] });
    queryClient.invalidateQueries({ queryKey: ['progress-latest', projectId] });
    queryClient.invalidateQueries({ queryKey: ['timeline', projectId] });
  };

  const createMutation = useMutation({
    mutationFn: (data) => progressApi.create(projectId, data),
    onSuccess: () => { invalidate(); setCreateOpen(false); setError(''); },
    onError: (e) => setError(e.response?.data?.message || 'Failed'),
  });

  return (
    <Box>
      <Box mb={3} p={2} sx={{ bgcolor: 'action.hover', borderRadius: 2 }}>
        <Typography variant="overline" color="text.secondary">Current Progress</Typography>
        <Box display="flex" alignItems="center" gap={2} mt={1}>
          <LinearProgress variant="determinate" value={latestPercent ?? 0} sx={{ flex: 1, height: 10, borderRadius: 5 }} />
          <Typography variant="h6">{latestPercent ?? 0}%</Typography>
        </Box>
      </Box>

      <Box display="flex" gap={1} mb={2}>
        <Button size="small" startIcon={<AddIcon />} variant="contained" onClick={() => setCreateOpen(true)}>
          Record Progress
        </Button>
      </Box>

      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Title</TableCell>
              <TableCell>Progress</TableCell>
              <TableCell>Notes</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {entries?.length === 0 ? (
              <TableRow><TableCell colSpan={4} align="center">No progress entries yet</TableCell></TableRow>
            ) : entries?.map((p) => (
              <TableRow key={p.id}>
                <TableCell>{p.reportedDate}</TableCell>
                <TableCell>{p.title}</TableCell>
                <TableCell>{p.progressPercent}%</TableCell>
                <TableCell>{p.notes || '—'}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={createOpen} onClose={() => setCreateOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Record Progress</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <TextField fullWidth label="Title" margin="normal" required value={form.title}
            onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))} />
          <TextField fullWidth label="Description" margin="normal" multiline rows={2} value={form.description}
            onChange={(e) => setForm((p) => ({ ...p, description: e.target.value }))} />
          <TextField fullWidth type="number" label="Progress %" margin="normal" required
            inputProps={{ min: 0, max: 100 }} value={form.progressPercent}
            onChange={(e) => setForm((p) => ({ ...p, progressPercent: parseInt(e.target.value, 10) || 0 }))} />
          <TextField fullWidth type="date" label="Date" margin="normal" value={form.reportedDate}
            onChange={(e) => setForm((p) => ({ ...p, reportedDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <TextField fullWidth label="Notes" margin="normal" value={form.notes}
            onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCreateOpen(false)}>Cancel</Button>
          <Button variant="contained" disabled={!form.title} onClick={() => createMutation.mutate({
            ...form,
            description: form.description || undefined,
            notes: form.notes || undefined,
          })}>Save</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
