import api from '../api/axiosConfig';

const downloadBlob = (blob, filename) => {
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', filename);
  document.body.appendChild(link);
  link.click();
  link.parentNode.removeChild(link);
  window.URL.revokeObjectURL(url);
};

export const exportService = {
  exportCsv: async (data) => {
    const response = await api.post('/export/csv', data, {
      responseType: 'blob',
    });
    downloadBlob(response.data, 'export.csv');
    return response.data;
  },

  exportExcel: async (data) => {
    const response = await api.post('/export/excel', data, {
      responseType: 'blob',
    });
    downloadBlob(response.data, 'export.xlsx');
    return response.data;
  },
};

export default exportService;
