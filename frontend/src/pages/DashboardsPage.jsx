import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import dashboardService from '../services/dashboardService';
import workspaceService from '../services/workspaceService';
import { toast } from 'react-toastify';
import { FiPlus, FiTrash2, FiLayout, FiCalendar, FiLayers, FiArrowLeft } from 'react-icons/fi';
import './DashboardsPage.css';

const DashboardsPage = () => {
  const { workspaceId } = useParams();
  const navigate = useNavigate();
  const [workspace, setWorkspace] = useState(null);
  const [dashboards, setDashboards] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [newDashboard, setNewDashboard] = useState({ title: '', description: '' });
  const [creating, setCreating] = useState(false);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [workspaceData, dashboardData] = await Promise.all([
        workspaceService.getWorkspaceById(workspaceId),
        dashboardService.getDashboardsByWorkspace(workspaceId),
      ]);
      setWorkspace(workspaceData);
      setDashboards(Array.isArray(dashboardData) ? dashboardData : []);
    } catch (error) {
      toast.error('Failed to load dashboards');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [workspaceId]);

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!newDashboard.title.trim()) {
      toast.error('Dashboard title is required');
      return;
    }

    setCreating(true);
    try {
      await dashboardService.createDashboard({
        ...newDashboard,
        workspaceId: parseInt(workspaceId),
      });
      toast.success('Dashboard created successfully!');
      setNewDashboard({ title: '', description: '' });
      setShowCreateForm(false);
      fetchData();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to create dashboard';
      toast.error(message);
    } finally {
      setCreating(false);
    }
  };

  const handleDelete = async (id, e) => {
    e.stopPropagation();
    if (!window.confirm('Are you sure you want to delete this dashboard?')) {
      return;
    }

    try {
      await dashboardService.deleteDashboard(id);
      toast.success('Dashboard deleted');
      fetchData();
    } catch (error) {
      toast.error('Failed to delete dashboard');
    }
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return '';
    return new Date(dateStr).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  };

  if (loading) {
    return (
      <div className="dashboards-page">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>Loading dashboards...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="dashboards-page">
      <button className="back-btn" onClick={() => navigate('/workspaces')}>
        <FiArrowLeft /> Back to Workspaces
      </button>

      <div className="dashboards-header">
        <div>
          <h1>{workspace?.name || 'Workspace'}</h1>
          <p className="dashboards-subtitle">
            {workspace?.description || 'Manage dashboards in this workspace'}
          </p>
        </div>
        <button className="create-btn" onClick={() => setShowCreateForm(true)}>
          <FiPlus />
          <span>New Dashboard</span>
        </button>
      </div>

      {showCreateForm && (
        <div className="create-form-card">
          <h3>Create New Dashboard</h3>
          <form onSubmit={handleCreate} className="create-form">
            <div className="form-group">
              <label>Title</label>
              <input
                type="text"
                placeholder="Dashboard title"
                value={newDashboard.title}
                onChange={(e) => setNewDashboard({ ...newDashboard, title: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Description</label>
              <textarea
                placeholder="Optional description"
                value={newDashboard.description}
                onChange={(e) => setNewDashboard({ ...newDashboard, description: e.target.value })}
                rows={3}
              />
            </div>
            <div className="create-form-actions">
              <button
                type="button"
                className="btn-cancel"
                onClick={() => {
                  setShowCreateForm(false);
                  setNewDashboard({ title: '', description: '' });
                }}
              >
                Cancel
              </button>
              <button type="submit" className="btn-submit" disabled={creating}>
                {creating ? 'Creating...' : 'Create'}
              </button>
            </div>
          </form>
        </div>
      )}

      {dashboards.length === 0 ? (
        <div className="empty-state">
          <FiLayout className="empty-icon" />
          <h3>No dashboards yet</h3>
          <p>Create your first dashboard to start visualizing data</p>
        </div>
      ) : (
        <div className="dashboards-grid">
          {dashboards.map((dashboard) => (
            <div
              key={dashboard.id}
              className="dashboard-card"
              onClick={() => navigate(`/dashboard/${dashboard.id}`)}
            >
              <div className="dashboard-card-header">
                <div className="dashboard-icon">
                  <FiLayout />
                </div>
                <button
                  className="delete-btn"
                  onClick={(e) => handleDelete(dashboard.id, e)}
                  title="Delete dashboard"
                >
                  <FiTrash2 />
                </button>
              </div>
              <h3 className="dashboard-name">{dashboard.title}</h3>
              {dashboard.description && (
                <p className="dashboard-description">{dashboard.description}</p>
              )}
              <div className="dashboard-meta">
                {dashboard.widgetCount !== undefined && (
                  <span className="dashboard-meta-item">
                    <FiLayers /> {dashboard.widgetCount} widgets
                  </span>
                )}
                {dashboard.createdAt && (
                  <span className="dashboard-meta-item">
                    <FiCalendar /> {formatDate(dashboard.createdAt)}
                  </span>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default DashboardsPage;
