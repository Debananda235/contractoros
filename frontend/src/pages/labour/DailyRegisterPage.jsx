import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import {
  Alert, Box, Button, Card, Chip, InputAdornment, LinearProgress, MenuItem,
  Stack, TextField, Typography,
} from '@mui/material';
import SaveOutlined from '@mui/icons-material/SaveOutlined';
import { labourApi, projectApi } from '../../api';

const statuses = [
  ['FULL_DAY', 'Present'],
  ['HALF_DAY', 'Half day'],
  ['PAID_DAY', 'Paid day off'],
  ['ABSENT', 'Absent'],
];

const currency = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' });
const columns = 'minmax(130px, 1.1fr) minmax(245px, 1.6fr) minmax(140px, 1fr) minmax(138px, 0.9fr)';

function localToday() {
  const now = new Date();
  return [now.getFullYear(), now.getMonth() + 1, now.getDate()]
    .map((part) => String(part).padStart(2, '0')).join('-');
}

function createRequestId() {
  const bytes = crypto.getRandomValues(new Uint8Array(16));
  bytes[6] = (bytes[6] & 0x0f) | 0x40;
  bytes[8] = (bytes[8] & 0x3f) | 0x80;
  const hex = Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('');
  return [hex.slice(0, 8), hex.slice(8, 12), hex.slice(12, 16), hex.slice(16, 20), hex.slice(20)].join('-');
}

function SiteField({ label, value, onChange, projects, disabled, error, emptyLabel }) {
  return (
    <TextField select fullWidth size="small" label={label} value={value}
      onChange={(event) => onChange(event.target.value)} disabled={disabled}
      error={Boolean(error)} helperText={error}>
      <MenuItem value="">{emptyLabel}</MenuItem>
      {projects.map((project) => <MenuItem key={project.id} value={project.id}>{project.name}</MenuItem>)}
    </TextField>
  );
}

export default function DailyRegisterPage() {
  const [date, setDate] = useState(localToday);
  return <Register key={date} date={date} setDate={setDate} />;
}

