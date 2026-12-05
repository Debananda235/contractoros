import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Accordion, AccordionDetails, AccordionSummary, Alert, Button, Dialog, DialogActions, DialogContent,
  DialogTitle, Divider, LinearProgress, MenuItem, Stack, Tab, Tabs, TextField, Typography,
} from '@mui/material';
import ExpandMoreIcon from '@mui/icons-material/ExpandMore';
import { labourApi } from '../../api';

const currency = new Intl.NumberFormat('en-IN', {
  style: 'currency', currency: 'INR', minimumFractionDigits: 0, maximumFractionDigits: 2,
});
const dates = new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium' });
const dateLabel = (date) => dates.format(new Date(date + 'T12:00:00'));
const message = (error) => error?.response?.data?.message || 'Could not complete the request. Try again.';

function dateValue(date = new Date()) {
  return [date.getFullYear(), date.getMonth() + 1, date.getDate()]
    .map((part) => String(part).padStart(2, '0')).join('-');
}

function nextDay(value) {
  const date = new Date(value + 'T12:00:00');
  date.setDate(date.getDate() + 1);
  return dateValue(date);
}

function DateField({ min, max, ...props }) {
  return <TextField type="date" size="small" required fullWidth
    slotProps={{ inputLabel: { shrink: true }, htmlInput: { min, max } }} {...props} />;
}

function AmountField({ min = 0, max, ...props }) {
  return <TextField type="number" size="small" required fullWidth
    slotProps={{ htmlInput: { min, max, step: '0.01' } }} {...props} />;
}

function AmountRow({ label, amount, total = false }) {
  return (
    <Stack direction="row" justifyContent="space-between" gap={2}>
      <Typography fontWeight={total ? 700 : undefined}>{label}</Typography>
      <Typography fontWeight={600} sx={{ whiteSpace: 'nowrap' }}>{currency.format(amount || 0)}</Typography>
    </Stack>
  );
}

function HisabBreakdown({ hisab }) {
  const { settlement } = hisab;
  return (
    <Stack spacing={1}>
      <Typography color="text.secondary" variant="body2">
        {hisab.startsOn ? dateLabel(hisab.startsOn) + ' to ' : 'Through '}{dateLabel(settlement.asOf)}
      </Typography>
      <AmountRow label="Balance carried forward" amount={hisab.openingBalance} />
      <AmountRow label="Attendance earnings" amount={settlement.totalAttendanceEarnings} />
      <Typography color="text.secondary" variant="body2">
        {settlement.totalFullDays} full days · {settlement.totalHalfDays} half days · {settlement.totalPaidDays} paid days off · {settlement.totalAbsentDays} absent
      </Typography>
      {hisab.corrections.map((correction) => (
        <div key={correction.id}>
          <AmountRow label={'Previous Hisab correction · ' + dateLabel(correction.workDate)} amount={correction.amount} />
          <Typography color="text.secondary" variant="body2">{correction.reason}</Typography>
        </div>
      ))}
      <AmountRow label="Advances" amount={-settlement.totalAdvances} />
      <AmountRow label="Payments already recorded" amount={-settlement.totalPayments} />
      <Divider />
      <AmountRow label="Balance before this payout" amount={settlement.outstandingAmount} total />
      {hisab.id && (
        <>
          <AmountRow label={hisab.paymentDate ? 'Paid on ' + dateLabel(hisab.paymentDate) : 'Paid at confirmation'}
            amount={hisab.paidAtConfirmation} />
          <AmountRow label="Carried to next Hisab" amount={hisab.remainingBalance} total />
        </>
      )}
    </Stack>
  );
}

