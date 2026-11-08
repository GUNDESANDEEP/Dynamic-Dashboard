import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import workspaceService from '../services/workspaceService';
import { toast } from 'react-toastify';
import { FiPlus, FiTrash2, FiFolder, FiUsers, FiCalendar } from 'react-icons/fi';
import './WorkspacesPage.css';

const WorkspacesPage = () => {
  const [workspaces, setWorkspaces] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [newWorkspace, setNewWorkspace] = useState({ name: '', description: '' });
  const [creating, setCreating] = useState(false);
  const navigate = useNavigate();

  const fetchWorkspaces = async () => {
    try {
      setLoading(true);
      const data = await workspaceService.getWorkspaces();
      setWorkspaces(Array.isArray(data) ? data : []);
    } catch (error) {
      toast.error('Failed to load workspaces');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchWorkspaces();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!newWorkspace.name.trim()) {
      toast.error('Workspace name is required');
      return;
    }

    setCreating(true);
    try {
      await workspaceService.createWorkspace(newWorkspace);
      toast.success('Workspace created successfully!');
      setNewWorkspace({ name: '', description: '' });
      setShowCreateForm(false);
      fetchWorkspaces();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to create workspace';
      toast.error(message);
    } finally {
      setCreating(false);
    }
  };

  const handleDelete = async (id, e) => {
    e.stopPropagation();
    if (!window.confirm('Are you sure you want to delete this workspace? This action cannot be undone.')) {
      return;
    }

    try {
      await workspaceService.deleteWorkspace(id);
      toast.success('Workspace deleted');
      fetchWorkspaces();
    } catch (error) {
      toast.error('Failed to delete workspace');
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
      <div className="workspaces-page">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>Loading workspaces...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="workspaces-page">
      <div className="workspaces-header">
        <div>
          <h1>Workspaces</h1>
          <p className="workspaces-subtitle">Manage your data workspaces</p>
        </div>
        <button className="create-btn" onClick={() => setShowCreateForm(true)}>
          <FiPlus />
          <span>New Workspace</span>
        </button>
      </div>

      {showCreateForm && (
        <div className="create-form-card">
          <h3>Create New Workspace</h3>
          <form onSubmit={handleCreate} className="create-form">
            <div className="form-group">
              <label>Name</label>
              <input
                type="text"
                placeholder="Workspace name"
                value={newWorkspace.name}
                onChange={(e) => setNewWorkspace({ ...newWorkspace, name: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Description</label>
              <textarea
                placeholder="Optional description"
                value={newWorkspace.description}
                onChange={(e) => setNewWorkspace({ ...newWorkspace, description: e.target.value })}
                rows={3}
              />
            </div>
            <div className="create-form-actions">
              <button
                type="button"
                className="btn-cancel"
                onClick={() => {
                  setShowCreateForm(false);
                  setNewWorkspace({ name: '', description: '' });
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

      {workspaces.length === 0 ? (
        <div className="empty-state">
          <FiFolder className="empty-icon" />
          <h3>No workspaces yet</h3>
          <p>Create your first workspace to get started</p>
        </div>
      ) : (
        <div className="workspaces-grid">
          {workspaces.map((workspace) => (
            <div
              key={workspace.id}
              className="workspace-card"
              onClick={() => navigate(`/workspaces/${workspace.id}/dashboards`)}
            >
              <div className="workspace-card-header">
                <div className="workspace-icon">
                  <FiFolder />
                </div>
                <button
                  className="delete-btn"
                  onClick={(e) => handleDelete(workspace.id, e)}
                  title="Delete workspace"
                >
                  <FiTrash2 />
                </button>
              </div>
              <h3 className="workspace-name">{workspace.name}</h3>
              {workspace.description && (
                <p className="workspace-description">{workspace.description}</p>
              )}
              <div className="workspace-meta">
                {workspace.memberCount !== undefined && (
                  <span className="workspace-meta-item">
                    <FiUsers /> {workspace.memberCount} members
                  </span>
                )}
                {workspace.createdAt && (
                  <span className="workspace-meta-item">
                    <FiCalendar /> {formatDate(workspace.createdAt)}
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

export default WorkspacesPage;
