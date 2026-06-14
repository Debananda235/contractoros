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
import { personApi } from '../../api';
import PortalAccessCard from '../../components/portal/PortalAccessCard';

export default function PersonFormPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [form, setForm] = useState({
    name: '',
    email: '',
    phone: '',
    company: '',
    address: '',
    notes: '',
  });
  const [error, setError] = useState('');

  const { data: person } = useQuery({
    queryKey: ['person', id],
    queryFn: () => personApi.get(id).then((r) => r.data.data),
    enabled: isEdit,
  });

  useEffect(() => {
    if (person) {
      setForm({
        name: person.name || '',
        email: person.email || '',
        phone: person.phone || '',
        company: person.company || '',
        address: person.address || '',
        notes: person.notes || '',
      });
    }
  }, [person]);

  const mutation = useMutation({
    mutationFn: (data) => (isEdit ? personApi.update(id, data) : personApi.create(data)),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['persons'] });
      navigate('/persons');
    },
    onError: (err) => {
      setError(err.response?.data?.message || 'Failed to save contact');
    },
  });

  const handleChange = (field) => (e) => {
    setForm((prev) => ({ ...prev, [field]: e.target.value }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    setError('');
    mutation.mutate(form);
  };

  return (
    <Box maxWidth={720}>
      <Button startIcon={<ArrowBackIcon />} onClick={() => navigate('/persons')} sx={{ mb: 2 }}>
        Back
      </Button>

      <Typography variant="h4" gutterBottom>
        {isEdit ? 'Edit Contact' : 'New Contact'}
      </Typography>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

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
                <TextField fullWidth label="Email" type="email" value={form.email} onChange={handleChange('email')} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth label="Company" value={form.company} onChange={handleChange('company')} />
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
                {isEdit ? 'Save Changes' : 'Create Contact'}
              </Button>
              <Button onClick={() => navigate('/persons')}>Cancel</Button>
            </Box>
          </Box>
        </CardContent>
      </Card>

      {isEdit && (
        <PortalAccessCard type="person" entityId={id} defaultEmail={form.email} />
      )}
    </Box>
  );
}
