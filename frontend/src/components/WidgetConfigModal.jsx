import { useState, useEffect } from 'react';
import { getDatasets } from '../services/datasetService';
import './WidgetConfigModal.css';

const CHART_TYPES = ['BAR', 'LINE', 'PIE', 'KPI', 'AREA', 'DOUGHNUT'];
const METRIC_TYPES = ['SUM', 'COUNT', 'AVG', 'MIN', 'MAX'];

const WidgetConfigModal = ({ onSubmit, onClose, initialData }) => {
  const [datasets, setDatasets] = useState([]);
  const [selectedDataset, setSelectedDataset] = useState(null);
  const [isCustomMode, setIsCustomMode] = useState(false);

  const [formData, setFormData] = useState({
    title: '',
    chartType: 'BAR',
    metricType: 'SUM',
    sourceTable: '',
    aggregateColumn: '',
    groupByColumn: '',
  });

  useEffect(() => {
    const fetchDatasets = async () => {
      try {
        const data = await getDatasets();
        setDatasets(data);
        const currentTable = initialData?.sourceTable;

        if (currentTable) {
          const found = data.find((d) => d.id === currentTable);
          if (found) {
            setSelectedDataset(found);
            setIsCustomMode(false);
          } else {
            setIsCustomMode(true);
          }
        } else if (data.length > 0) {
          setSelectedDataset(data[0]);
          setIsCustomMode(false);
          setFormData((prev) => ({
            ...prev,
            sourceTable: data[0].id,
            aggregateColumn: data[0].columns.find((c) => c.numeric)?.name || 'id',
            groupByColumn: data[0].columns.find((c) => c.categorical)?.name || '',
          }));
        } else {
          // No uploaded datasets yet
          setIsCustomMode(false);
          setFormData((prev) => ({
            ...prev,
            sourceTable: '',
            aggregateColumn: '',
            groupByColumn: '',
          }));
        }
      } catch (err) {
        console.error('Failed to load datasets:', err);
      }
    };
    fetchDatasets();
  }, [initialData]);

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

  const handleDatasetSelect = (e) => {
    const val = e.target.value;
    if (val === '__custom__') {
      setIsCustomMode(true);
      setSelectedDataset(null);
      setFormData((prev) => ({ ...prev, sourceTable: '' }));
      return;
    }
    setIsCustomMode(false);
    const ds = datasets.find((d) => d.id === val);
    setSelectedDataset(ds);

    const firstNumeric = ds?.columns.find((c) => c.numeric)?.name || 'id';
    const firstCategorical = ds?.columns.find((c) => c.categorical)?.name || '';

    setFormData((prev) => ({
      ...prev,
      sourceTable: val,
      aggregateColumn: prev.metricType === 'COUNT' ? (prev.aggregateColumn || 'id') : firstNumeric,
      groupByColumn: firstCategorical,
    }));
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    onSubmit(formData);
  };

  // Filter columns based on selected dataset
  const numericColumns = selectedDataset?.columns.filter((c) => c.numeric) || [];
  const categoricalColumns = selectedDataset?.columns.filter((c) => c.categorical) || [];
  const allColumns = selectedDataset?.columns || [];

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>{initialData ? 'Edit Visualization Widget' : 'Add Visualization Widget'}</h2>
          <button className="modal-close-btn" onClick={onClose}>&times;</button>
        </div>

        <form onSubmit={handleSubmit} className="modal-form">
          <div className="form-group">
            <label htmlFor="title">Widget Title</label>
            <input
              type="text"
              id="title"
              name="title"
              value={formData.title}
              onChange={handleChange}
              placeholder="e.g. Sales by Region, Inventory Status"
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
              <label htmlFor="metricType">Aggregation</label>
              <select id="metricType" name="metricType" value={formData.metricType} onChange={handleChange}>
                {METRIC_TYPES.map((type) => (
                  <option key={type} value={type}>{type} (Aggregate)</option>
                ))}
              </select>
            </div>
          </div>

          <div className="form-group">
            <div className="label-row">
              <label htmlFor="sourceDataset">Connected Dataset</label>
              <button
                type="button"
                className="btn-text-mode"
                onClick={() => setIsCustomMode(!isCustomMode)}
              >
                {isCustomMode ? 'Use Uploaded Datasets' : 'Manual / Custom Table'}
              </button>
            </div>

            {!isCustomMode ? (
              <select
                id="sourceDataset"
                value={formData.sourceTable}
                onChange={handleDatasetSelect}
                required
              >
                {datasets.length === 0 ? (
                  <option value="" disabled>No uploaded datasets yet</option>
                ) : (
                  datasets.map((ds) => (
                    <option key={ds.id} value={ds.id}>
                      {ds.name} ({ds.id}) &bull; {ds.rowCount} rows
                    </option>
                  ))
                )}
                <option value="__custom__">+ Custom Table / SQL Source...</option>
              </select>
            ) : (
              <input
                type="text"
                id="sourceTable"
                name="sourceTable"
                value={formData.sourceTable}
                onChange={handleChange}
                placeholder="Enter SQL table name, e.g. custom_sales"
                required
              />
            )}

            {datasets.length === 0 && !isCustomMode && (
              <p style={{ marginTop: '0.45rem', fontSize: '0.8rem', color: '#4f46e5' }}>
                💡 No datasets connected yet. Visit the <strong>Datasets</strong> page from the top navigation to connect your CSV file.
              </p>
            )}

            {selectedDataset && !isCustomMode && (
              <div className="dataset-hint">
                <span className="dataset-hint-desc">{selectedDataset.description}</span>
                <span className="dataset-hint-badge">{selectedDataset.rowCount} records</span>
              </div>
            )}
          </div>

          <div className="form-row">
            <div className="form-group">
              <label htmlFor="aggregateColumn">
                Measure (Y-Axis / Metric)
              </label>
              {!isCustomMode && selectedDataset ? (
                <select
                  id="aggregateColumn"
                  name="aggregateColumn"
                  value={formData.aggregateColumn}
                  onChange={handleChange}
                  required
                >
                  {(formData.metricType === 'COUNT' ? allColumns : numericColumns).map((col) => (
                    <option key={col.name} value={col.name}>
                      {col.label || col.name} {col.numeric ? '(Numeric Measure)' : '(Countable Field)'}
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  type="text"
                  id="aggregateColumn"
                  name="aggregateColumn"
                  value={formData.aggregateColumn}
                  onChange={handleChange}
                  placeholder="e.g. amount, id"
                  required
                />
              )}
            </div>

            <div className="form-group">
              <label htmlFor="groupByColumn">
                Dimension (X-Axis / Category)
              </label>
              {!isCustomMode && selectedDataset ? (
                <select
                  id="groupByColumn"
                  name="groupByColumn"
                  value={formData.groupByColumn}
                  onChange={handleChange}
                >
                  <option value="">(None - Single Total / KPI)</option>
                  {categoricalColumns.map((col) => (
                    <option key={col.name} value={col.name}>
                      {col.label || col.name}
                      {col.sampleValues?.length > 0 ? ` (${col.sampleValues.slice(0, 3).join(', ')})` : ''}
                    </option>
                  ))}
                  {numericColumns.map((col) => (
                    <option key={col.name} value={col.name}>
                      {col.label || col.name} (Value Bins)
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  type="text"
                  id="groupByColumn"
                  name="groupByColumn"
                  value={formData.groupByColumn}
                  onChange={handleChange}
                  placeholder="e.g. region, category (optional)"
                />
              )}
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