export default function HisabDialog({ labourerId, labourerName, paymentMethods, onClose }) {
  const today = dateValue();
  const queryClient = useQueryClient();
  const [tab, setTab] = useState('current');
  const [cutoff, setCutoff] = useState(today);
  const [paidAmount, setPaidAmount] = useState('0');
  const [paymentDate, setPaymentDate] = useState(today);
  const [paymentMethod, setPaymentMethod] = useState('CASH');
  const [correctionOpen, setCorrectionOpen] = useState(false);
  const [correction, setCorrection] = useState({ workDate: '', appliedOn: today, amount: '', reason: '' });
  const [savedHisabId, setSavedHisabId] = useState(null);

  const historyKey = ['labour-hisabs', labourerId];
  const correctionsKey = ['hisab-corrections', labourerId];
  const history = useQuery({
    queryKey: historyKey,
    queryFn: () => labourApi.hisabs(labourerId).then((response) => response.data.data),
  });
  const latestCutoff = history.data?.[0]?.settlement.asOf;
  const earliestCutoff = latestCutoff ? nextDay(latestCutoff) : undefined;
  const hasOpenDate = !earliestCutoff || earliestCutoff <= today;
  const openCorrections = useQuery({
    queryKey: correctionsKey,
    queryFn: () => labourApi.hisabCorrections(labourerId).then((response) => response.data.data),
    enabled: Boolean(latestCutoff),
  });
  const preview = useMutation({
    mutationFn: () => labourApi.previewHisab(labourerId, cutoff).then((response) => response.data.data),
  });
  const amountDue = preview.data?.settlement.outstandingAmount;
  const maxPayment = Math.max(0, amountDue ?? 0);

  function refreshBalances() {
    for (const key of ['labourer', 'labourers', 'labourer-payments', 'report-labour-balances',
      'dashboard-summary', 'labour-portal-settlement', 'labour-portal-dashboard', 'labour-portal-payments']) {
      void queryClient.invalidateQueries({ queryKey: [key] });
    }
  }

  const confirm = useMutation({
    mutationFn: () => labourApi.confirmHisab(labourerId, {
      through: preview.data.settlement.asOf,
      previousHisabId: preview.data.previousHisabId,
      expectedAmountDue: amountDue,
      paidAmount,
      paymentDate: Number(paidAmount) > 0 ? paymentDate : null,
      paymentMethod,
    }).then((response) => response.data.data),
    onSuccess: (hisab) => {
      queryClient.setQueryData(historyKey, (previous = []) =>
        [hisab, ...previous.filter((item) => item.id !== hisab.id)]);
      setSavedHisabId(hisab.id);
      setTab('history');
      setPaidAmount('0');
      setCorrectionOpen(false);
      preview.reset();
      void queryClient.invalidateQueries({ queryKey: historyKey });
      void queryClient.invalidateQueries({ queryKey: correctionsKey });
      refreshBalances();
    },
    onError: () => {
      preview.reset();
      void queryClient.invalidateQueries({ queryKey: historyKey });
      void queryClient.invalidateQueries({ queryKey: correctionsKey });
    },
  });

  const changeCorrection = useMutation({
    mutationFn: (correctionId) => correctionId == null
      ? labourApi.recordHisabCorrection(labourerId, correction)
      : labourApi.deleteHisabCorrection(labourerId, correctionId),
    onSuccess: () => {
      setCorrectionOpen(false);
      setCorrection({ workDate: '', appliedOn: today, amount: '', reason: '' });
      preview.reset();
      void queryClient.invalidateQueries({ queryKey: correctionsKey });
      refreshBalances();
    },
  });

  const busy = preview.isPending || confirm.isPending || changeCorrection.isPending;

  function calculate(event) {
    event.preventDefault();
    confirm.reset();
    setPaidAmount('0');
    setPaymentDate(today);
    preview.mutate();
  }

  return (
    <Dialog open onClose={busy ? undefined : onClose} maxWidth="sm" fullWidth>
      <DialogTitle>Hisab · {labourerName}</DialogTitle>
      <DialogContent dividers>
        <Tabs value={tab} onChange={(_, value) => setTab(value)} sx={{ mb: 2 }}>
          <Tab value="current" label="Current Hisab" disabled={busy} />
          <Tab value="history" label="History" disabled={busy} />
        </Tabs>
        {history.isPending && <LinearProgress />}
        {history.isError && <Alert severity="error" action={<Button onClick={() => history.refetch()}>Retry</Button>}>{message(history.error)}</Alert>}
        {history.isSuccess && tab === 'current' && (
          <Stack spacing={2}>
            {latestCutoff && <Typography color="text.secondary">Confirmed through {dateLabel(latestCutoff)}.</Typography>}
            {hasOpenDate ? (
              <Stack component="form" direction="row" gap={1} onSubmit={calculate}>
                <DateField label="Calculate through" value={cutoff} min={earliestCutoff} max={today}
                  disabled={busy} onChange={(event) => {
                    setCutoff(event.target.value);
                    confirm.reset();
                    preview.reset();
                  }} />
                <Button type="submit" variant="outlined" disabled={busy}>Calculate</Button>
              </Stack>
            ) : <Typography>The next Hisab starts on {dateLabel(earliestCutoff)}.</Typography>}
            {preview.isPending && <LinearProgress />}
            {(preview.isError || confirm.isError) && <Alert severity="error">{message(preview.error || confirm.error)}</Alert>}
            {preview.data && (
              <Stack spacing={2}>
                <HisabBreakdown hisab={preview.data} />
                <Stack component="form" spacing={2} onSubmit={(event) => { event.preventDefault(); confirm.mutate(); }}>
                  <Stack direction="row" gap={1} alignItems="center">
                    <AmountField label="Amount paid now (₹)" value={paidAmount} max={maxPayment}
                      onChange={(event) => setPaidAmount(event.target.value)} disabled={busy} />
                    <Button disabled={busy || maxPayment === 0} onClick={() => setPaidAmount(maxPayment.toFixed(2))}>
                      Full amount
                    </Button>
                  </Stack>
                  {Number(paidAmount) > 0 && (
                    <Stack direction={{ xs: 'column', sm: 'row' }} gap={1}>
                      <DateField label="Actual payment date" min={preview.data.settlement.asOf} max={today}
                        value={paymentDate} onChange={(event) => setPaymentDate(event.target.value)} disabled={busy} />
                      <TextField select size="small" label="Payment method" value={paymentMethod} fullWidth
                        onChange={(event) => setPaymentMethod(event.target.value)} disabled={busy}>
                        {paymentMethods.map((method) => <MenuItem key={method.value} value={method.value}>{method.label}</MenuItem>)}
                      </TextField>
                    </Stack>
                  )}
                  <AmountRow label="Carry forward" amount={amountDue - Number(paidAmount)} />
                  <Typography color="text.secondary" variant="body2">Confirming closes this period. Use Amount paid now for a new payment only.</Typography>
                  <Button type="submit" variant="contained" disabled={busy}>Confirm Hisab</Button>
                </Stack>
              </Stack>
            )}
            {latestCutoff && (
              <Stack spacing={1.5}>
                <Divider />
                <Stack direction="row" justifyContent="space-between" alignItems="center" gap={1}>
                  <Typography variant="subtitle1">Previous Hisab corrections</Typography>
                  {hasOpenDate && <Button disabled={busy} onClick={() => { changeCorrection.reset(); setCorrectionOpen(!correctionOpen); }}>
                    {correctionOpen ? 'Cancel' : 'Add missed wages'}
                  </Button>}
                </Stack>
                {openCorrections.isError && <Alert severity="error" action={<Button onClick={() => openCorrections.refetch()}>Retry</Button>}>{message(openCorrections.error)}</Alert>}
                {changeCorrection.isError && <Alert severity="error">{message(changeCorrection.error)}</Alert>}
                {openCorrections.data?.map((entry) => (
                  <Stack key={entry.id} direction="row" alignItems="center" justifyContent="space-between" gap={1}>
                    <div>
                      <Typography>{dateLabel(entry.workDate)} · {currency.format(entry.amount)}</Typography>
                      <Typography color="text.secondary" variant="body2">
                        Applies on {dateLabel(entry.appliedOn)} · {entry.reason}
                      </Typography>
                    </div>
                    <Button size="small" color="error" disabled={busy} onClick={() => changeCorrection.mutate(entry.id)}
                      aria-label={'Remove correction for ' + dateLabel(entry.workDate)}>Remove</Button>
                  </Stack>
                ))}
                {correctionOpen && (
                  <CorrectionForm value={correction} onChange={setCorrection} min={earliestCutoff}
                    latestCutoff={latestCutoff} today={today} busy={busy} onSave={() => changeCorrection.mutate(null)} />
                )}
              </Stack>
            )}
          </Stack>
        )}
        {history.isSuccess && tab === 'history' && (
          <>
            {savedHisabId && <Alert severity="success" sx={{ mb: 2 }}>Hisab confirmed.</Alert>}
            {!history.data.length && <Typography color="text.secondary">No confirmed Hisabs yet.</Typography>}
            {history.data.map((hisab) => (
              <Accordion key={hisab.id} defaultExpanded={hisab.id === savedHisabId} disableGutters>
                <AccordionSummary expandIcon={<ExpandMoreIcon />}>
                  <Typography>Through {dateLabel(hisab.settlement.asOf)}</Typography>
                </AccordionSummary>
                <AccordionDetails><HisabBreakdown hisab={hisab} /></AccordionDetails>
              </Accordion>
            ))}
          </>
        )}
      </DialogContent>
      <DialogActions><Button onClick={onClose} disabled={busy}>Close</Button></DialogActions>
    </Dialog>
  );
}

function CorrectionForm({ value, onChange, min, latestCutoff, today, busy, onSave }) {
  return (
    <Stack component="form" spacing={1.5} onSubmit={(event) => { event.preventDefault(); onSave(); }}>
      <Stack direction={{ xs: 'column', sm: 'row' }} gap={1}>
        <DateField label="Original work date" max={latestCutoff} value={value.workDate}
          onChange={(event) => onChange({ ...value, workDate: event.target.value })} disabled={busy} />
        <DateField label="Apply on" min={min} max={today} value={value.appliedOn}
          onChange={(event) => onChange({ ...value, appliedOn: event.target.value })} disabled={busy} />
      </Stack>
      <AmountField label="Missed wages (₹)" min={0.01} max={9999999999.99} value={value.amount}
        onChange={(event) => onChange({ ...value, amount: event.target.value })} disabled={busy} />
      <TextField required size="small" label="Reason" value={value.reason} disabled={busy}
        slotProps={{ htmlInput: { maxLength: 500 } }}
        onChange={(event) => onChange({ ...value, reason: event.target.value })} />
      <Button type="submit" variant="outlined" disabled={busy || !value.reason.trim()}>Save correction</Button>
    </Stack>
  );
}
