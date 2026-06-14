import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  FormControl,
  Grid,
  InputLabel,
  MenuItem,
  Select,
  TextField,
  Typography,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { projectApi, projectStatusApi } from '../../api';

export default function ProjectFormPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [form, setForm] = useState({
    name: '',
    siteAddress: '',
    startDate: '',
    endDate: '',
    statusId: '',
    notes: '',
  });
  const [error, setError] = useState('');

  const { data: statuses } = useQuery({
    queryKey: ['project-statuses'],
    queryFn: () => projectStatusApi.list().then((r) => r.data.data),
  });

  const { data: project } = useQuery({
    queryKey: ['project', id],
    queryFn: () => projectApi.get(id).then((r) => r.data.data),
    enabled: isEdit,
  });

  useEffect(() => {
    if (project) {
      setForm({
        name: project.name || '',
        siteAddress: project.siteAddress || '',
        startDate: project.startDate || '',
        endDate: project.endDate || '',
        statusId: project.status?.id || '',
        notes: project.notes || '',
      });
    }
  }, [project]);

  useEffect(() => {
    if (!isEdit && statuses?.length && !form.statusId) {
      const planning = statuses.find((s) => s.name === 'Planning') || statuses[0];
      setForm((prev) => ({ ...prev, statusId: planning.id }));
    }
  }, [statuses, isEdit, form.statusId]);

  const mutation = useMutation({
    mutationFn: (data) =>
      isEdit ? projectApi.update(id, data) : projectApi.create(data),
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['projects'] });
      if (isEdit) {
        queryClient.invalidateQueries({ queryKey: ['project', id] });
        navigate(`/projects/${id}`);
      } else {
        navigate(`/projects/${res.data.data.id}`);
      }
    },
    onError: (err) => {
      setError(err.response?.data?.message || 'Failed to save project');
    },
  });

  const handleChange = (field) => (e) => {
    setForm((prev) => ({ ...prev, [field]: e.target.value }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    setError('');
    const payload = {
      ...form,
      statusId: Number(form.statusId),
      startDate: form.startDate || null,
      endDate: form.endDate || null,
    };
    mutation.mutate(payload);
  };

  return (
    <Box maxWidth={720}>
      <Button startIcon={<ArrowBackIcon />} onClick={() => navigate(-1)} sx={{ mb: 2 }}>
        Back
      </Button>

      <Typography variant="h4" gutterBottom>
        {isEdit ? 'Edit Project' : 'New Project'}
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
                <TextField fullWidth label="Project Name" value={form.name} onChange={handleChange('name')} required />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth label="Site Address" value={form.siteAddress} onChange={handleChange('siteAddress')} multiline rows={2} />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField fullWidth label="Start Date" type="date" value={form.startDate} onChange={handleChange('startDate')} InputLabelProps={{ shrink: true }} />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField fullWidth label="End Date" type="date" value={form.endDate} onChange={handleChange('endDate')} InputLabelProps={{ shrink: true }} />
              </Grid>
              <Grid item xs={12} sm={6}>
                <FormControl fullWidth required>
                  <InputLabel>Status</InputLabel>
                  <Select value={form.statusId} label="Status" onChange={handleChange('statusId')}>
                    {statuses?.map((s) => (
                      <MenuItem key={s.id} value={s.id}>
                        {s.name}
                      </MenuItem>
                    ))}
                  </Select>
                </FormControl>
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth label="Notes" value={form.notes} onChange={handleChange('notes')} multiline rows={3} />
              </Grid>
            </Grid>

            <Box mt={3} display="flex" gap={2}>
              <Button type="submit" variant="contained" disabled={mutation.isPending}>
                {isEdit ? 'Save Changes' : 'Create Project'}
              </Button>
              <Button onClick={() => navigate(-1)}>Cancel</Button>
            </Box>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
}
