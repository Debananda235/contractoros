import { useQuery } from '@tanstack/react-query';
import {
  Alert, Box, Card, CardContent, Grid, Skeleton, Tab, Tabs,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Typography,
} from '@mui/material';
import { useState } from 'react';
import { useAuth } from '../../contexts/AuthContext';
import { labourPortalApi } from '../../api';
import fmt from '../../utils/currency';

export default function LabourPortalPage() {
  const { user } = useAuth();
  const [tab, setTab] = useState(0);

  const { data: dashboard, isLoading } = useQuery({
    queryKey: ['labour-portal-dashboard', user.id],
    queryFn: () => labourPortalApi.dashboard().then((r) => r.data.data),
  });

  const { data: attendance } = useQuery({
    queryKey: ['labour-portal-attendance', user.id],
    queryFn: () => labourPortalApi.attendance().then((r) => r.data.data),
    enabled: tab === 1,
  });

  const { data: payments } = useQuery({
    queryKey: ['labour-portal-payments', user.id],
    queryFn: () => labourPortalApi.payments().then((r) => r.data.data),
    enabled: tab === 2,
  });

  const { data: advances, isLoading: advancesLoading, isError: advancesError } = useQuery({
    queryKey: ['labour-portal-advances', user.id],
    queryFn: () => labourPortalApi.advances().then((r) => r.data.data),
    enabled: tab === 3,
  });

  const { data: settlement } = useQuery({
    queryKey: ['labour-portal-settlement', user.id],
    queryFn: () => labourPortalApi.settlement().then((r) => r.data.data),
    enabled: tab === 4,
  });

  if (isLoading) return <Skeleton variant="rounded" height={300} />;

  return (
    <Box>
      <Typography variant="h4" fontWeight={700} gutterBottom>
        Hello, {dashboard?.name}
      </Typography>
      <Typography color="text.secondary" mb={4}>
        Your work summary and payment details
      </Typography>

      <Grid container spacing={3} mb={4}>
        <Grid item xs={12} sm={4}>
          <Card><CardContent sx={{ p: 3 }}>
            <Typography variant="body2" color="text.secondary">Daily Wage</Typography>
            <Typography variant="h5" fontWeight={700}>{fmt(dashboard?.wageRate)}</Typography>
          </CardContent></Card>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Card><CardContent sx={{ p: 3 }}>
            <Typography variant="body2" color="text.secondary">Outstanding</Typography>
            <Typography variant="h5" fontWeight={700} color="error.main">
              {fmt(dashboard?.outstandingAmount)}
            </Typography>
          </CardContent></Card>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Card><CardContent sx={{ p: 3 }}>
            <Typography variant="body2" color="text.secondary">Assigned Sites</Typography>
            <Typography variant="h5" fontWeight={700}>{dashboard?.assignedProjectsCount ?? 0}</Typography>
          </CardContent></Card>
        </Grid>
      </Grid>

      <Card>
        <Tabs variant="scrollable" scrollButtons="auto" value={tab} onChange={(_, v) => setTab(v)} sx={{ px: 2, borderBottom: 1, borderColor: 'divider' }}>
          <Tab label="Overview" />
          <Tab label="Attendance" />
          <Tab label="Payments" />
          <Tab label="Advances" />
          <Tab label="Settlement" />
        </Tabs>
        <Box p={2}>
          {tab === 0 && (
            <Typography color="text.secondary">
              Use the tabs above to view your attendance history, payments received, advances, and full settlement breakdown.
            </Typography>
          )}
          {tab === 1 && (
            <TableContainer>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Date</TableCell>
                    <TableCell>Project</TableCell>
                    <TableCell>Type</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {attendance?.length === 0 ? (
                    <TableRow><TableCell colSpan={3} align="center">No attendance records</TableCell></TableRow>
                  ) : attendance?.map((a) => (
                    <TableRow key={a.id}>
                      <TableCell>{a.attendanceDate}</TableCell>
                      <TableCell>{a.projectName || '—'}</TableCell>
                      <TableCell>{a.attendanceType === 'PAID_DAY' ? 'Paid Day Off' : a.attendanceType?.replace('_', ' ')}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
          {tab === 2 && (
            <TableContainer>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Date</TableCell>
                    <TableCell>Amount</TableCell>
                    <TableCell>Method</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {payments?.length === 0 ? (
                    <TableRow><TableCell colSpan={3} align="center">No payments yet</TableCell></TableRow>
                  ) : payments?.map((p) => (
                    <TableRow key={p.id}>
                      <TableCell>{p.paymentDate}</TableCell>
                      <TableCell>{fmt(p.amount)}</TableCell>
                      <TableCell>{p.paymentMethod?.replace('_', ' ')}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
          {tab === 3 && (
            advancesLoading ? <Skeleton height={64} /> : advancesError ? (
              <Alert severity="error">Could not load advances.</Alert>
            ) : (
              <TableContainer>
                <Table size="small">
                  <TableHead>
                    <TableRow>
                      <TableCell>Date</TableCell>
                      <TableCell>Amount</TableCell>
                      <TableCell>Site</TableCell>
                      <TableCell>Notes</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {advances?.length === 0 ? (
                      <TableRow><TableCell colSpan={4} align="center">No advances recorded</TableCell></TableRow>
                    ) : advances?.map((advance) => (
                      <TableRow key={advance.id}>
                        <TableCell>{advance.advanceDate}</TableCell>
                        <TableCell>{fmt(advance.amount)}</TableCell>
                        <TableCell>{advance.projectName || '—'}</TableCell>
                        <TableCell>{advance.notes || '—'}</TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </TableContainer>
            )
          )}
          {tab === 4 && settlement && (
            <Grid container spacing={2}>
              <Grid item xs={6} sm={3}>
                <Typography variant="caption" color="text.secondary">Total Earned</Typography>
                <Typography fontWeight={600}>{fmt(settlement.totalAttendanceEarnings)}</Typography>
              </Grid>
              {settlement.totalCorrections > 0 && (
                <Grid item xs={6} sm={3}>
                  <Typography variant="caption" color="text.secondary">Hisab Corrections</Typography>
                  <Typography fontWeight={600}>{fmt(settlement.totalCorrections)}</Typography>
                </Grid>
              )}
              <Grid item xs={6} sm={3}>
                <Typography variant="caption" color="text.secondary">Advances</Typography>
                <Typography fontWeight={600}>{fmt(settlement.totalAdvances)}</Typography>
              </Grid>
              <Grid item xs={6} sm={3}>
                <Typography variant="caption" color="text.secondary">Paid</Typography>
                <Typography fontWeight={600}>{fmt(settlement.totalPayments)}</Typography>
              </Grid>
              <Grid item xs={6} sm={3}>
                <Typography variant="caption" color="text.secondary">Outstanding</Typography>
                <Typography fontWeight={600} color="error.main">{fmt(settlement.outstandingAmount)}</Typography>
              </Grid>
            </Grid>
          )}
        </Box>
      </Card>
    </Box>
  );
}
