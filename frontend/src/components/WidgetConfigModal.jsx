import { useState, useEffect } from 'react';
import './WidgetConfigModal.css';

const CHART_TYPES = ['BAR', 'LINE', 'PIE', 'KPI', 'AREA', 'DOUGHNUT'];
const METRIC_TYPES = ['SUM', 'COUNT', 'AVG', 'MIN', 'MAX'];

const WidgetConfigModal = ({ onSubmit, onClose, initialData }) => {
  const [formData, setFormData] = useState({
    title: '',
    chartType: 'BAR',
    metricType: 'SUM',
    sourceTable: '',
    aggregateColumn: '',
    groupByColumn: '',
  });

  useEffect(() => {
    if (initialData) {
      setFormData({
        title: initialData.title || '',
        chartType: initialData.chartType || 'BAR',
        metricType: initialData.metricType || 'SUM',
        sourceTable: initialData.sourceTable || '',
        aggregateColumn: initialData.aggregateColumn || '',
        groupByColumn: initialData.groupByColumn || '',
      });
    }
  }, [initialData]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    onSubmit(formData);
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>{initialData ? 'Edit Widget' : 'Add Widget'}</h2>
          <button className="modal-close-btn" onClick={onClose}>&times;</button>
        </div>

        <form onSubmit={handleSubmit} className="modal-form">
          <div className="form-group">
            <label htmlFor="title">Title</label>
            <input
              type="text"
              id="title"
              name="title"
              value={formData.title}
              onChange={handleChange}
              placeholder="Widget title"
              required
            />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label htmlFor="chartType">Chart Type</label>
              <select id="chartType" name="chartType" value={formData.chartType} onChange={handleChange}>
                {CHART_TYPES.map((type) => (
                  <option key={type} value={type}>{type}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="metricType">Metric Type</label>
              <select id="metricType" name="metricType" value={formData.metricType} onChange={handleChange}>
                {METRIC_TYPES.map((type) => (
                  <option key={type} value={type}>{type}</option>
                ))}
              </select>
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="sourceTable">Source Table</label>
            <input
              type="text"
              id="sourceTable"
              name="sourceTable"
              value={formData.sourceTable}
              onChange={handleChange}
              placeholder="e.g., sales_data"
              required
            />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label htmlFor="aggregateColumn">Aggregate Column</label>
              <input
                type="text"
                id="aggregateColumn"
                name="aggregateColumn"
                value={formData.aggregateColumn}
                onChange={handleChange}
                placeholder="e.g., amount"
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="groupByColumn">Group By Column</label>
              <input
                type="text"
                id="groupByColumn"
                name="groupByColumn"
                value={formData.groupByColumn}
                onChange={handleChange}
                placeholder="e.g., category"
              />
            </div>
          </div>

          <div className="modal-actions">
            <button type="button" className="btn-cancel" onClick={onClose}>
              Cancel
            </button>
            <button type="submit" className="btn-submit">
              {initialData ? 'Update Widget' : 'Add Widget'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default WidgetConfigModal;
