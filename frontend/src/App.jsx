import { Navigate, Routes, Route } from 'react-router-dom';
import ContractorRoute from './routes/ContractorRoute';
import PortalRoute from './routes/PortalRoute';
import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import DashboardPage from './pages/dashboard/DashboardPage';
import ProjectsPage from './pages/projects/ProjectsPage';
import ProjectDetailPage from './pages/projects/ProjectDetailPage';
import ProjectFormPage from './pages/projects/ProjectFormPage';
import PersonsPage from './pages/participants/PersonsPage';
import PersonFormPage from './pages/participants/PersonFormPage';
import LabourersPage from './pages/labour/LabourersPage';
import DailyRegisterPage from './pages/labour/DailyRegisterPage';
import LabourerFormPage from './pages/labour/LabourerFormPage';
import LabourerDetailPage from './pages/labour/LabourerDetailPage';
import ReportsPage from './pages/reports/ReportsPage';
import LabourPortalPage from './pages/portal/LabourPortalPage';
import ClientPortalPage from './pages/portal/ClientPortalPage';
import ClientProjectPage from './pages/portal/ClientProjectPage';
import EngineerPortalPage from './pages/portal/EngineerPortalPage';
import EngineerProjectPage from './pages/portal/EngineerProjectPage';

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={import.meta.env.VITE_REGISTRATION_ENABLED === 'false'
        ? <Navigate to="/login" replace />
        : <RegisterPage />} />

      <Route element={<ContractorRoute />}>
        <Route path="/" element={<DashboardPage />} />
        <Route path="/projects" element={<ProjectsPage />} />
        <Route path="/projects/new" element={<ProjectFormPage />} />
        <Route path="/projects/:id" element={<ProjectDetailPage />} />
        <Route path="/projects/:id/edit" element={<ProjectFormPage />} />
        <Route path="/persons" element={<PersonsPage />} />
        <Route path="/persons/new" element={<PersonFormPage />} />
        <Route path="/persons/:id/edit" element={<PersonFormPage />} />
        <Route path="/labourers" element={<LabourersPage />} />
        <Route path="/daily-register" element={<DailyRegisterPage />} />
        <Route path="/labourers/new" element={<LabourerFormPage />} />
        <Route path="/labourers/:id" element={<LabourerDetailPage />} />
        <Route path="/labourers/:id/edit" element={<LabourerFormPage />} />
        <Route path="/reports" element={<ReportsPage />} />
      </Route>

      <Route element={<PortalRoute allowedType="LABOUR" />}>
        <Route path="/portal/labour" element={<LabourPortalPage />} />
      </Route>
      <Route element={<PortalRoute allowedType="CLIENT" />}>
        <Route path="/portal/client" element={<ClientPortalPage />} />
        <Route path="/portal/client/projects/:projectId" element={<ClientProjectPage />} />
      </Route>
      <Route element={<PortalRoute allowedType="ENGINEER" />}>
        <Route path="/portal/engineer" element={<EngineerPortalPage />} />
        <Route path="/portal/engineer/projects/:projectId" element={<EngineerProjectPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
