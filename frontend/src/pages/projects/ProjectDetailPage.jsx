import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  FormControl,
  Grid,
  IconButton,
  InputLabel,
  MenuItem,
  Select,
  Skeleton,
  Tab,
  Tabs,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import { participantApi, personApi, projectApi } from '../../api';
import ProjectFinancialCard from '../../components/project/ProjectFinancialCard';
import ProjectQuotationsTab from '../../components/project/ProjectQuotationsTab';
import ProjectVariationsTab from '../../components/project/ProjectVariationsTab';
import ProjectBillsTab from '../../components/project/ProjectBillsTab';
import ProjectPaymentsTab from '../../components/project/ProjectPaymentsTab';
import ProjectExpensesTab from '../../components/project/ProjectExpensesTab';
import ProjectMaterialsTab from '../../components/project/ProjectMaterialsTab';
import ProjectProgressTab from '../../components/project/ProjectProgressTab';
import ProjectDocumentsTab from '../../components/project/ProjectDocumentsTab';
import ProjectTimelineTab from '../../components/project/ProjectTimelineTab';

const TYPE_COLORS = {
  CLIENT: '#3b82f6',
  ENGINEER: '#8b5cf6',
  SUPERVISOR: '#f59e0b',
  SUPPLIER: '#10b981',
  ARCHITECT: '#ec4899',
  CONSULTANT: '#6366f1',
  OTHER: '#6b7280',
};

