import { Navigate, Outlet } from 'react-router-dom';
import { Box, CircularProgress } from '@mui/material';
import { useAuth } from '../contexts/AuthContext';
import AppLayout from '../components/layout/AppLayout';
import { getHomePath, isPortalUser } from '../utils/auth';

export default function ContractorRoute() {
  const { user, isAuthenticated, loading } = useAuth();

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh">
        <CircularProgress />
      </Box>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (isPortalUser(user)) {
    return <Navigate to={getHomePath(user)} replace />;
  }

  return (
    <AppLayout>
      <Outlet />
    </AppLayout>
  );
}
