import { Navigate, Outlet } from 'react-router-dom';
import { Box, CircularProgress } from '@mui/material';
import { useAuth } from '../contexts/AuthContext';
import PortalLayout from '../components/layout/PortalLayout';
import { getHomePath, isPortalUser } from '../utils/auth';

export default function PortalRoute({ allowedType }) {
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

  if (!isPortalUser(user)) {
    return <Navigate to="/" replace />;
  }

  if (user.portalType !== allowedType) {
    return <Navigate to={getHomePath(user)} replace />;
  }

  return (
    <PortalLayout>
      <Outlet />
    </PortalLayout>
  );
}
