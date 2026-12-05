import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Grid,
  List,
  ListItem,
  ListItemText,
  Paper,
  Skeleton,
  Stack,
  Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import FolderIcon from '@mui/icons-material/Folder';
import PeopleIcon from '@mui/icons-material/People';
import AssessmentIcon from '@mui/icons-material/Assessment';
import TrendingUpIcon from '@mui/icons-material/TrendingUp';
import AccountBalanceWalletIcon from '@mui/icons-material/AccountBalanceWallet';
import EngineeringIcon from '@mui/icons-material/Engineering';
import FactCheckOutlined from '@mui/icons-material/FactCheckOutlined';
import { dashboardApi, projectApi } from '../../api';
import { useAuth } from '../../contexts/AuthContext';
import fmt from '../../utils/currency';

function StatCard({ icon, label, value, color = 'text.primary', loading }) {
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent sx={{ p: 3 }}>
        <Stack direction="row" spacing={2} alignItems="flex-start">
          <Box
            sx={{
              width: 48,
              height: 48,
              borderRadius: 2,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              bgcolor: 'action.hover',
              flexShrink: 0,
            }}
          >
            {icon}
          </Box>
          <Box flex={1} minWidth={0}>
            <Typography variant="body2" color="text.secondary" gutterBottom>
              {label}
            </Typography>
            {loading ? (
              <Skeleton width={80} height={36} />
            ) : (
              <Typography variant="h4" fontWeight={700} color={color} sx={{ lineHeight: 1.2 }}>
                {value}
              </Typography>
            )}
          </Box>
        </Stack>
      </CardContent>
    </Card>
  );
}

