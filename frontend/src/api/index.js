import api from './client';

export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  me: () => api.get('/auth/me'),
};

export const projectApi = {
  list: (statusId) => api.get('/projects', { params: statusId ? { statusId } : {} }),
  get: (id) => api.get(`/projects/${id}`),
  create: (data) => api.post('/projects', data),
  update: (id, data) => api.put(`/projects/${id}`, data),
  delete: (id) => api.delete(`/projects/${id}`),
};

export const projectStatusApi = {
  list: () => api.get('/project-statuses'),
  create: (data) => api.post('/project-statuses', data),
};

export const personApi = {
  list: () => api.get('/persons'),
  get: (id) => api.get(`/persons/${id}`),
  create: (data) => api.post('/persons', data),
  update: (id, data) => api.put(`/persons/${id}`, data),
  delete: (id) => api.delete(`/persons/${id}`),
};

export const participantApi = {
  list: (projectId) => api.get(`/projects/${projectId}/participants`),
  assign: (projectId, data) => api.post(`/projects/${projectId}/participants`, data),
  remove: (projectId, participantId) =>
    api.delete(`/projects/${projectId}/participants/${participantId}`),
  types: () => api.get('/participant-types'),
};

export const roleApi = {
  list: () => api.get('/roles'),
};

export const labourApi = {
  list: (activeOnly) => api.get('/labourers', { params: activeOnly ? { activeOnly: true } : {} }),
  get: (id) => api.get(`/labourers/${id}`),
  create: (data) => api.post('/labourers', data),
  update: (id, data) => api.put(`/labourers/${id}`, data),
  assign: (id, data) => api.post(`/labourers/${id}/assignments`, data),
  removeAssignment: (id, assignmentId) => api.delete(`/labourers/${id}/assignments/${assignmentId}`),
  attendance: (id) => api.get(`/labourers/${id}/attendance`),
  recordAttendance: (id, data) => api.post(`/labourers/${id}/attendance`, data),
  deleteAttendance: (id, attendanceId) => api.delete('/labourers/' + id + '/attendance/' + attendanceId),
  updateAttendance: (id, attendanceId, data) => api.put('/labourers/' + id + '/attendance/' + attendanceId, data),
  advances: (id) => api.get(`/labourers/${id}/advances`),
  recordAdvance: (id, data) => api.post(`/labourers/${id}/advances`, data),
  deleteAdvance: (id, advanceId) => api.delete('/labourers/' + id + '/advances/' + advanceId),
  updateAdvance: (id, advanceId, data) => api.put(`/labourers/${id}/advances/${advanceId}`, data),
  payments: (id) => api.get(`/labourers/${id}/payments`),
  recordPayment: (id, data) => api.post(`/labourers/${id}/payments`, data),
  hisabs: (id) => api.get('/labourers/' + id + '/hisabs'),
  previewHisab: (id, through) => api.get('/labourers/' + id + '/hisabs/preview', { params: { through } }),
  confirmHisab: (id, data) => api.post('/labourers/' + id + '/hisabs', data),
  hisabCorrections: (id) => api.get('/labourers/' + id + '/hisab-corrections'),
  recordHisabCorrection: (id, data) => api.post('/labourers/' + id + '/hisab-corrections', data),
  deleteHisabCorrection: (id, correctionId) => api.delete('/labourers/' + id + '/hisab-corrections/' + correctionId),
  settlement: (id, asOf) => api.get(`/labourers/${id}/settlement`, { params: { asOf } }),
};

export const quotationApi = {
  list: (projectId) => api.get(`/projects/${projectId}/quotations`),
  create: (projectId, data) => api.post(`/projects/${projectId}/quotations`, data),
  upload: (projectId, formData) =>
    api.post(`/projects/${projectId}/quotations/upload`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }),
  updateStatus: (projectId, id, status) =>
    api.put(`/projects/${projectId}/quotations/${id}/status`, { status }),
  revise: (projectId, id) => api.post(`/projects/${projectId}/quotations/${id}/revise`),
};

