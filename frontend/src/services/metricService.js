import api from '../api/axiosConfig';

export const metricService = {
  executeMetric: async (data) => {
    const response = await api.post('/metrics/execute', data);
    return response.data;
  },
};

export default metricService;
