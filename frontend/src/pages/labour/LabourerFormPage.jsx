import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Grid,
  TextField,
  Typography,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { labourApi } from '../../api';

export default function LabourerFormPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [form, setForm] = useState({ name: '', phone: '', address: '', wageRate: '', notes: '' });
  const [error, setError] = useState('');

  const { data: labourer } = useQuery({
    queryKey: ['labourer', id],
    queryFn: () => labourApi.get(id).then((r) => r.data.data),
    enabled: isEdit,
  });

  useEffect(() => {
    if (labourer) {
      setForm({
        name: labourer.name || '',
        phone: labourer.phone || '',
        address: labourer.address || '',
        wageRate: labourer.wageRate?.toString() || '',
        notes: labourer.notes || '',
      });
    }
  }, [labourer]);

  const mutation = useMutation({
    mutationFn: (data) => (isEdit ? labourApi.update(id, data) : labourApi.create(data)),
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['labourers'] });
      if (isEdit) {
        queryClient.invalidateQueries({ queryKey: ['labourer', id] });
        navigate(`/labourers/${id}`);
      } else {
        navigate(`/labourers/${res.data.data.id}`);
      }
    },
    onError: (err) => setError(err.response?.data?.message || 'Failed to save labourer'),
  });

  const handleChange = (field) => (e) => setForm((p) => ({ ...p, [field]: e.target.value }));

  const handleSubmit = (e) => {
    e.preventDefault();
    setError('');
    mutation.mutate({
      ...form,
      wageRate: parseFloat(form.wageRate) || 0,
    });
  };

  return (
    <Box maxWidth={720}>
      <Button startIcon={<ArrowBackIcon />} onClick={() => navigate(-1)} sx={{ mb: 2 }}>Back</Button>
      <Typography variant="h4" gutterBottom>{isEdit ? 'Edit Labourer' : 'Add Labourer'}</Typography>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <Card>
        <CardContent>
          <Box component="form" onSubmit={handleSubmit}>
            <Grid container spacing={2}>
              <Grid item xs={12}>
                <TextField fullWidth label="Name" value={form.name} onChange={handleChange('name')} required />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField fullWidth label="Phone" value={form.phone} onChange={handleChange('phone')} />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Daily Wage Rate"
                  type="number"
                  value={form.wageRate}
                  onChange={handleChange('wageRate')}
                  required
                  inputProps={{ min: 0, step: 0.01 }}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth label="Address" value={form.address} onChange={handleChange('address')} multiline rows={2} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth label="Notes" value={form.notes} onChange={handleChange('notes')} multiline rows={2} />
              </Grid>
            </Grid>
            <Box mt={3} display="flex" gap={2}>
              <Button type="submit" variant="contained" disabled={mutation.isPending}>
                {isEdit ? 'Save Changes' : 'Add Labourer'}
              </Button>
              <Button onClick={() => navigate(-1)}>Cancel</Button>
            </Box>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
}
