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
  Divider,
  FormControl,
  Grid,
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
import CalculateIcon from '@mui/icons-material/Calculate';
import { labourApi, projectApi } from '../../api';
import PortalAccessCard from '../../components/portal/PortalAccessCard';
import HisabDialog from './HisabDialog';

const formatCurrency = (amount) =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', minimumFractionDigits: 0, maximumFractionDigits: 2 }).format(amount ?? 0);

const ATTENDANCE_TYPES = [
  { value: 'FULL_DAY', label: 'Full Day' },
  { value: 'HALF_DAY', label: 'Half Day' },
  { value: 'PAID_DAY', label: 'Paid Day Off' },
  { value: 'ABSENT', label: 'Absent' },
];

const PAYMENT_METHODS = [
  { value: 'CASH', label: 'Cash' },
  { value: 'UPI', label: 'UPI' },
  { value: 'BANK_TRANSFER', label: 'Bank Transfer' },
  { value: 'CHEQUE', label: 'Cheque' },
];

function TabPanel({ children, value, index }) {
  return value === index ? <Box pt={3}>{children}</Box> : null;
}

export default function LabourerDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [tab, setTab] = useState(0);
  const [settlementDate, setSettlementDate] = useState('');
  const [settlementOpen, setSettlementOpen] = useState(false);
  const [hisabOpen, setHisabOpen] = useState(false);
  const [attendanceId, setAttendanceId] = useState(null);
  const [attendanceDeleteError, setAttendanceDeleteError] = useState('');
  const [attendanceOpen, setAttendanceOpen] = useState(false);
  const [advanceId, setAdvanceId] = useState(null);
  const [advanceDeleteError, setAdvanceDeleteError] = useState('');
  const [advanceOpen, setAdvanceOpen] = useState(false);
  const [paymentOpen, setPaymentOpen] = useState(false);
  const [assignOpen, setAssignOpen] = useState(false);
  const [error, setError] = useState('');

  const today = new Date().toISOString().split('T')[0];
  const [attendanceForm, setAttendanceForm] = useState({ projectId: '', attendanceDate: today, attendanceType: 'FULL_DAY', notes: '' });
  const [advanceForm, setAdvanceForm] = useState({ amount: '', advanceDate: today, projectId: '', notes: '' });
  const [paymentForm, setPaymentForm] = useState({ amount: '', paymentDate: today, paymentMethod: 'CASH', projectId: '', notes: '' });
  const [assignForm, setAssignForm] = useState({ projectId: '', notes: '' });

  const { data: labourer, isLoading } = useQuery({
    queryKey: ['labourer', id],
    queryFn: () => labourApi.get(id).then((r) => r.data.data),
  });

  const requiresSite = attendanceForm.attendanceType === 'FULL_DAY' || attendanceForm.attendanceType === 'HALF_DAY';

  const { data: attendance } = useQuery({
    queryKey: ['labourer-attendance', id],
    queryFn: () => labourApi.attendance(id).then((r) => r.data.data),
  });

  const { data: advances } = useQuery({
    queryKey: ['labourer-advances', id],
    queryFn: () => labourApi.advances(id).then((r) => r.data.data),
  });

  const { data: payments } = useQuery({
    queryKey: ['labourer-payments', id],
    queryFn: () => labourApi.payments(id).then((r) => r.data.data),
  });

  const { data: projects } = useQuery({
    queryKey: ['projects'],
    queryFn: () => projectApi.list().then((r) => r.data.data),
  });

  const invalidateAll = () => {
    queryClient.invalidateQueries({ queryKey: ['labourer', id] });
    queryClient.invalidateQueries({ queryKey: ['labourers'] });
    queryClient.invalidateQueries({ queryKey: ['labourer-attendance', id] });
    queryClient.invalidateQueries({ queryKey: ['labourer-advances', id] });
    queryClient.invalidateQueries({ queryKey: ['labourer-payments', id] });
  };

  const openAttendance = (record) => {
    setAttendanceId(record?.id ?? null);
    setAttendanceForm({
      projectId: record?.projectId ?? '',
      attendanceDate: record?.attendanceDate ?? today,
      attendanceType: record?.attendanceType ?? 'FULL_DAY',
      notes: record?.notes ?? '',
    });
    setError('');
    setAttendanceOpen(true);
  };

  const refreshAttendanceBalances = () => {
    invalidateAll();
    for (const key of ['financial-summary', 'report-profitability', 'report-labour-balances', 'dashboard-summary',
      'labour-portal-attendance', 'labour-portal-settlement', 'labour-portal-dashboard']) {
      queryClient.invalidateQueries({ queryKey: [key] });
    }
  };

  const deleteAttendanceMutation = useMutation({
    mutationFn: (recordId) => labourApi.deleteAttendance(id, recordId),
    onMutate: () => setAttendanceDeleteError(''),
    onSuccess: refreshAttendanceBalances,
    onError: (err) => setAttendanceDeleteError(err.response?.data?.message || 'Failed to delete attendance'),
  });

  const attendanceMutation = useMutation({
    mutationFn: (data) => attendanceId === null
      ? labourApi.recordAttendance(id, data)
      : labourApi.updateAttendance(id, attendanceId, data),
    onSuccess: () => {
      refreshAttendanceBalances();
      setAttendanceOpen(false);
      setError('');
    },
    onError: (err) => setError(err.response?.data?.message || 'Failed to save attendance'),
  });

  const openAdvance = (advance) => {
    setAdvanceId(advance?.id ?? null);
    setAdvanceForm({
      amount: advance?.amount ?? '',
      advanceDate: advance?.advanceDate ?? today,
      projectId: advance?.projectId ?? '',
      notes: advance?.notes ?? '',
    });
    setError('');
    setAdvanceOpen(true);
  };

  const refreshAdvanceBalances = () => {
    invalidateAll();
    queryClient.invalidateQueries({ queryKey: ['report-labour-balances'] });
    queryClient.invalidateQueries({ queryKey: ['dashboard-summary'] });
    queryClient.invalidateQueries({ queryKey: ['labour-portal-advances'] });
    queryClient.invalidateQueries({ queryKey: ['labour-portal-settlement'] });
    queryClient.invalidateQueries({ queryKey: ['labour-portal-dashboard'] });
  };

  const deleteAdvanceMutation = useMutation({
    mutationFn: (idToDelete) => labourApi.deleteAdvance(id, idToDelete),
    onMutate: () => setAdvanceDeleteError(''),
    onSuccess: refreshAdvanceBalances,
    onError: (err) => setAdvanceDeleteError(err.response?.data?.message || 'Failed to delete advance'),
  });

  const advanceMutation = useMutation({
    mutationFn: (data) => advanceId === null
      ? labourApi.recordAdvance(id, data)
      : labourApi.updateAdvance(id, advanceId, data),
    onSuccess: () => {
      refreshAdvanceBalances();
      setAdvanceOpen(false);
      setError('');
    },
    onError: (err) => setError(err.response?.data?.message || 'Failed to save advance'),
  });

  const paymentMutation = useMutation({
    mutationFn: (data) => labourApi.recordPayment(id, data),
    onSuccess: () => { invalidateAll(); setPaymentOpen(false); setError(''); },
    onError: (err) => setError(err.response?.data?.message || 'Failed to record payment'),
  });

  const assignMutation = useMutation({
    mutationFn: (data) => labourApi.assign(id, data),
    onSuccess: () => { invalidateAll(); setAssignOpen(false); setError(''); },
    onError: (err) => setError(err.response?.data?.message || 'Failed to assign'),
  });

  const settlementMutation = useMutation({
    mutationFn: async (asOf) => {
      const { data } = await labourApi.settlement(id, asOf || undefined);
      if (asOf && data.data.asOf !== asOf) {
        throw new Error('The backend did not apply the settlement date. Restart the updated backend and try again.');
      }
      return data.data;
    },
  });
  const settlement = settlementMutation.data;

  const handleSettlement = () => {
    setSettlementDate('');
    setSettlementOpen(true);
    settlementMutation.mutate('');
  };

  if (isLoading) return <Skeleton variant="rounded" height={400} />;
  if (!labourer) return <Typography>Labourer not found</Typography>;

  return (
    <Box>
      <Button startIcon={<ArrowBackIcon />} onClick={() => navigate('/labourers')} sx={{ mb: 2 }}>Back</Button>

      <Box display="flex" justifyContent="space-between" alignItems="start" mb={3}>
        <Box>
          <Typography variant="h4">{labourer.name}</Typography>
          <Typography color="text.secondary">{labourer.phone || 'No phone'} · Daily wage: {formatCurrency(labourer.wageRate)}</Typography>
        </Box>
        <Box display="flex" gap={1} flexWrap="wrap">
          <Button startIcon={<CalculateIcon />} variant="contained" color="secondary" onClick={() => setHisabOpen(true)}>
            Hisab
          </Button>
          <Button variant="outlined" color="secondary" onClick={handleSettlement}>
            Calculate Final Settlement
          </Button>
          <Button startIcon={<EditIcon />} variant="outlined" onClick={() => navigate(`/labourers/${id}/edit`)}>Edit</Button>
        </Box>
      </Box>

      <Grid container spacing={3} mb={3}>
        <Grid item xs={12} sm={4}>
          <Card><CardContent>
            <Typography variant="overline" color="text.secondary">Outstanding Balance</Typography>
            <Typography variant="h4" color={labourer.outstandingBalance > 0 ? 'error.main' : 'success.main'}>
              {formatCurrency(labourer.outstandingBalance)}
            </Typography>
          </CardContent></Card>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Card><CardContent>
            <Typography variant="overline" color="text.secondary">Assigned Sites</Typography>
            <Typography variant="h4">{labourer.assignments?.length ?? 0}</Typography>
          </CardContent></Card>
        </Grid>
        <Grid item xs={12} sm={4}>
          <Card><CardContent>
            <Typography variant="overline" color="text.secondary">Attendance Records</Typography>
            <Typography variant="h4">{attendance?.length ?? 0}</Typography>
          </CardContent></Card>
        </Grid>
      </Grid>

      <PortalAccessCard type="labour" entityId={id} defaultEmail={labourer.phone ? undefined : ''} />

      {labourer.assignments?.length > 0 && (
        <Box mb={3}>
          <Typography variant="h6" gutterBottom>Assigned Sites</Typography>
          <Box display="flex" gap={1} flexWrap="wrap">
            {labourer.assignments.map((a) => (
              <Chip key={a.id} label={a.projectName} variant="outlined" />
            ))}
          </Box>
        </Box>
      )}

      <Box display="flex" gap={1} mb={2} flexWrap="wrap">
        <Button variant="outlined" size="small" onClick={() => setAssignOpen(true)}>Assign Site</Button>
        <Button variant="outlined" size="small" onClick={() => openAttendance()}>Mark Attendance</Button>
        <Button variant="outlined" size="small" onClick={() => openAdvance()}>Record Advance</Button>
        <Button variant="outlined" size="small" onClick={() => setPaymentOpen(true)}>Record Payment</Button>
      </Box>

      <Card>
        <Tabs value={tab} onChange={(_, v) => setTab(v)} sx={{ px: 2, borderBottom: 1, borderColor: 'divider' }}>
          <Tab label="Attendance" />
          <Tab label="Advances" />
          <Tab label="Payments" />
        </Tabs>

        <TabPanel value={tab} index={0}>
          {attendanceDeleteError && <Alert severity="error">{attendanceDeleteError}</Alert>}
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Date</TableCell>
                  <TableCell>Site</TableCell>
                  <TableCell>Type</TableCell>
                  <TableCell align="right">Earned</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {attendance?.length === 0 ? (
                  <TableRow><TableCell colSpan={5} align="center">No attendance records</TableCell></TableRow>
                ) : attendance?.map((r) => (
                  <TableRow key={r.id}>
                    <TableCell>{r.attendanceDate}</TableCell>
                    <TableCell>{r.projectName || '—'}</TableCell>
                    <TableCell><Chip label={ATTENDANCE_TYPES.find((type) => type.value === r.attendanceType)?.label ?? r.attendanceType} size="small" /></TableCell>
                    <TableCell align="right">{formatCurrency(r.earnedAmount)}</TableCell>
                    <TableCell align="right">
                      <Button size="small" disabled={deleteAttendanceMutation.isPending} onClick={() => openAttendance(r)}>Edit</Button>
                      <Button size="small" color="error" disabled={deleteAttendanceMutation.isPending} onClick={() => {
                        const site = r.projectName ? ' at ' + r.projectName : '';
                        if (window.confirm('Delete ' + (ATTENDANCE_TYPES.find((type) => type.value === r.attendanceType)?.label ?? r.attendanceType).toLowerCase() + ' attendance for ' + r.attendanceDate + site + '?')) {
                          deleteAttendanceMutation.mutate(r.id);
                        }
                      }}>Delete</Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </TabPanel>

        <TabPanel value={tab} index={1}>
          {advanceDeleteError && <Alert severity="error">{advanceDeleteError}</Alert>}
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Date</TableCell>
                  <TableCell>Amount</TableCell>
                  <TableCell>Site</TableCell>
                  <TableCell>Notes</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {advances?.length === 0 ? (
                  <TableRow><TableCell colSpan={5} align="center">No advances recorded</TableCell></TableRow>
                ) : advances?.map((r) => (
                  <TableRow key={r.id}>
                    <TableCell>{r.advanceDate}</TableCell>
                    <TableCell>{formatCurrency(r.amount)}</TableCell>
                    <TableCell>{r.projectName || '—'}</TableCell>
                    <TableCell>{r.notes || '—'}</TableCell>
                    <TableCell align="right">
                      <Button size="small" disabled={deleteAdvanceMutation.isPending} onClick={() => openAdvance(r)}>Edit</Button>
                      <Button size="small" color="error" disabled={deleteAdvanceMutation.isPending} onClick={() => {
                        if (window.confirm('Delete the ' + formatCurrency(r.amount) + ' advance from ' + r.advanceDate + '?')) {
                          deleteAdvanceMutation.mutate(r.id);
                        }
                      }}>Delete</Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </TabPanel>

        <TabPanel value={tab} index={2}>
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Date</TableCell>
                  <TableCell>Amount</TableCell>
                  <TableCell>Method</TableCell>
                  <TableCell>Notes</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {payments?.length === 0 ? (
                  <TableRow><TableCell colSpan={4} align="center">No payments recorded</TableCell></TableRow>
                ) : payments?.map((r) => (
                  <TableRow key={r.id}>
                    <TableCell>{r.paymentDate}</TableCell>
                    <TableCell>{formatCurrency(r.amount)}</TableCell>
                    <TableCell>{r.paymentMethod?.replace('_', ' ')}</TableCell>
                    <TableCell>{r.notes || '—'}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </TabPanel>
      </Card>

      {hisabOpen && (
        <HisabDialog labourerId={id} labourerName={labourer.name} paymentMethods={PAYMENT_METHODS}
          onClose={() => setHisabOpen(false)} />
      )}

      {/* Settlement Dialog */}
      <Dialog open={settlementOpen} onClose={() => setSettlementOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Settlement Summary</DialogTitle>
        <DialogContent>
          <TextField
            fullWidth type="date" label="Calculate through" margin="normal" value={settlementDate}
            slotProps={{ inputLabel: { shrink: true }, htmlInput: { min: '0001-01-01', max: '9999-12-31' } }}
            helperText="Includes the selected date. Leave blank to include all records."
            disabled={settlementMutation.isPending}
            onChange={(event) => {
              setSettlementDate(event.target.value);
              settlementMutation.reset();
            }}
          />
          {settlementMutation.isError && (
            <Alert severity="error" sx={{ my: 2 }}>
              {settlementMutation.error.response?.data?.message || settlementMutation.error.message || 'Could not calculate settlement.'}
            </Alert>
          )}
          {settlement && (
            <Box>
              <Typography variant="h6" gutterBottom>{settlement.labourerName}</Typography>
              <Typography color="text.secondary">
                {settlement.asOf
                  ? `Through ${new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium' }).format(new Date(`${settlement.asOf}T00:00:00`))}`
                  : 'All records'}
              </Typography>
              <Divider sx={{ my: 2 }} />
              <Grid container spacing={2}>
                <Grid item xs={6}><Typography color="text.secondary">{settlement.asOf ? 'Daily Wage on Selected Date' : 'Current Daily Wage'}</Typography><Typography>{formatCurrency(settlement.wageRate)}</Typography></Grid>
                <Grid item xs={6}><Typography color="text.secondary">Full Days</Typography><Typography>{settlement.totalFullDays}</Typography></Grid>
                <Grid item xs={6}><Typography color="text.secondary">Half Days</Typography><Typography>{settlement.totalHalfDays}</Typography></Grid>
                <Grid item xs={6}><Typography color="text.secondary">Paid Days Off</Typography><Typography>{settlement.totalPaidDays ?? 0}</Typography></Grid>
                <Grid item xs={6}><Typography color="text.secondary">Absent Days</Typography><Typography>{settlement.totalAbsentDays}</Typography></Grid>
              </Grid>
              <Divider sx={{ my: 2 }} />
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography>Total Attendance Earnings</Typography>
                <Typography fontWeight={600}>{formatCurrency(settlement.totalAttendanceEarnings)}</Typography>
              </Box>
              {settlement.totalCorrections > 0 && (
                <Box display="flex" justifyContent="space-between" mb={1}>
                  <Typography>Previous Hisab Corrections</Typography>
                  <Typography fontWeight={600}>{formatCurrency(settlement.totalCorrections)}</Typography>
                </Box>
              )}
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography>Total Advances Taken</Typography>
                <Typography fontWeight={600} color="warning.main">− {formatCurrency(settlement.totalAdvances)}</Typography>
              </Box>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography>Total Payments Received</Typography>
                <Typography fontWeight={600} color="info.main">− {formatCurrency(settlement.totalPayments)}</Typography>
              </Box>
              <Divider sx={{ my: 2 }} />
              <Box display="flex" justifyContent="space-between">
                <Typography variant="h6">Outstanding Amount</Typography>
                <Typography variant="h6" color={settlement.outstandingAmount > 0 ? 'error.main' : 'success.main'}>
                  {formatCurrency(settlement.outstandingAmount)}
                </Typography>
              </Box>
            </Box>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setSettlementOpen(false)}>Close</Button>
          <Button variant="contained" disabled={settlementMutation.isPending}
            onClick={() => settlementMutation.mutate(settlementDate)}>
            {settlementMutation.isPending ? 'Calculating…' : 'Calculate'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Attendance Dialog */}
      <Dialog open={attendanceOpen} onClose={() => setAttendanceOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>{attendanceId === null ? 'Mark Attendance' : 'Edit Attendance'}</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2, mt: 1 }}>{error}</Alert>}
          <TextField fullWidth type="date" label="Date" margin="normal" value={attendanceForm.attendanceDate}
            onChange={(e) => setAttendanceForm((p) => ({ ...p, attendanceDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <FormControl fullWidth margin="normal" required>
            <InputLabel>Type</InputLabel>
            <Select value={attendanceForm.attendanceType} label="Type" onChange={(e) => setAttendanceForm((p) => ({ ...p, attendanceType: e.target.value }))}>
              {ATTENDANCE_TYPES.map((t) => <MenuItem key={t.value} value={t.value}>{t.label}</MenuItem>)}
            </Select>
          </FormControl>
          {requiresSite && (
            <FormControl fullWidth margin="normal" required>
              <InputLabel>Site</InputLabel>
              <Select value={attendanceForm.projectId} label="Site" onChange={(e) => setAttendanceForm((p) => ({ ...p, projectId: e.target.value }))}>
                {projects?.map((p) => <MenuItem key={p.id} value={p.id}>{p.name}</MenuItem>)}
              </Select>
            </FormControl>
          )}
          <TextField fullWidth label="Notes" margin="normal" value={attendanceForm.notes}
            onChange={(e) => setAttendanceForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setAttendanceOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={() => attendanceMutation.mutate({
            projectId: requiresSite ? Number(attendanceForm.projectId) : null,
            attendanceDate: attendanceForm.attendanceDate,
            attendanceType: attendanceForm.attendanceType,
            notes: attendanceForm.notes || undefined,
          })} disabled={!attendanceForm.attendanceDate || (requiresSite && !attendanceForm.projectId) || attendanceMutation.isPending}>Save</Button>
        </DialogActions>
      </Dialog>

      {/* Advance Dialog */}
      <Dialog open={advanceOpen} onClose={() => setAdvanceOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>{advanceId === null ? 'Record Advance' : 'Edit Advance'}</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2, mt: 1 }}>{error}</Alert>}
          <TextField fullWidth type="number" label="Amount" margin="normal" required value={advanceForm.amount}
            onChange={(e) => setAdvanceForm((p) => ({ ...p, amount: e.target.value }))} inputProps={{ min: 0.01, step: 0.01 }} />
          <TextField fullWidth type="date" label="Date" margin="normal" value={advanceForm.advanceDate}
            onChange={(e) => setAdvanceForm((p) => ({ ...p, advanceDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <FormControl fullWidth margin="normal">
            <InputLabel>Site (optional)</InputLabel>
            <Select value={advanceForm.projectId} label="Site (optional)" onChange={(e) => setAdvanceForm((p) => ({ ...p, projectId: e.target.value }))}>
              <MenuItem value="">None</MenuItem>
              {projects?.map((p) => <MenuItem key={p.id} value={p.id}>{p.name}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth label="Notes" margin="normal" value={advanceForm.notes}
            onChange={(e) => setAdvanceForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setAdvanceOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={() => advanceMutation.mutate({
            amount: parseFloat(advanceForm.amount),
            advanceDate: advanceForm.advanceDate,
            projectId: advanceForm.projectId ? Number(advanceForm.projectId) : undefined,
            notes: advanceForm.notes || undefined,
          })} disabled={Number(advanceForm.amount) <= 0 || !advanceForm.advanceDate || advanceMutation.isPending}>Save</Button>
        </DialogActions>
      </Dialog>

      {/* Payment Dialog */}
      <Dialog open={paymentOpen} onClose={() => setPaymentOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Record Payment</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2, mt: 1 }}>{error}</Alert>}
          <TextField fullWidth type="number" label="Amount" margin="normal" required value={paymentForm.amount}
            onChange={(e) => setPaymentForm((p) => ({ ...p, amount: e.target.value }))} inputProps={{ min: 0.01, step: 0.01 }} />
          <TextField fullWidth type="date" label="Date" margin="normal" value={paymentForm.paymentDate}
            onChange={(e) => setPaymentForm((p) => ({ ...p, paymentDate: e.target.value }))} InputLabelProps={{ shrink: true }} />
          <FormControl fullWidth margin="normal">
            <InputLabel>Payment Method</InputLabel>
            <Select value={paymentForm.paymentMethod} label="Payment Method" onChange={(e) => setPaymentForm((p) => ({ ...p, paymentMethod: e.target.value }))}>
              {PAYMENT_METHODS.map((m) => <MenuItem key={m.value} value={m.value}>{m.label}</MenuItem>)}
            </Select>
          </FormControl>
          <TextField fullWidth label="Notes" margin="normal" value={paymentForm.notes}
            onChange={(e) => setPaymentForm((p) => ({ ...p, notes: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setPaymentOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={() => paymentMutation.mutate({
            amount: parseFloat(paymentForm.amount),
            paymentDate: paymentForm.paymentDate,
            paymentMethod: paymentForm.paymentMethod,
            projectId: paymentForm.projectId ? Number(paymentForm.projectId) : undefined,
            notes: paymentForm.notes || undefined,
          })} disabled={!paymentForm.amount || paymentMutation.isPending}>Save</Button>
        </DialogActions>
      </Dialog>

      {/* Assign Dialog */}
      <Dialog open={assignOpen} onClose={() => setAssignOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Assign to Site</DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2, mt: 1 }}>{error}</Alert>}
          <FormControl fullWidth margin="normal" required>
            <InputLabel>Project</InputLabel>
            <Select value={assignForm.projectId} label="Project" onChange={(e) => setAssignForm((p) => ({ ...p, projectId: e.target.value }))}>
              {projects?.map((p) => <MenuItem key={p.id} value={p.id}>{p.name}</MenuItem>)}
            </Select>
          </FormControl>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setAssignOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={() => assignMutation.mutate({
            projectId: Number(assignForm.projectId),
            notes: assignForm.notes || undefined,
          })} disabled={!assignForm.projectId || assignMutation.isPending}>Assign</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
