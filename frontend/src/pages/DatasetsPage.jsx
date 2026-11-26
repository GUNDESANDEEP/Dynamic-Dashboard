import { useState, useEffect } from 'react';
import { getDatasets, getDatasetPreview, uploadDataset, deleteDataset } from '../services/datasetService';
import { toast } from 'react-toastify';
import {
  FiDatabase,
  FiUploadCloud,
  FiEye,
  FiTrash2,
  FiX,
  FiRefreshCw,
  FiFileText
} from 'react-icons/fi';
import './DatasetsPage.css';

const DatasetsPage = () => {
  const [datasets, setDatasets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [previewData, setPreviewData] = useState(null);
  const [uploadModalOpen, setUploadModalOpen] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [csvFile, setCsvFile] = useState(null);
  const [customName, setCustomName] = useState('');

  const fetchDatasets = async () => {
    try {
      setLoading(true);
      const data = await getDatasets();
      setDatasets(data);
    } catch (err) {
      toast.error('Failed to load datasets: ' + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDatasets();
  }, []);

  const handlePreview = async (datasetId) => {
    try {
      const data = await getDatasetPreview(datasetId, 10);
      setPreviewData(data);
    } catch (err) {
      toast.error('Failed to load preview: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleDeleteDataset = async (datasetId, datasetName) => {
    if (!window.confirm(`Are you sure you want to delete dataset "${datasetName}"? This will permanently remove the data.`)) {
      return;
    }
    try {
      await deleteDataset(datasetId);
      toast.success(`Dataset "${datasetName}" deleted successfully`);
      fetchDatasets();
    } catch (err) {
      toast.error('Failed to delete dataset: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleUploadSubmit = async (e) => {
    e.preventDefault();
    if (!csvFile) {
      toast.error('Please select a CSV file');
      return;
    }

    try {
      setUploading(true);
      const formData = new FormData();
      formData.append('file', csvFile);
      if (customName.trim()) {
        formData.append('name', customName.trim());
      }

      const created = await uploadDataset(formData);
      toast.success(`Dataset "${created.name}" connected successfully!`);
      setUploadModalOpen(false);
      setCsvFile(null);
      setCustomName('');
      fetchDatasets();
    } catch (err) {
      toast.error('Upload failed: ' + (err.response?.data?.message || err.message));
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="datasets-page">
      <div className="datasets-header">
        <div>
          <h1>Connected Datasets</h1>
          <p>Upload and manage datasets for your dashboards. Uploaded datasets stay connected until you delete them.</p>
        </div>
        <div className="header-actions">
          <button className="btn-secondary" onClick={fetchDatasets} title="Refresh Datasets">
            <FiRefreshCw /> Refresh
          </button>
          <button className="btn-primary" onClick={() => setUploadModalOpen(true)}>
            <FiUploadCloud /> Connect CSV Dataset
          </button>
        </div>
      </div>

      {loading ? (
        <div className="datasets-loading">
          <div className="spinner"></div>
          <p>Loading your datasets...</p>
        </div>
      ) : datasets.length === 0 ? (
        <div className="datasets-empty-state">
          <div className="empty-icon-wrap">
            <FiDatabase className="empty-icon" />
          </div>
          <h3>No Connected Datasets</h3>
          <p>You haven't connected any datasets yet. Click "Connect CSV Dataset" to upload your CSV file and start building charts.</p>
          <button className="btn-primary" onClick={() => setUploadModalOpen(true)}>
            <FiUploadCloud /> Connect CSV Dataset
          </button>
        </div>
      ) : (
        <div className="datasets-grid">
          {datasets.map((ds) => (
            <div key={ds.id} className="dataset-card">
              <div className="card-top">
                <div className="icon-wrapper">
                  <FiDatabase />
                </div>
                <div className="title-area">
                  <h3>{ds.name}</h3>
                  <code className="table-id">{ds.id}</code>
                </div>
                <div className="badge-count">
                  {ds.rowCount} rows
                </div>
                <button
                  className="btn-delete-dataset"
                  onClick={() => handleDeleteDataset(ds.id, ds.name)}
                  title="Delete this dataset"
                >
                  <FiTrash2 />
                </button>
              </div>

              <p className="dataset-description">{ds.description}</p>

              <div className="columns-summary">
                <div className="columns-header">
                  <span>Columns ({ds.columns.length})</span>
                  <button className="btn-preview-link" onClick={() => handlePreview(ds.id)}>
                    <FiEye /> Preview Data
                  </button>
                </div>
                <div className="columns-tags">
                  {ds.columns.map((col) => (
                    <span
                      key={col.name}
                      className={`col-tag ${col.numeric ? 'tag-measure' : 'tag-dimension'}`}
                      title={`${col.label || col.name} (${col.type}) - ${col.numeric ? 'Numeric Measure' : 'Categorical Dimension'}`}
                    >
                      {col.numeric ? '#' : 'Aa'} {col.label || col.name}
                    </span>
                  ))}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Data Preview Modal */}
      {previewData && (
        <div className="modal-overlay" onClick={() => setPreviewData(null)}>
          <div className="modal-content preview-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div>
                <h2>{previewData.name} — Data Preview</h2>
                <p className="preview-subtitle">Showing first {previewData.rows?.length || 0} sample rows</p>
              </div>
              <button className="modal-close-btn" onClick={() => setPreviewData(null)}>
                <FiX />
              </button>
            </div>

            <div className="preview-table-container">
              {previewData.rows && previewData.rows.length > 0 ? (
                <table className="preview-table">
                  <thead>
                    <tr>
                      {Object.keys(previewData.rows[0]).map((key) => (
                        <th key={key}>{key}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {previewData.rows.map((row, idx) => (
                      <tr key={idx}>
                        {Object.values(row).map((val, cellIdx) => (
                          <td key={cellIdx}>{val !== null ? String(val) : 'null'}</td>
                        ))}
                      </tr>
                    ))}
                  </tbody>
                </table>
              ) : (
                <p className="no-data-msg">No data rows found in this dataset.</p>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Upload CSV Modal */}
      {uploadModalOpen && (
        <div className="modal-overlay" onClick={() => setUploadModalOpen(false)}>
          <div className="modal-content upload-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Connect New CSV Dataset</h2>
              <button className="modal-close-btn" onClick={() => setUploadModalOpen(false)}>
                <FiX />
              </button>
            </div>

            <form onSubmit={handleUploadSubmit} className="upload-form">
              <div className="form-group">
                <label htmlFor="csvName">Dataset Name (Optional)</label>
                <input
                  type="text"
                  id="csvName"
                  placeholder="e.g. Regional Sales 2026, Inventory Tracker"
                  value={customName}
                  onChange={(e) => setCustomName(e.target.value)}
                />
              </div>

              <div className="form-group">
                <label>Select CSV File</label>
                <div className="file-drop-area">
                  <input
                    type="file"
                    id="csvFile"
                    accept=".csv"
                    onChange={(e) => setCsvFile(e.target.files[0])}
                    required
                  />
                  <FiFileText className="upload-icon" />
                  <p>{csvFile ? `${csvFile.name} (${(csvFile.size / (1024 * 1024)).toFixed(1)} MB)` : 'Choose a .csv file from your computer'}</p>
                  <span className="file-hint">Comma-separated values with headers in row 1</span>
                </div>
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn-cancel"
                  onClick={() => setUploadModalOpen(false)}
                  disabled={uploading}
                >
                  Cancel
                </button>
                <button type="submit" className="btn-submit" disabled={uploading}>
                  {uploading ? 'Processing & Importing (please wait)...' : 'Connect Dataset'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default DatasetsPage;
