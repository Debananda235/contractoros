import ProjectFile from '../../components/ProjectFile';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Box, Button, Card, Chip, LinearProgress, Tab, Tabs, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, Typography,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useState } from 'react';
import { engineerPortalApi } from '../../api';
import fmt from '../../utils/currency';

export default function EngineerProjectPage() {
  const { projectId } = useParams();
  const navigate = useNavigate();
  const [tab, setTab] = useState(0);

  const { data: project } = useQuery({
    queryKey: ['engineer-portal-project', projectId],
    queryFn: () => engineerPortalApi.project(projectId).then((r) => r.data.data),
  });

  const { data: quotations } = useQuery({
    queryKey: ['engineer-portal-quotations', projectId],
    queryFn: () => engineerPortalApi.quotations(projectId).then((r) => r.data.data),
    enabled: tab === 0,
  });

  const { data: variations } = useQuery({
    queryKey: ['engineer-portal-variations', projectId],
    queryFn: () => engineerPortalApi.variations(projectId).then((r) => r.data.data),
    enabled: tab === 1,
  });

  const { data: progress } = useQuery({
    queryKey: ['engineer-portal-progress', projectId],
    queryFn: () => engineerPortalApi.progress(projectId).then((r) => r.data.data),
    enabled: tab === 2,
  });

  const { data: documents } = useQuery({
    queryKey: ['engineer-portal-documents', projectId],
    queryFn: () => engineerPortalApi.documents(projectId).then((r) => r.data.data),
    enabled: tab === 3,
  });

  return (
    <Box>
      <Button startIcon={<ArrowBackIcon />} onClick={() => navigate('/portal/engineer')} sx={{ mb: 2 }}>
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
          <Tab label="Quotations" />
          <Tab label="Variations" />
          <Tab label="Progress" />
          <Tab label="Documents" />
        </Tabs>
        <Box p={2}>
          {tab === 0 && (
            <TableContainer>
              <Table size="small">
                <TableHead><TableRow><TableCell>Title</TableCell><TableCell>Status</TableCell><TableCell align="right">Amount</TableCell></TableRow></TableHead>
                <TableBody>
                  {quotations?.map((q) => (
                    <TableRow key={q.id}>
                      <TableCell>{q.title || q.quotationNumber || '—'}</TableCell>
                      <TableCell><Chip label={q.status} size="small" /></TableCell>
                      <TableCell align="right">{fmt(q.amount)}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
          {tab === 1 && (
            <TableContainer>
              <Table size="small">
                <TableHead><TableRow><TableCell>Title</TableCell><TableCell>Type</TableCell><TableCell align="right">Amount</TableCell></TableRow></TableHead>
                <TableBody>
                  {variations?.map((v) => (
                    <TableRow key={v.id}>
                      <TableCell>{v.title}</TableCell>
                      <TableCell>{v.variationType?.replace('_', ' ')}</TableCell>
                      <TableCell align="right">{fmt(v.amount)}</TableCell>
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