function Register({ date, setDate }) {
  const queryClient = useQueryClient();
  const [drafts, setDrafts] = useState({});
  const [defaultSite, setDefaultSite] = useState('');
  const [saving, setSaving] = useState(false);
  const [errors, setErrors] = useState({});
  const [notice, setNotice] = useState(null);

  const projects = useQuery({
    queryKey: ['projects'],
    queryFn: () => projectApi.list().then((response) => response.data.data),
  });
  const registerKey = ['daily-register', date];
  const register = useQuery({
    queryKey: registerKey,
    queryFn: async () => {
      const { data } = await labourApi.list();
      return Promise.all(data.data.map(async (worker) => {
        const [attendance, advances] = await Promise.all([
          labourApi.attendance(worker.id),
          labourApi.advances(worker.id),
        ]);
        return {
          ...worker,
          attendance: attendance.data.data.filter((record) => record.attendanceDate === date),
          advances: advances.data.data.filter((record) => record.advanceDate === date),
        };
      })).then((rows) => rows.filter((row) => row.active || row.attendance.length || row.advances.length));
    },
    staleTime: 0,
  });

  const rows = register.data ?? [];
  const hasDrafts = Object.keys(drafts).length > 0;
  const hasPendingAdvance = Object.values(drafts).some((draft) => draft.requestId);
  const siteOptions = projects.data ?? [];

  function changeRow(id, patch) {
    setDrafts((previous) => ({ ...previous, [id]: { ...previous[id], ...patch } }));
    setErrors((previous) => ({ ...previous, [id]: {} }));
    setNotice(null);
  }

  async function saveRegister(event) {
    event.preventDefault();
    if (saving || !hasDrafts) return;

    const nextErrors = {};
    const entries = rows.flatMap((worker) => {
      const draft = drafts[worker.id];
      if (!draft) return [];
      const existing = worker.attendance[0];
      const status = draft.status ?? existing?.attendanceType;
      const site = draft.site || existing?.projectId || defaultSite;
      const requiresSite = status === 'FULL_DAY' || status === 'HALF_DAY';
      const projectId = requiresSite ? site : null;
      const attendanceChanged = worker.attendance.length < 2 && status &&
        (status !== existing?.attendanceType || projectId !== (existing?.projectId ?? null));
      const advance = draft.advance?.trim();
      const problems = {};
      if (attendanceChanged && requiresSite && !projectId) {
        problems.site = 'Choose a site.';
      }
      if (advance && (!/^\d+(\.\d{1,2})?$/.test(advance) || Number(advance) < 0.01)) {
        problems.advance = 'Enter a positive amount with up to two decimal places.';
      }
      if (Object.keys(problems).length) nextErrors[worker.id] = problems;
      return [{ worker, draft, existing, status, projectId, attendanceChanged, advance }];
    });

    setErrors(nextErrors);
    if (Object.keys(nextErrors).length) {
      setNotice({ severity: 'error', text: 'Review the highlighted entries before saving.' });
      return;
    }

    setSaving(true);
    setNotice(null);
    let saved = 0;
    const remainingDrafts = {};
    const updates = {};
    try {
      for (const entry of entries) {
        const { worker, draft, existing, status, projectId, attendanceChanged, advance } = entry;
        const { id } = worker;
        const remaining = { ...draft };
        const updated = { attendance: worker.attendance, advances: worker.advances };
        let action = 'attendance';
        try {
          if (attendanceChanged) {
            const payload = { attendanceDate: date, attendanceType: status, projectId, notes: existing?.notes };
            const { data } = existing
              ? await labourApi.updateAttendance(id, existing.id, payload)
              : await labourApi.recordAttendance(id, payload);
            updated.attendance = [data.data];
            saved += 1;
          }
          delete remaining.status;
          delete remaining.site;

          action = 'advance';
          if (advance) {
            const requestId = draft.requestId ?? createRequestId();
            remaining.requestId = requestId;
            const { data } = await labourApi.recordAdvance(id, {
              amount: advance, advanceDate: date, requestId,
            });
            updated.advances = [...worker.advances.filter((item) => item.id !== data.data.id), data.data];
            saved += 1;
          }
          delete remaining.advance;
          delete remaining.requestId;
        } catch (error) {
          if (action === 'advance' && error.response?.status >= 400 && error.response.status < 500) {
            delete remaining.requestId;
          }
          nextErrors[id] = {
            save: error.response?.data?.message ||
              (remaining.requestId ? 'Advance could not be confirmed. Save again to check the same entry.'
                : 'Could not save this entry. Try again.'),
          };
          remainingDrafts[id] = remaining;
        }
        updates[id] = updated;
      }

      setDrafts(remainingDrafts);
      await queryClient.cancelQueries({ queryKey: registerKey });
      queryClient.setQueryData(registerKey, (previous) =>
        previous?.map((worker) => ({ ...worker, ...updates[worker.id] })));
      setErrors({ ...nextErrors });
      setNotice(Object.keys(nextErrors).length
        ? { severity: 'warning', text: `${saved} saved. Review the rows that still need attention.` }
        : { severity: 'success', text: saved ? 'Daily register saved.' : 'No changes to save.' });
      if (saved) {
        for (const key of ['daily-register', 'labourers', 'labourer', 'labourer-attendance',
          'labourer-advances', 'labourer-settlement', 'report-labour-balances', 'dashboard-summary',
          'financial-summary', 'report-profitability',
          'labour-portal-advances', 'labour-portal-attendance', 'labour-portal-settlement', 'labour-portal-dashboard']) {
          void queryClient.invalidateQueries({ queryKey: [key], refetchType: 'inactive' });
        }
      }
    } finally {
      setSaving(false);
    }
  }

  function changeDate(nextDate) {
    if (!nextDate) return;
    if (!hasDrafts || window.confirm('Discard unsaved changes and switch dates?')) setDate(nextDate);
  }

  return (
    <Box component="form" onSubmit={saveRegister} maxWidth={1200} mx="auto">
      <Typography component="h1" variant="h4" gutterBottom>Daily register</Typography>
      <Typography color="text.secondary" mb={3}>Mark attendance and enter cash advances for the whole crew.</Typography>

      <Card sx={{ p: { xs: 2, sm: 2.5 }, mb: 2.5 }}>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField type="date" size="small" label="Register date" value={date}
            onChange={(event) => changeDate(event.target.value)} disabled={saving || hasPendingAdvance}
            slotProps={{ inputLabel: { shrink: true } }} sx={{ minWidth: 180 }} />
          <Box sx={{ width: { sm: 260 } }}>
            <SiteField label="Default site" value={defaultSite} onChange={setDefaultSite}
              projects={siteOptions} disabled={saving || projects.isPending || projects.isError}
              emptyLabel="Choose per worker" />
          </Box>
        </Stack>
      </Card>

      {(register.isPending || projects.isPending) && <LinearProgress aria-label="Loading register" />}
      {(register.isError || projects.isError) && (
        <Alert severity="error" action={<Button onClick={() => { void register.refetch(); void projects.refetch(); }}>Retry</Button>}>
          Could not load the daily register.
        </Alert>
      )}

      {register.isSuccess && projects.isSuccess && (
        <>
          <Card>
            <Box sx={{ display: { xs: 'none', lg: 'grid' }, gridTemplateColumns: columns,
              gap: 2, px: 2.5, py: 1.5, bgcolor: 'action.hover' }}>
              {['Labourer', 'Attendance', 'Site', 'Cash advance'].map((heading) => (
                <Typography key={heading} variant="subtitle2" color="text.secondary">{heading}</Typography>
              ))}
            </Box>
            {!rows.length && (
              <Box sx={{ p: 3 }}>
                <Typography color="text.secondary">No workers to show for this date.</Typography>
                <Button component={Link} to="/labourers/new" sx={{ mt: 1 }}>Add labourer</Button>
              </Box>
            )}
            {rows.map((worker) => {
              const draft = drafts[worker.id] ?? {};
              const existing = worker.attendance[0];
              const multiSite = worker.attendance.length > 1;
              const status = draft.status ?? existing?.attendanceType;
              const site = draft.site || existing?.projectId || defaultSite;
              const problems = errors[worker.id] ?? {};
              return (
                <Box key={worker.id} sx={{ p: { xs: 2, sm: 2.5 }, borderTop: '1px solid', borderColor: 'divider' }}>
                  <Box sx={{ display: 'grid', gridTemplateColumns: { xs: 'minmax(0, 1fr)', lg: columns }, gap: 2, alignItems: 'start' }}>
                    <Box>
                      <Typography component="h2" variant="subtitle1" fontWeight={700}>{worker.name}</Typography>
                      {!worker.active && <Chip size="small" label="Inactive" />}
                    </Box>
                    {multiSite ? (
                      <Box>
                        <Typography variant="body2">{worker.attendance.length} attendance entries</Typography>
                        <Button component={Link} to={`/labourers/${worker.id}`} size="small">View entries</Button>
                      </Box>
                    ) : (
                      <Stack direction="row" useFlexGap spacing={0.5} flexWrap="wrap" role="group" aria-label={`Attendance for ${worker.name}`}>
                        {statuses.map(([value, label]) => (
                          <Button key={value} size="small" variant={status === value ? 'contained' : 'outlined'}
                            color={value === 'ABSENT' && status === value ? 'error' : 'primary'}
                            aria-pressed={status === value} disabled={saving}
                            onClick={() => changeRow(worker.id, { status: value })}>{label}</Button>
                        ))}
                      </Stack>
                    )}
                    {multiSite ? (
                      <Typography variant="body2">{worker.attendance.map((item) => item.projectName).filter(Boolean).join(', ')}</Typography>
                    ) : (status === 'ABSENT' || status === 'PAID_DAY') ? (
                      <Typography variant="body2" color="text.secondary" sx={{ py: 1 }}>
                        {status === 'PAID_DAY' ? 'Full wage · no site needed' : 'No site needed'}
                      </Typography>
                    ) : (
                      <SiteField label={`Site for ${worker.name}`} value={site} projects={siteOptions}
                        onChange={(value) => changeRow(worker.id, { site: value })}
                        disabled={saving || !status} error={problems.site} emptyLabel="Choose a site" />
                    )}
                    <TextField label={`Advance for ${worker.name}`} size="small" value={draft.advance ?? ''}
                      disabled={saving || Boolean(draft.requestId)}
                      onChange={(event) => changeRow(worker.id, { advance: event.target.value })}
                      error={Boolean(problems.advance)}
                      helperText={problems.advance || (worker.advances.length
                        ? `${currency.format(worker.advances.reduce((total, item) => total + Number(item.amount), 0))} recorded`
                        : undefined)}
                      slotProps={{ htmlInput: { inputMode: 'decimal' },
                        input: { startAdornment: <InputAdornment position="start">₹</InputAdornment> } }} />
                  </Box>
                  {problems.save && <Alert severity="error" sx={{ mt: 2 }}>{problems.save}</Alert>}
                </Box>
              );
            })}
          </Card>
          <Stack spacing={1.5} sx={{ position: 'sticky', bottom: 0, bgcolor: 'background.default', py: 2, zIndex: 1 }}>
            {notice && <Alert severity={notice.severity}>{notice.text}</Alert>}
            <Stack direction="row" justifyContent="flex-end" spacing={1}>
              {hasDrafts && !hasPendingAdvance && (
                <Button disabled={saving} onClick={() => { setDrafts({}); setErrors({}); setNotice(null); }}>
                  Discard changes
                </Button>
              )}
              <Button type="submit" variant="contained" startIcon={<SaveOutlined />} disabled={saving || !hasDrafts}>
                {saving ? 'Saving…' : 'Save register'}
              </Button>
            </Stack>
          </Stack>
        </>
      )}
    </Box>
  );
}
