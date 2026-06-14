import { useQuery } from '@tanstack/react-query';
import { Box, Card, CardContent, Grid, Skeleton, Typography } from '@mui/material';
import { financialApi } from '../../api';
import fmt from '../../utils/currency';

export default function ProjectFinancialCard({ projectId }) {
  const { data, isLoading } = useQuery({
    queryKey: ['financial-summary', projectId],
    queryFn: () => financialApi.summary(projectId).then((r) => r.data.data),
  });

  if (isLoading) return <Skeleton variant="rounded" height={100} />;

  const profit = Number(data?.netProfit ?? 0);

  return (
    <Grid container spacing={2} mb={3}>
      <Grid item xs={6} sm={4} md={2}>
        <Card><CardContent>
          <Typography variant="overline" color="text.secondary">Total Billed</Typography>
          <Typography variant="h6">{fmt(data?.totalBilled)}</Typography>
        </CardContent></Card>
      </Grid>
      <Grid item xs={6} sm={4} md={2}>
        <Card><CardContent>
          <Typography variant="overline" color="text.secondary">Received</Typography>
          <Typography variant="h6" color="success.main">{fmt(data?.totalReceived)}</Typography>
        </CardContent></Card>
      </Grid>
      <Grid item xs={6} sm={4} md={2}>
        <Card><CardContent>
          <Typography variant="overline" color="text.secondary">Payable</Typography>
          <Typography variant="h6" color="warning.main">{fmt(data?.totalPayable)}</Typography>
        </CardContent></Card>
      </Grid>
      <Grid item xs={6} sm={4} md={2}>
        <Card><CardContent>
          <Typography variant="overline" color="text.secondary">Outstanding</Typography>
          <Typography variant="h6" color="error.main">{fmt(data?.outstandingReceivable)}</Typography>
        </CardContent></Card>
      </Grid>
      <Grid item xs={6} sm={4} md={2}>
        <Card><CardContent>
          <Typography variant="overline" color="text.secondary">Expenses + Materials</Typography>
          <Typography variant="h6">{fmt((data?.totalExpenses ?? 0) + (data?.totalMaterialCost ?? 0))}</Typography>
        </CardContent></Card>
      </Grid>
      <Grid item xs={6} sm={4} md={2}>
        <Card><CardContent>
          <Typography variant="overline" color="text.secondary">Net Profit</Typography>
          <Typography variant="h6" color={profit >= 0 ? 'success.main' : 'error.main'}>{fmt(profit)}</Typography>
        </CardContent></Card>
      </Grid>
    </Grid>
  );
}
