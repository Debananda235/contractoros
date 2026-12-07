import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  Alert, Box, Button, Card, Skeleton, Stack, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, TextField, Typography,
} from '@mui/material';
import { reportApi } from '../../api';
import { useAuth } from '../../contexts/AuthContext';
import fmt from '../../utils/currency';

function currentMonth() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
}

function SiteAttendanceReport() {
  const { user } = useAuth();
  const [month, setMonth] = useState(currentMonth);
  const validMonth = /^\d{4}-(0[1-9]|1[0-2])$/.test(month);
  const { data, isPending, isError, refetch } = useQuery({
    queryKey: ['report-site-attendance', user.id, month],
    queryFn: () => reportApi.siteAttendance(month).then((r) => r.data.data),
    enabled: validMonth,
  });

  return (
    <Box component="section" aria-labelledby="site-attendance-heading" sx={{ mb: 4 }}>
      <Stack direction={{ xs: 'column', sm: 'row' }} alignItems={{ sm: 'center' }}
        justifyContent="space-between" spacing={2} sx={{ mb: 2 }}>
        <Box>
          <Typography id="site-attendance-heading" variant="h6">Site Attendance</Typography>
          <Typography variant="body2" color="text.secondary">
            Each full-day or half-day record counts as one entry.
          </Typography>
        </Box>
        <TextField label="Month" type="month" size="small" value={month}
          onChange={(event) => setMonth(event.target.value)}
          slotProps={{ inputLabel: { shrink: true } }} />
      </Stack>
      {validMonth && isPending && <Skeleton variant="rounded" height={120} />}
      {validMonth && isError && (
        <Alert severity="error" action={<Button color="inherit" onClick={() => refetch()}>Retry</Button>}>
          Could not load site attendance.
        </Alert>
      )}
      {validMonth && data && (
        <TableContainer component={Card}>
          <Table size="small" aria-label="Monthly site attendance">
            <TableHead>
              <TableRow>
                <TableCell>Site</TableCell>
                <TableCell align="right">Attendance Entries</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {data.length === 0 ? (
                <TableRow><TableCell colSpan={2} align="center">No sites yet</TableCell></TableRow>
              ) : data.map((site) => (
                <TableRow key={site.projectId}>
                  <TableCell component="th" scope="row">{site.projectName}</TableCell>
                  <TableCell align="right">{site.attendanceCount}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Box>
  );
}

export default function ReportsPage() {
  const { data: profitability, isLoading: loadingProfit } = useQuery({
    queryKey: ['report-profitability'],
    queryFn: () => reportApi.projectProfitability().then((r) => r.data.data),
  });

  const { data: labourBalances, isLoading: loadingLabour } = useQuery({
    queryKey: ['report-labour-balances'],
    queryFn: () => reportApi.labourBalances().then((r) => r.data.data),
  });

  return (
    <Box>
      <Typography variant="h4" gutterBottom>Reports</Typography>
      <Typography color="text.secondary" mb={4}>
        Site attendance, project profitability and pending labour payments.
      </Typography>

      <SiteAttendanceReport />

      <Typography variant="h6" gutterBottom>Project Profitability</Typography>
      {loadingProfit ? (
        <Skeleton variant="rounded" height={120} sx={{ mb: 4 }} />
      ) : (
        <TableContainer component={Card} sx={{ mb: 4 }}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Project</TableCell>
                <TableCell align="right">Received</TableCell>
                <TableCell align="right">Payable</TableCell>
                <TableCell align="right">Expenses</TableCell>
                <TableCell align="right">Materials</TableCell>
                <TableCell align="right">Labour</TableCell>
                <TableCell align="right">Net Profit</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {profitability?.length === 0 ? (
                <TableRow><TableCell colSpan={7} align="center">No projects yet</TableCell></TableRow>
              ) : profitability?.map((p) => (
                <TableRow key={p.projectId}>
                  <TableCell>{p.projectName}</TableCell>
                  <TableCell align="right">{fmt(p.totalReceived)}</TableCell>
                  <TableCell align="right">{fmt(p.totalPayable)}</TableCell>
                  <TableCell align="right">{fmt(p.totalExpenses)}</TableCell>
                  <TableCell align="right">{fmt(p.totalMaterialCost)}</TableCell>
                  <TableCell align="right">{fmt(p.totalLabourCost)}</TableCell>
                  <TableCell align="right">
                    <Typography color={Number(p.netProfit) >= 0 ? 'success.main' : 'error.main'} fontWeight={600}>
                      {fmt(p.netProfit)}
                    </Typography>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      <Typography variant="h6" gutterBottom>Pending Labour Payments</Typography>
      {loadingLabour ? (
        <Skeleton variant="rounded" height={120} />
      ) : (
        <TableContainer component={Card}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Labourer</TableCell>
                <TableCell align="right">Outstanding</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {labourBalances?.length === 0 ? (
                <TableRow><TableCell colSpan={2} align="center">All labour payments settled</TableCell></TableRow>
              ) : labourBalances?.map((l) => (
                <TableRow key={l.labourerId}>
                  <TableCell>{l.labourerName}</TableCell>
                  <TableCell align="right">
                    <Typography color="warning.main" fontWeight={600}>{fmt(l.outstandingBalance)}</Typography>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Box>
  );
}
