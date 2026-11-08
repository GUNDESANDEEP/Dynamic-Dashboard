import api from '../api/axiosConfig';

export const widgetService = {
  getWidgetsByDashboard: async (dashboardId) => {
    const response = await api.get(`/widgets/dashboard/${dashboardId}`);
    return response.data;
  },

  addWidget: async (dashboardId, data) => {
    const response = await api.post(`/widgets/dashboard/${dashboardId}`, data);
    return response.data;
  },

  updateWidget: async (id, data) => {
    const response = await api.put(`/widgets/${id}`, data);
    return response.data;
  },

  deleteWidget: async (id) => {
    const response = await api.delete(`/widgets/${id}`);
    return response.data;
  },
};

export default widgetService;
