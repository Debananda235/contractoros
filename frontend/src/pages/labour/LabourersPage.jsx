import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Button,
  Card,
  Chip,
  Skeleton,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { labourApi } from '../../api';

const formatCurrency = (amount) =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(amount ?? 0);

export default function LabourersPage() {
  const navigate = useNavigate();

  const { data: labourers, isLoading } = useQuery({
    queryKey: ['labourers'],
    queryFn: () => labourApi.list().then((r) => r.data.data),
  });

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
        <Box>
          <Typography variant="h4">Labour</Typography>
          <Typography color="text.secondary">Manage workers, attendance, and payments</Typography>
        </Box>
        <Button startIcon={<AddIcon />} variant="contained" onClick={() => navigate('/labourers/new')}>
          Add Labourer
        </Button>
      </Box>

      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Name</TableCell>
                <TableCell>Phone</TableCell>
                <TableCell>Daily Wage</TableCell>
                <TableCell>Outstanding</TableCell>
                <TableCell>Status</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {isLoading ? (
                [...Array(3)].map((_, i) => (
                  <TableRow key={i}>
                    {[...Array(5)].map((__, j) => (
                      <TableCell key={j}><Skeleton /></TableCell>
                    ))}
                  </TableRow>
                ))
              ) : labourers?.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={5} align="center" sx={{ py: 4 }}>
                    <Typography color="text.secondary">No labourers yet</Typography>
                  </TableCell>
                </TableRow>
              ) : (
                labourers.map((labourer) => (
                  <TableRow
                    key={labourer.id}
                    hover
                    sx={{ cursor: 'pointer' }}
                    onClick={() => navigate(`/labourers/${labourer.id}`)}
                  >
                    <TableCell>{labourer.name}</TableCell>
                    <TableCell>{labourer.phone || '—'}</TableCell>
                    <TableCell>{formatCurrency(labourer.wageRate)}</TableCell>
                    <TableCell>
                      <Typography
                        color={labourer.outstandingBalance > 0 ? 'error.main' : 'success.main'}
                        fontWeight={600}
                      >
                        {formatCurrency(labourer.outstandingBalance)}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Chip
                        label={labourer.active ? 'Active' : 'Inactive'}
                        size="small"
                        color={labourer.active ? 'success' : 'default'}
                      />
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>
    </Box>
  );
}
