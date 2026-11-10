import api from '../api/axiosConfig';

export const getDatasets = async () => {
  const response = await api.get('/datasets');
  return response.data;
};

export const getDatasetPreview = async (id, limit = 10) => {
  const response = await api.get(`/datasets/${id}/preview`, {
    params: { limit },
  });
  return response.data;
};

export const uploadDataset = async (formData) => {
  const response = await api.post('/datasets/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
  return response.data;
};

export const deleteDataset = async (id) => {
  const response = await api.delete(`/datasets/${id}`);
  return response.data;
};

