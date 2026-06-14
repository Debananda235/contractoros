import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Box,
  Button,
  Card,
  IconButton,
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
import EditIcon from '@mui/icons-material/Edit';
import { personApi } from '../../api';

export default function PersonsPage() {
  const navigate = useNavigate();

  const { data: persons, isLoading } = useQuery({
    queryKey: ['persons'],
    queryFn: () => personApi.list().then((r) => r.data.data),
  });

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
        <Box>
          <Typography variant="h4">Contacts</Typography>
          <Typography color="text.secondary">
            Clients, engineers, supervisors, suppliers — reusable across projects
          </Typography>
        </Box>
        <Button startIcon={<AddIcon />} variant="contained" onClick={() => navigate('/persons/new')}>
          New Contact
        </Button>
      </Box>

      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Name</TableCell>
                <TableCell>Company</TableCell>
                <TableCell>Phone</TableCell>
                <TableCell>Email</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {isLoading ? (
                [...Array(3)].map((_, i) => (
                  <TableRow key={i}>
                    {[...Array(5)].map((__, j) => (
                      <TableCell key={j}>
                        <Skeleton />
                      </TableCell>
                    ))}
                  </TableRow>
                ))
              ) : persons?.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={5} align="center" sx={{ py: 4 }}>
                    <Typography color="text.secondary">No contacts yet</Typography>
                  </TableCell>
                </TableRow>
              ) : (
                persons.map((person) => (
                  <TableRow key={person.id} hover>
                    <TableCell>{person.name}</TableCell>
                    <TableCell>{person.company || '—'}</TableCell>
                    <TableCell>{person.phone || '—'}</TableCell>
                    <TableCell>{person.email || '—'}</TableCell>
                    <TableCell align="right">
                      <IconButton onClick={() => navigate(`/persons/${person.id}/edit`)}>
                        <EditIcon />
                      </IconButton>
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
