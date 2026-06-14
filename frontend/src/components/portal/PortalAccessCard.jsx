import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert, Box, Button, Card, CardContent, Dialog, DialogActions, DialogContent,
  DialogTitle, FormControl, InputLabel, MenuItem, Select, TextField, Typography,
} from '@mui/material';
import VpnKeyIcon from '@mui/icons-material/VpnKey';
import { portalAccessApi } from '../../api';

export default function PortalAccessCard({ type, entityId, defaultEmail }) {
  const queryClient = useQueryClient();
  const [open, setOpen] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({ email: defaultEmail || '', password: '', portalType: 'CLIENT' });

  const queryKey = type === 'labour' ? ['portal-access', 'labour', entityId] : ['portal-access', 'person', entityId];

  const { data: status } = useQuery({
    queryKey,
    queryFn: () =>
      (type === 'labour'
        ? portalAccessApi.getLabour(entityId)
        : portalAccessApi.getPerson(entityId)
      ).then((r) => r.data.data),
  });

  const invalidate = () => queryClient.invalidateQueries({ queryKey });

  const createMutation = useMutation({
    mutationFn: (data) =>
      type === 'labour'
        ? portalAccessApi.createLabour(entityId, data)
        : portalAccessApi.createPerson(entityId, data),
    onSuccess: () => { invalidate(); setOpen(false); setError(''); },
    onError: (e) => setError(e.response?.data?.message || 'Failed to create portal access'),
  });

  const revokeMutation = useMutation({
    mutationFn: () =>
      type === 'labour'
        ? portalAccessApi.revokeLabour(entityId)
        : portalAccessApi.revokePerson(entityId),
    onSuccess: invalidate,
  });

  return (
    <Card variant="outlined" sx={{ mb: 3 }}>
      <CardContent>
        <Box display="flex" alignItems="center" gap={1} mb={1}>
          <VpnKeyIcon color="primary" fontSize="small" />
          <Typography variant="h6">Portal Access</Typography>
        </Box>
        <Typography variant="body2" color="text.secondary" mb={2}>
          {type === 'labour'
            ? 'Give this labourer a login to view their attendance, payments, and settlement.'
            : 'Give this contact a login to view assigned projects in the client or engineer portal.'}
        </Typography>

        {status?.enabled ? (
          <Box>
            <Typography variant="body2">
              <strong>Active</strong> — {status.email} ({status.portalType || 'LABOUR'})
            </Typography>
            <Button
              color="error"
              size="small"
              sx={{ mt: 1 }}
              onClick={() => {
                if (window.confirm('Revoke portal access? They will no longer be able to sign in.')) {
                  revokeMutation.mutate();
                }
              }}
            >
              Revoke Access
            </Button>
          </Box>
        ) : (
          <Button variant="outlined" size="small" onClick={() => {
            setForm({ email: defaultEmail || '', password: '', portalType: 'CLIENT' });
            setOpen(true);
          }}>
            Enable Portal Login
          </Button>
        )}
      </CardContent>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Create Portal Login</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2, mt: 1 }}>{error}</Alert>}
          <TextField fullWidth label="Login Email" type="email" margin="normal" required
            value={form.email} onChange={(e) => setForm((p) => ({ ...p, email: e.target.value }))} />
          <TextField fullWidth label="Password" type="password" margin="normal" required
            helperText="Minimum 8 characters"
            value={form.password} onChange={(e) => setForm((p) => ({ ...p, password: e.target.value }))} />
          {type === 'person' && (
            <FormControl fullWidth margin="normal">
              <InputLabel>Portal Type</InputLabel>
              <Select value={form.portalType} label="Portal Type"
                onChange={(e) => setForm((p) => ({ ...p, portalType: e.target.value }))}>
                <MenuItem value="CLIENT">Client Portal</MenuItem>
                <MenuItem value="ENGINEER">Engineer Portal</MenuItem>
              </Select>
            </FormControl>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" disabled={!form.email || form.password.length < 8}
            onClick={() => createMutation.mutate({
              email: form.email,
              password: form.password,
              ...(type === 'person' ? { portalType: form.portalType } : {}),
            })}>
            Create Login
          </Button>
        </DialogActions>
      </Dialog>
    </Card>
  );
}
