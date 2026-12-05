import api from '../api/axiosConfig';

export const authService = {
  login: async (username, password) => {
    const response = await api.post('/auth/login', { username, password });
    return response.data;
  },

  register: async (username, email, password) => {
    const response = await api.post('/auth/register', { username, email, password });
    return response.data;
  },

  forgotPassword: async (usernameOrEmail) => {
    const response = await api.post('/auth/forgot-password', { usernameOrEmail });
    return response.data;
  },
};

export default authService;