export default function ProjectDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [assignOpen, setAssignOpen] = useState(false);
  const [tab, setTab] = useState(0);
  const [assignForm, setAssignForm] = useState({ personId: '', participantType: '', notes: '' });
  const [error, setError] = useState('');

  const { data: project, isLoading } = useQuery({
    queryKey: ['project', id],
    queryFn: () => projectApi.get(id).then((r) => r.data.data),
  });

  const { data: participants } = useQuery({
    queryKey: ['participants', id],
    queryFn: () => participantApi.list(id).then((r) => r.data.data),
  });

  const { data: persons } = useQuery({
    queryKey: ['persons'],
    queryFn: () => personApi.list().then((r) => r.data.data),
  });

  const { data: participantTypes } = useQuery({
    queryKey: ['participant-types'],
    queryFn: () => participantApi.types().then((r) => r.data),
  });

  const deleteMutation = useMutation({
    mutationFn: () => projectApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['projects'] });
      navigate('/projects');
    },
  });

  const assignMutation = useMutation({
    mutationFn: (data) => participantApi.assign(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['participants', id] });
      setAssignOpen(false);
      setAssignForm({ personId: '', participantType: '', notes: '' });
      setError('');
    },
    onError: (err) => {
      setError(err.response?.data?.message || 'Failed to assign participant');
    },
  });

  const removeMutation = useMutation({
    mutationFn: (participantId) => participantApi.remove(id, participantId),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['participants', id] }),
  });

  const handleAssign = () => {
    if (!assignForm.personId || !assignForm.participantType) return;
    assignMutation.mutate({
      personId: Number(assignForm.personId),
      participantType: assignForm.participantType,
      notes: assignForm.notes || undefined,
    });
  };

  if (isLoading) {
    return <Skeleton variant="rounded" height={400} />;
  }

  if (!project) {
    return <Typography>Project not found</Typography>;
  }

  const groupedByPerson = {};
  participants?.forEach((p) => {
    const key = p.person.id;
    if (!groupedByPerson[key]) {
      groupedByPerson[key] = { person: p.person, roles: [] };
    }
    groupedByPerson[key].roles.push(p);
  });

  return (
    <Box>
      <Button startIcon={<ArrowBackIcon />} onClick={() => navigate('/projects')} sx={{ mb: 2 }}>
        Back to Projects
      </Button>

      <Box display="flex" justifyContent="space-between" alignItems="start" mb={3}>
        <Box>
          <Box display="flex" alignItems="center" gap={2} mb={1}>
            <Typography variant="h4">{project.name}</Typography>
            <Chip
              label={project.status?.name}
              sx={{ bgcolor: project.status?.color || '#6366f1', color: '#fff' }}
            />
          </Box>
          <Typography color="text.secondary">{project.siteAddress || 'No address specified'}</Typography>
        </Box>
        <Box display="flex" gap={1}>
          <Button startIcon={<EditIcon />} variant="outlined" onClick={() => navigate(`/projects/${id}/edit`)}>
            Edit
          </Button>
          <Button
            color="error"
            variant="outlined"
            startIcon={<DeleteIcon />}
            onClick={() => {
              if (window.confirm('Delete this project?')) deleteMutation.mutate();
            }}
          >
            Delete
          </Button>
        </Box>
      </Box>

      <Grid container spacing={3} mb={4}>
        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Project Details
              </Typography>
              <Grid container spacing={2}>
                <Grid item xs={6}>
                  <Typography variant="caption" color="text.secondary">
                    Start Date
                  </Typography>
                  <Typography>{project.startDate || '—'}</Typography>
                </Grid>
                <Grid item xs={6}>
                  <Typography variant="caption" color="text.secondary">
                    End Date
                  </Typography>
                  <Typography>{project.endDate || '—'}</Typography>
                </Grid>
                <Grid item xs={12}>
                  <Typography variant="caption" color="text.secondary">
                    Notes
                  </Typography>
                  <Typography>{project.notes || '—'}</Typography>
                </Grid>
              </Grid>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      <ProjectFinancialCard projectId={id} />

      <Card>
        <Tabs value={tab} onChange={(_, v) => setTab(v)} sx={{ px: 2, borderBottom: 1, borderColor: 'divider' }} variant="scrollable" scrollButtons="auto">
          <Tab label="Participants" />
          <Tab label="Quotations" />
          <Tab label="Variations" />
          <Tab label="Bills" />
          <Tab label="Payments" />
          <Tab label="Expenses" />
          <Tab label="Materials" />
          <Tab label="Progress" />
          <Tab label="Documents" />
          <Tab label="Timeline" />
        </Tabs>

        <Box p={2}>
          {tab === 0 && (
            <>
              <Box display="flex" justifyContent="flex-end" mb={2}>
                <Button startIcon={<PersonAddIcon />} variant="contained" size="small" onClick={() => setAssignOpen(true)}>
                  Assign Participant
                </Button>
              </Box>
              <TableContainer>
                <Table size="small">
                  <TableHead>
                    <TableRow>
                      <TableCell>Name</TableCell>
                      <TableCell>Contact</TableCell>
                      <TableCell>Roles</TableCell>
                      <TableCell align="right">Actions</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {Object.keys(groupedByPerson).length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={4} align="center" sx={{ py: 4 }}>
                          <Typography color="text.secondary">No participants assigned yet.</Typography>
                        </TableCell>
                      </TableRow>
                    ) : (
                      Object.values(groupedByPerson).map(({ person, roles }) => (
                        <TableRow key={person.id}>
                          <TableCell>
                            <Typography fontWeight={600}>{person.name}</Typography>
                            {person.company && (
                              <Typography variant="caption" color="text.secondary">{person.company}</Typography>
                            )}
                          </TableCell>
                          <TableCell>
                            <Typography variant="body2">{person.phone || '—'}</Typography>
                            <Typography variant="caption" color="text.secondary">{person.email || ''}</Typography>
                          </TableCell>
                          <TableCell>
                            <Box display="flex" gap={0.5} flexWrap="wrap">
                              {roles.map((r) => (
                                <Chip key={r.id} label={r.participantType} size="small"
                                  sx={{ bgcolor: TYPE_COLORS[r.participantType] || '#6b7280', color: '#fff' }} />
                              ))}
                            </Box>
                          </TableCell>
                          <TableCell align="right">
                            {roles.map((r) => (
                              <IconButton key={r.id} size="small" color="error"
                                onClick={() => {
                                  if (window.confirm(`Remove ${r.participantType} for ${person.name}?`)) {
                                    removeMutation.mutate(r.id);
                                  }
                                }}>
                                <DeleteIcon fontSize="small" />
                              </IconButton>
                            ))}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </TableContainer>
            </>
          )}
          {tab === 1 && <ProjectQuotationsTab projectId={id} />}
          {tab === 2 && <ProjectVariationsTab projectId={id} />}
          {tab === 3 && <ProjectBillsTab projectId={id} />}
          {tab === 4 && <ProjectPaymentsTab projectId={id} />}
          {tab === 5 && <ProjectExpensesTab projectId={id} />}
          {tab === 6 && <ProjectMaterialsTab projectId={id} />}
          {tab === 7 && <ProjectProgressTab projectId={id} />}
          {tab === 8 && <ProjectDocumentsTab projectId={id} />}
          {tab === 9 && <ProjectTimelineTab projectId={id} />}
        </Box>
      </Card>

      <Dialog open={assignOpen} onClose={() => setAssignOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Assign Participant</DialogTitle>
        <DialogContent>
          {error && (
            <Alert severity="error" sx={{ mb: 2, mt: 1 }}>
              {error}
            </Alert>
          )}
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            The same person can hold multiple roles (e.g. Client and Engineer).
          </Typography>
          <FormControl fullWidth margin="normal" required>
            <InputLabel>Contact</InputLabel>
            <Select
              value={assignForm.personId}
              label="Contact"
              onChange={(e) => setAssignForm((p) => ({ ...p, personId: e.target.value }))}
            >
              {persons?.map((p) => (
                <MenuItem key={p.id} value={p.id}>
                  {p.name} {p.company ? `(${p.company})` : ''}
                </MenuItem>
              ))}
            </Select>
          </FormControl>
          <FormControl fullWidth margin="normal" required>
            <InputLabel>Role Type</InputLabel>
            <Select
              value={assignForm.participantType}
              label="Role Type"
              onChange={(e) => setAssignForm((p) => ({ ...p, participantType: e.target.value }))}
            >
              {participantTypes?.map((t) => (
                <MenuItem key={t.value} value={t.value}>
                  {t.label}
                </MenuItem>
              ))}
            </Select>
          </FormControl>
          <TextField
            fullWidth
            label="Notes"
            margin="normal"
            value={assignForm.notes}
            onChange={(e) => setAssignForm((p) => ({ ...p, notes: e.target.value }))}
          />
          {persons?.length === 0 && (
            <Alert severity="info" sx={{ mt: 2 }}>
              No contacts yet.{' '}
              <Button size="small" onClick={() => navigate('/persons/new')}>
                Create Contact
              </Button>
            </Alert>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setAssignOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleAssign} disabled={assignMutation.isPending}>
            Assign
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
