import ProjectFile from '../../components/ProjectFile';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Box, Button, Card, LinearProgress, Tab, Tabs, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, Typography,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useState } from 'react';
import { clientPortalApi } from '../../api';
import fmt from '../../utils/currency';

export default function ClientProjectPage() {
  const { projectId } = useParams();
  const navigate = useNavigate();
  const [tab, setTab] = useState(0);

  const { data: project } = useQuery({
    queryKey: ['client-portal-project', projectId],
    queryFn: () => clientPortalApi.project(projectId).then((r) => r.data.data),
  });

  const { data: bills } = useQuery({
    queryKey: ['client-portal-bills', projectId],
    queryFn: () => clientPortalApi.bills(projectId).then((r) => r.data.data),
    enabled: tab === 0,
  });

  const { data: payments } = useQuery({
    queryKey: ['client-portal-payments', projectId],
    queryFn: () => clientPortalApi.payments(projectId).then((r) => r.data.data),
    enabled: tab === 1,
  });

  const { data: progress } = useQuery({
    queryKey: ['client-portal-progress', projectId],
    queryFn: () => clientPortalApi.progress(projectId).then((r) => r.data.data),
    enabled: tab === 2,
  });

  const { data: documents } = useQuery({
    queryKey: ['client-portal-documents', projectId],
    queryFn: () => clientPortalApi.documents(projectId).then((r) => r.data.data),
    enabled: tab === 3,
  });

  return (
    <Box>
      <Button startIcon={<ArrowBackIcon />} onClick={() => navigate('/portal/client')} sx={{ mb: 2 }}>
        Back to Projects
      </Button>

      <Typography variant="h4" fontWeight={700} gutterBottom>{project?.name}</Typography>
      <Typography color="text.secondary" mb={2}>{project?.siteAddress}</Typography>

      <Box mb={4} p={2} sx={{ bgcolor: 'action.hover', borderRadius: 2 }}>
        <Typography variant="body2" color="text.secondary" gutterBottom>Site Progress</Typography>
        <Box display="flex" alignItems="center" gap={2}>
          <LinearProgress variant="determinate" value={project?.latestProgressPercent ?? 0}
            sx={{ flex: 1, height: 10, borderRadius: 5 }} />
          <Typography variant="h6">{project?.latestProgressPercent ?? 0}%</Typography>
        </Box>
      </Box>

      <Card>
        <Tabs value={tab} onChange={(_, v) => setTab(v)} sx={{ px: 2, borderBottom: 1, borderColor: 'divider' }}>
          <Tab label="Bills" />
          <Tab label="Payments" />
          <Tab label="Progress" />
          <Tab label="Documents" />
        </Tabs>
        <Box p={2}>
          {tab === 0 && (
            <TableContainer>
              <Table size="small">
                <TableHead><TableRow><TableCell>Date</TableCell><TableCell>Category</TableCell><TableCell align="right">Amount</TableCell></TableRow></TableHead>
                <TableBody>
                  {bills?.map((b) => (
                    <TableRow key={b.id}>
                      <TableCell>{b.billDate}</TableCell>
                      <TableCell>{b.category}</TableCell>
                      <TableCell align="right">{fmt(b.amount)}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
          {tab === 1 && (
            <TableContainer>
              <Table size="small">
                <TableHead><TableRow><TableCell>Date</TableCell><TableCell align="right">Amount</TableCell></TableRow></TableHead>
                <TableBody>
                  {payments?.map((p) => (
                    <TableRow key={p.id}>
                      <TableCell>{p.paymentDate}</TableCell>
                      <TableCell align="right">{fmt(p.amount)}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
          {tab === 2 && (
            <TableContainer>
              <Table size="small">
                <TableHead><TableRow><TableCell>Date</TableCell><TableCell>Title</TableCell><TableCell>Progress</TableCell></TableRow></TableHead>
                <TableBody>
                  {progress?.map((p) => (
                    <TableRow key={p.id}>
                      <TableCell>{p.reportedDate}</TableCell>
                      <TableCell>{p.title}</TableCell>
                      <TableCell>{p.progressPercent}%</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
          {tab === 3 && (
            <TableContainer>
              <Table size="small">
                <TableHead><TableRow><TableCell>Title</TableCell><TableCell>Type</TableCell><TableCell>File</TableCell></TableRow></TableHead>
                <TableBody>
                  {documents?.map((d) => (
                    <TableRow key={d.id}>
                      <TableCell>{d.title || d.fileName}</TableCell>
                      <TableCell>{d.docType}</TableCell>
                      <TableCell>
                        {d.filePath && (
                          <ProjectFile path={d.filePath} name={d.fileName} />
                        )}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
        </Box>
      </Card>
    </Box>
  );
}