export default function DashboardPage() {
  const navigate = useNavigate();
  const { user } = useAuth();

  const { data: projects, isLoading } = useQuery({
    queryKey: ['projects'],
    queryFn: () => projectApi.list().then((r) => r.data.data),
  });

  const { data: summary, isLoading: summaryLoading } = useQuery({
    queryKey: ['dashboard-summary'],
    queryFn: () => dashboardApi.summary().then((r) => r.data.data),
  });

  return (
    <Box maxWidth={1400} mx="auto">
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between"
        alignItems={{ xs: 'flex-start', sm: 'center' }} spacing={2} mb={4}>
        <Box>
          <Typography variant="h4" fontWeight={700} gutterBottom>Welcome back, {user?.firstName}</Typography>
          <Typography color="text.secondary">Overview of your sites, finances, and recent activity</Typography>
        </Box>
        <Button variant="contained" startIcon={<FactCheckOutlined />} onClick={() => navigate('/daily-register')}>
          Open daily register
        </Button>
      </Stack>

      <Grid container spacing={3} mb={5}>
        <Grid item xs={12} sm={6} lg={3}>
          <StatCard
            icon={<FolderIcon color="primary" />}
            label="Total Projects"
            value={projects?.length ?? 0}
            loading={isLoading}
          />
        </Grid>
        <Grid item xs={12} sm={6} lg={3}>
          <StatCard
            icon={<TrendingUpIcon color="success" />}
            label="Active Sites"
            value={summary?.activeProjects ?? 0}
            color="success.main"
            loading={summaryLoading}
          />
        </Grid>
        <Grid item xs={12} sm={6} lg={3}>
          <StatCard
            icon={<AccountBalanceWalletIcon color="error" />}
            label="Outstanding Receivable"
            value={fmt(summary?.totalOutstandingReceivable)}
            color="error.main"
            loading={summaryLoading}
          />
        </Grid>
        <Grid item xs={12} sm={6} lg={3}>
          <StatCard
            icon={<EngineeringIcon color="warning" />}
            label="Pending Labour Pay"
            value={fmt(summary?.totalPendingLabourPayments)}
            color="warning.main"
            loading={summaryLoading}
          />
        </Grid>
      </Grid>

      <Grid container spacing={4}>
        <Grid item xs={12} lg={8}>
          <Paper variant="outlined" sx={{ p: 3, borderRadius: 2 }}>
            <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
              <Typography variant="h6" fontWeight={600}>Recent Projects</Typography>
              <Button startIcon={<AddIcon />} variant="contained" onClick={() => navigate('/projects/new')}>
                New Project
              </Button>
            </Stack>

            {isLoading ? (
              <Stack spacing={2}>
                {[1, 2, 3].map((i) => (
                  <Skeleton key={i} variant="rounded" height={88} />
                ))}
              </Stack>
            ) : projects?.length === 0 ? (
              <Box textAlign="center" py={6}>
                <FolderIcon sx={{ fontSize: 56, color: 'text.disabled', mb: 2 }} />
                <Typography variant="h6" gutterBottom>No projects yet</Typography>
                <Typography color="text.secondary" mb={3}>
                  Create your first project to start managing sites and participants.
                </Typography>
                <Button variant="contained" startIcon={<AddIcon />} onClick={() => navigate('/projects/new')}>
                  Create Project
                </Button>
              </Box>
            ) : (
              <Stack spacing={2}>
                {projects.slice(0, 5).map((project) => (
                  <Card
                    key={project.id}
                    variant="outlined"
                    sx={{
                      cursor: 'pointer',
                      transition: 'box-shadow 0.2s, border-color 0.2s',
                      '&:hover': { boxShadow: 2, borderColor: 'primary.light' },
                    }}
                    onClick={() => navigate(`/projects/${project.id}`)}
                  >
                    <CardContent sx={{ py: 2.5, '&:last-child': { pb: 2.5 } }}>
                      <Stack direction="row" justifyContent="space-between" alignItems="center" spacing={2}>
                        <Box minWidth={0}>
                          <Typography variant="subtitle1" fontWeight={600} noWrap>
                            {project.name}
                          </Typography>
                          <Typography variant="body2" color="text.secondary" noWrap mt={0.5}>
                            {project.siteAddress || 'No address specified'}
                          </Typography>
                        </Box>
                        <Chip
                          label={project.status?.name}
                          size="small"
                          sx={{ bgcolor: project.status?.color || '#6366f1', color: '#fff', flexShrink: 0 }}
                        />
                      </Stack>
                    </CardContent>
                  </Card>
                ))}
              </Stack>
            )}
          </Paper>
        </Grid>

        <Grid item xs={12} lg={4}>
          <Paper variant="outlined" sx={{ p: 3, borderRadius: 2, mb: 3 }}>
            <Typography variant="h6" fontWeight={600} gutterBottom>
              Recent Activity
            </Typography>
            {summaryLoading ? (
              <Skeleton variant="rounded" height={240} />
            ) : summary?.recentTimelineEvents?.length === 0 ? (
              <Typography color="text.secondary" py={2}>
                No recent activity yet
              </Typography>
            ) : (
              <List disablePadding>
                {summary?.recentTimelineEvents?.map((e) => (
                  <ListItem key={e.id} disableGutters sx={{ py: 1.5, alignItems: 'flex-start' }}>
                    <ListItemText
                      primaryTypographyProps={{ fontWeight: 500, variant: 'body2' }}
                      secondaryTypographyProps={{ variant: 'caption' }}
                      primary={e.title}
                      secondary={
                        <>
                          {e.projectName && `${e.projectName} · `}
                          {e.createdAt ? new Date(e.createdAt).toLocaleString() : ''}
                        </>
                      }
                    />
                  </ListItem>
                ))}
              </List>
            )}
          </Paper>

          <Paper variant="outlined" sx={{ p: 3, borderRadius: 2 }}>
            <Typography variant="h6" fontWeight={600} gutterBottom>
              Quick Actions
            </Typography>
            <Stack spacing={1.5} mt={2}>
              <Button fullWidth variant="outlined" startIcon={<PeopleIcon />} onClick={() => navigate('/persons')}>
                Manage Contacts
              </Button>
              <Button fullWidth variant="outlined" startIcon={<EngineeringIcon />} onClick={() => navigate('/labourers')}>
                Manage Labour
              </Button>
              <Button fullWidth variant="outlined" startIcon={<AssessmentIcon />} onClick={() => navigate('/reports')}>
                View Reports
              </Button>
            </Stack>
          </Paper>
        </Grid>
      </Grid>
    </Box>
  );
}
