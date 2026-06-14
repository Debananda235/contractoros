import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Box, Card, CardContent, Chip, Grid, LinearProgress, Skeleton, Stack, Typography,
} from '@mui/material';
import { clientPortalApi } from '../../api';

export default function ClientPortalPage() {
  const navigate = useNavigate();

  const { data: projects, isLoading } = useQuery({
    queryKey: ['client-portal-projects'],
    queryFn: () => clientPortalApi.projects().then((r) => r.data.data),
  });

  return (
    <Box>
      <Typography variant="h4" fontWeight={700} gutterBottom>My Projects</Typography>
      <Typography color="text.secondary" mb={4}>
        View progress, bills, payments, and shared documents for your sites
      </Typography>

      {isLoading ? (
        <Stack spacing={2}>{[1, 2].map((i) => <Skeleton key={i} variant="rounded" height={100} />)}</Stack>
      ) : projects?.length === 0 ? (
        <Typography color="text.secondary">No projects assigned yet.</Typography>
      ) : (
        <Grid container spacing={3}>
          {projects.map((p) => (
            <Grid item xs={12} md={6} key={p.id}>
              <Card
                variant="outlined"
                sx={{ cursor: 'pointer', '&:hover': { boxShadow: 3 } }}
                onClick={() => navigate(`/portal/client/projects/${p.id}`)}
              >
                <CardContent sx={{ p: 3 }}>
                  <Stack direction="row" justifyContent="space-between" mb={2}>
                    <Typography variant="h6" fontWeight={600}>{p.name}</Typography>
                    <Chip label={p.status?.name} size="small"
                      sx={{ bgcolor: p.status?.color || '#6366f1', color: '#fff' }} />
                  </Stack>
                  <Typography variant="body2" color="text.secondary" mb={2}>
                    {p.siteAddress || 'No address'}
                  </Typography>
                  <Box display="flex" alignItems="center" gap={2}>
                    <LinearProgress variant="determinate" value={p.latestProgressPercent ?? 0}
                      sx={{ flex: 1, height: 8, borderRadius: 4 }} />
                    <Typography variant="body2" fontWeight={600}>{p.latestProgressPercent ?? 0}%</Typography>
                  </Box>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  );
}
