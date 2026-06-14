import { useQuery } from '@tanstack/react-query';
import {
  Box, Card, CardContent, Grid, Skeleton, Tab, Tabs,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Typography,
} from '@mui/material';
import { useState } from 'react';
import { labourPortalApi } from '../../api';
import fmt from '../../utils/currency';

export default function LabourPortalPage() {
  const [tab, setTab] = useState(0);

  const { data: dashboard, isLoading } = useQuery({
    queryKey: ['labour-portal-dashboard'],
    queryFn: () => labourPortalApi.dashboard().then((r) => r.data.data),
  });

  const { data: attendance } = useQuery({
    queryKey: ['labour-portal-attendance'],
    queryFn: () => labourPortalApi.attendance().then((r) => r.data.data),
    enabled: tab === 1,
  });

  const { data: payments } = useQuery({
    queryKey: ['labour-portal-payments'],
    queryFn: () => labourPortalApi.payments().then((r) => r.data.data),
    enabled: tab === 2,
  });

  const { data: settlement } = useQuery({
    queryKey: ['labour-portal-settlement'],
    queryFn: () => labourPortalApi.settlement().then((r) => r.data.data),
    enabled: tab === 3,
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
        <Tabs value={tab} onChange={(_, v) => setTab(v)} sx={{ px: 2, borderBottom: 1, borderColor: 'divider' }}>
          <Tab label="Overview" />
          <Tab label="Attendance" />
          <Tab label="Payments" />
          <Tab label="Settlement" />
        </Tabs>
        <Box p={2}>
          {tab === 0 && (
            <Typography color="text.secondary">
              Use the tabs above to view your attendance history, payments received, and full settlement breakdown.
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
                      <TableCell>{a.projectName}</TableCell>
                      <TableCell>{a.attendanceType?.replace('_', ' ')}</TableCell>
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
          {tab === 3 && settlement && (
            <Grid container spacing={2}>
              <Grid item xs={6} sm={3}>
                <Typography variant="caption" color="text.secondary">Total Earned</Typography>
                <Typography fontWeight={600}>{fmt(settlement.totalEarned)}</Typography>
              </Grid>
              <Grid item xs={6} sm={3}>
                <Typography variant="caption" color="text.secondary">Advances</Typography>
                <Typography fontWeight={600}>{fmt(settlement.totalAdvances)}</Typography>
              </Grid>
              <Grid item xs={6} sm={3}>
                <Typography variant="caption" color="text.secondary">Paid</Typography>
                <Typography fontWeight={600}>{fmt(settlement.totalPaid)}</Typography>
              </Grid>
              <Grid item xs={6} sm={3}>
                <Typography variant="caption" color="text.secondary">Outstanding</Typography>
                <Typography fontWeight={600} color="error.main">{fmt(settlement.outstandingBalance)}</Typography>
              </Grid>
            </Grid>
          )}
        </Box>
      </Card>
    </Box>
  );
}
