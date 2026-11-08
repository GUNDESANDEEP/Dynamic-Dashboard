import api from '../api/axiosConfig';

export const dashboardService = {
  getDashboardsByWorkspace: async (workspaceId) => {
    const response = await api.get(`/dashboards/workspace/${workspaceId}`);
    return response.data;
  },

  getDashboardById: async (id) => {
    const response = await api.get(`/dashboards/${id}`);
    return response.data;
  },

  createDashboard: async (data) => {
    const response = await api.post('/dashboards', data);
    return response.data;
  },

  updateDashboard: async (id, data) => {
    const response = await api.put(`/dashboards/${id}`, data);
    return response.data;
  },

  deleteDashboard: async (id) => {
    const response = await api.delete(`/dashboards/${id}`);
    return response.data;
  },
};

export default dashboardService;
