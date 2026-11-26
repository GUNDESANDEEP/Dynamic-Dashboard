import { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import dashboardService from '../services/dashboardService';
import widgetService from '../services/widgetService';
import metricService from '../services/metricService';
import exportService from '../services/exportService';
import DashboardGrid from '../components/DashboardGrid';
import WidgetConfigModal from '../components/WidgetConfigModal';
import { toast } from 'react-toastify';
import {
  FiArrowLeft, FiPlus, FiDownload, FiEdit2, FiTrash2, FiRefreshCw,
} from 'react-icons/fi';
import './DashboardViewPage.css';

const DashboardViewPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [dashboard, setDashboard] = useState(null);
  const [widgets, setWidgets] = useState([]);
  const [metricData, setMetricData] = useState(new Map());
  const [loading, setLoading] = useState(true);
  const [showWidgetModal, setShowWidgetModal] = useState(false);
  const [editingWidget, setEditingWidget] = useState(null);
  const [showEditDashboard, setShowEditDashboard] = useState(false);
  const [editForm, setEditForm] = useState({ title: '', description: '' });
  const [exporting, setExporting] = useState(false);

  const fetchDashboard = useCallback(async () => {
    try {
      const data = await dashboardService.getDashboardById(id);
      setDashboard(data);
      setEditForm({ title: data.title || '', description: data.description || '' });
    } catch (error) {
      toast.error('Failed to load dashboard');
      console.error(error);
    }
  }, [id]);

  const fetchWidgets = useCallback(async () => {
    try {
      const data = await widgetService.getWidgetsByDashboard(id);
      const widgetList = Array.isArray(data) ? data : [];
      setWidgets(widgetList);
      return widgetList;
    } catch (error) {
      toast.error('Failed to load widgets');
      console.error(error);
      return [];
    }
  }, [id]);

  const fetchMetricData = useCallback(async (widgetList) => {
    const newMetricData = new Map();
    const promises = widgetList.map(async (widget) => {
      try {
        const result = await metricService.executeMetric({
          metricType: widget.metricType,
          sourceTable: widget.sourceTable,
          aggregateColumn: widget.aggregateColumn,
          groupByColumn: widget.groupByColumn,
        });
        // Transform MetricResponse {labels[], values[], metricType} into chart-ready format
        const labels = result.labels || [];
        const values = result.values || [];
        const chartData = labels.map((label, idx) => ({
          label,
          value: values[idx] || 0,
          [widget.groupByColumn || 'label']: label,
          [widget.aggregateColumn || 'value']: values[idx] || 0,
        }));
        newMetricData.set(widget.id, {
          data: chartData,
          results: chartData,
          value: values.length === 1 ? values[0] : null,
          metricType: result.metricType,
        });
      } catch (error) {
        console.error(`Failed to fetch metric for widget ${widget.id}:`, error);
        newMetricData.set(widget.id, { data: [], error: true });
      }
    });

    await Promise.all(promises);
    setMetricData(new Map(newMetricData));
  }, []);

  const loadAll = useCallback(async () => {
    setLoading(true);
    await fetchDashboard();
    const widgetList = await fetchWidgets();
    if (widgetList.length > 0) {
      await fetchMetricData(widgetList);
    }
    setLoading(false);
  }, [fetchDashboard, fetchWidgets, fetchMetricData]);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleAddWidget = async (formData) => {
    try {
      await widgetService.addWidget(id, formData);
      toast.success('Widget added successfully!');
      setShowWidgetModal(false);
      const widgetList = await fetchWidgets();
      await fetchMetricData(widgetList);
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to add widget';
      toast.error(message);
    }
  };

  const handleDeleteWidget = async (widgetId) => {
    if (!window.confirm('Are you sure you want to delete this widget?')) return;

    try {
      setWidgets((prev) => prev.filter((w) => w.id !== widgetId));
      await widgetService.deleteWidget(widgetId);
      toast.success('Widget deleted successfully');
      const widgetList = await fetchWidgets();
      await fetchMetricData(widgetList);
    } catch (error) {
      toast.error('Failed to delete widget: ' + (error.response?.data?.message || error.message));
      fetchWidgets();
    }
  };

  const handleLayoutChange = async (layout) => {
    const updatePromises = layout.map((item) => {
      const widget = widgets.find((w) => String(w.id) === item.i);
      if (widget) {
        return widgetService.updateWidget(widget.id, {
          ...widget,
          posX: item.x,
          posY: item.y,
          width: item.w,
          height: item.h,
        });
      }
      return Promise.resolve();
    });

    try {
      await Promise.all(updatePromises);
    } catch (error) {
      console.error('Failed to save layout:', error);
    }
  };

  const handleEditDashboard = async (e) => {
    e.preventDefault();
    try {
      await dashboardService.updateDashboard(id, editForm);
      toast.success('Dashboard updated');
      setShowEditDashboard(false);
      fetchDashboard();
    } catch (error) {
      toast.error('Failed to update dashboard');
    }
  };

  const handleDeleteDashboard = async () => {
    if (!window.confirm('Are you sure you want to delete this entire dashboard?')) return;

    try {
      await dashboardService.deleteDashboard(id);
      toast.success('Dashboard deleted');
      navigate(-1);
    } catch (error) {
      toast.error('Failed to delete dashboard');
    }
  };

  const handleExportCsv = async () => {
    if (widgets.length === 0) { toast.warning('No widgets to export'); return; }
    setExporting(true);
    try {
      const w = widgets[0];
      await exportService.exportCsv({
        sourceTable: w.sourceTable,
        metricType: w.metricType,
        aggregateColumn: w.aggregateColumn,
        groupByColumn: w.groupByColumn,
        filters: {},
      });
      toast.success('CSV exported successfully!');
    } catch (error) {
      toast.error('Failed to export CSV');
    } finally {
      setExporting(false);
    }
  };

  const handleExportExcel = async () => {
    if (widgets.length === 0) { toast.warning('No widgets to export'); return; }
    setExporting(true);
    try {
      const w = widgets[0];
      await exportService.exportExcel({
        sourceTable: w.sourceTable,
        metricType: w.metricType,
        aggregateColumn: w.aggregateColumn,
        groupByColumn: w.groupByColumn,
        filters: {},
      });
      toast.success('Excel exported successfully!');
    } catch (error) {
      toast.error('Failed to export Excel');
    } finally {
      setExporting(false);
    }
  };

  const handleRefresh = () => {
    loadAll();
    toast.info('Refreshing dashboard...');
  };

  if (loading) {
    return (
      <div className="dashboard-view-page">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>Loading dashboard...</p>
        </div>
      </div>
    );
  }

  if (!dashboard) {
    return (
      <div className="dashboard-view-page">
        <div className="error-container">
          <h2>Dashboard not found</h2>
          <button className="back-btn" onClick={() => navigate(-1)}>
            <FiArrowLeft /> Go Back
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="dashboard-view-page">
      <div className="dashboard-toolbar">
        <button className="back-btn" onClick={() => navigate(-1)}>
          <FiArrowLeft /> Back
        </button>

        <div className="toolbar-actions">
          <button className="toolbar-btn" onClick={handleRefresh} title="Refresh">
            <FiRefreshCw />
          </button>
          <button className="toolbar-btn" onClick={() => setShowWidgetModal(true)} title="Add Widget">
            <FiPlus /> Add Widget
          </button>
          <button className="toolbar-btn" onClick={handleExportCsv} disabled={exporting} title="Export CSV">
            <FiDownload /> CSV
          </button>
          <button className="toolbar-btn" onClick={handleExportExcel} disabled={exporting} title="Export Excel">
            <FiDownload /> Excel
          </button>
          <button className="toolbar-btn" onClick={() => setShowEditDashboard(true)} title="Edit Dashboard">
            <FiEdit2 />
          </button>
          <button className="toolbar-btn toolbar-btn-danger" onClick={handleDeleteDashboard} title="Delete Dashboard">
            <FiTrash2 />
          </button>
        </div>
      </div>

      <div className="dashboard-info">
        <h1>{dashboard.title}</h1>
        {dashboard.description && <p className="dashboard-desc">{dashboard.description}</p>}
      </div>

      {showEditDashboard && (
        <div className="edit-dashboard-form">
          <h3>Edit Dashboard</h3>
          <form onSubmit={handleEditDashboard}>
            <div className="form-group">
              <label>Title</label>
              <input
                type="text"
                value={editForm.title}
                onChange={(e) => setEditForm({ ...editForm, title: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Description</label>
              <textarea
                value={editForm.description}
                onChange={(e) => setEditForm({ ...editForm, description: e.target.value })}
                rows={3}
              />
            </div>
            <div className="form-actions">
              <button type="button" className="btn-cancel" onClick={() => setShowEditDashboard(false)}>
                Cancel
              </button>
              <button type="submit" className="btn-submit">Save</button>
            </div>
          </form>
        </div>
      )}

      <DashboardGrid
        widgets={widgets}
        metricData={metricData}
        onLayoutChange={handleLayoutChange}
        onAddWidget={() => setShowWidgetModal(true)}
        onDeleteWidget={handleDeleteWidget}
      />

      {showWidgetModal && (
        <WidgetConfigModal
          onSubmit={handleAddWidget}
          onClose={() => {
            setShowWidgetModal(false);
            setEditingWidget(null);
          }}
          initialData={editingWidget}
        />
      )}
    </div>
  );
};

export default DashboardViewPage;