export const variationApi = {
  list: (projectId) => api.get(`/projects/${projectId}/variations`),
  create: (projectId, data) => api.post(`/projects/${projectId}/variations`, data),
};

export const billApi = {
  list: (projectId) => api.get(`/projects/${projectId}/bills`),
  create: (projectId, data) => api.post(`/projects/${projectId}/bills`, data),
  upload: (projectId, formData) =>
    api.post(`/projects/${projectId}/bills/upload`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }),
};

export const projectPaymentApi = {
  list: (projectId) => api.get(`/projects/${projectId}/payments`),
  create: (projectId, data) => api.post(`/projects/${projectId}/payments`, data),
};

export const financialApi = {
  summary: (projectId) => api.get(`/projects/${projectId}/financial-summary`),
};

export const expenseApi = {
  list: (projectId) => api.get(`/projects/${projectId}/expenses`),
  create: (projectId, data) => api.post(`/projects/${projectId}/expenses`, data),
};

export const materialApi = {
  list: (projectId) => api.get(`/projects/${projectId}/materials`),
  create: (projectId, data) => api.post(`/projects/${projectId}/materials`, data),
};

export const progressApi = {
  list: (projectId) => api.get(`/projects/${projectId}/progress`),
  latest: (projectId) => api.get(`/projects/${projectId}/progress/latest`),
  create: (projectId, data) => api.post(`/projects/${projectId}/progress`, data),
};

export const documentApi = {
  list: (projectId) => api.get(`/projects/${projectId}/documents`),
  create: (projectId, data) => api.post(`/projects/${projectId}/documents`, data),
  upload: (projectId, formData) =>
    api.post(`/projects/${projectId}/documents/upload`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }),
};

export const timelineApi = {
  project: (projectId) => api.get(`/projects/${projectId}/timeline`),
  recent: () => api.get('/timeline'),
};

export const dashboardApi = {
  summary: () => api.get('/dashboard/summary'),
};

export const reportApi = {
  projectProfitability: () => api.get('/reports/project-profitability'),
  labourBalances: () => api.get('/reports/labour-balances'),
  siteAttendance: (month) => api.get('/reports/site-attendance', { params: { month } }),
};

export const portalAccessApi = {
  getLabour: (id) => api.get(`/labourers/${id}/portal-access`),
  createLabour: (id, data) => api.post(`/labourers/${id}/portal-access`, data),
  revokeLabour: (id) => api.delete(`/labourers/${id}/portal-access`),
  getPerson: (id) => api.get(`/persons/${id}/portal-access`),
  createPerson: (id, data) => api.post(`/persons/${id}/portal-access`, data),
  revokePerson: (id) => api.delete(`/persons/${id}/portal-access`),
};

export const labourPortalApi = {
  dashboard: () => api.get('/portal/labour/dashboard'),
  assignments: () => api.get('/portal/labour/assignments'),
  attendance: () => api.get('/portal/labour/attendance'),
  advances: () => api.get('/portal/labour/advances'),
  payments: () => api.get('/portal/labour/payments'),
  settlement: () => api.get('/portal/labour/settlement'),
};

export const clientPortalApi = {
  projects: () => api.get('/portal/client/projects'),
  project: (id) => api.get(`/portal/client/projects/${id}`),
  bills: (id) => api.get(`/portal/client/projects/${id}/bills`),
  payments: (id) => api.get(`/portal/client/projects/${id}/payments`),
  progress: (id) => api.get(`/portal/client/projects/${id}/progress`),
  documents: (id) => api.get(`/portal/client/projects/${id}/documents`),
};

export const engineerPortalApi = {
  projects: () => api.get('/portal/engineer/projects'),
  project: (id) => api.get(`/portal/engineer/projects/${id}`),
  quotations: (id) => api.get(`/portal/engineer/projects/${id}/quotations`),
  variations: (id) => api.get(`/portal/engineer/projects/${id}/variations`),
  progress: (id) => api.get(`/portal/engineer/projects/${id}/progress`),
  documents: (id) => api.get(`/portal/engineer/projects/${id}/documents`),
};
