import { useQuery } from '@tanstack/react-query';
import {
  Box, Card, CardContent, Grid, Skeleton, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, Typography,
} from '@mui/material';
import { reportApi } from '../../api';
import fmt from '../../utils/currency';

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
        Project profitability and pending labour payments across all sites.
      </Typography>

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
