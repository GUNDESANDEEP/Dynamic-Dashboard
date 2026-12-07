import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import adminService from '../services/adminService';
import { toast } from 'react-toastify';
import {
  FiUsers,
  FiUserCheck,
  FiGrid,
  FiDatabase,
  FiSearch,
  FiRefreshCw,
  FiShield,
  FiCheckCircle,
  FiXCircle,
  FiToggleLeft,
  FiToggleRight,
  FiKey,
  FiTrash2,
  FiAlertTriangle,
  FiX,
} from 'react-icons/fi';
import './AdminPage.css';

const AdminPage = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(null);

  // Modals state
  const [resetTarget, setResetTarget] = useState(null);
  const [newPassword, setNewPassword] = useState('');
  const [deleteTarget, setDeleteTarget] = useState(null);

  useEffect(() => {
    if (user && !user.role?.includes('ADMIN')) {
      toast.error('Access restricted: Administrator privileges required.');
      navigate('/workspaces');
    }
  }, [user, navigate]);

  const loadData = useCallback(async (silent = false) => {
    if (!silent) {
      setLoading(true);
    }
    try {
      const [statsData, usersData] = await Promise.all([
        adminService.getStats(),
        adminService.getAllUsers(),
      ]);
      setStats(statsData);
      setUsers(usersData);
    } catch (err) {
      if (!silent) {
        toast.error('Failed to load admin data: ' + (err.response?.data?.message || err.message));
      }
    } finally {
      if (!silent) {
        setLoading(false);
      }
    }
  }, []);

  useEffect(() => {
    loadData(false);

    // Automatically refresh user list & stats every 5 seconds and on window focus
    // so new registrations and logins appear automatically without manual refresh
    const intervalId = setInterval(() => {
      loadData(true);
    }, 5000);

    const handleFocus = () => loadData(true);
    window.addEventListener('focus', handleFocus);

    return () => {
      clearInterval(intervalId);
      window.removeEventListener('focus', handleFocus);
    };
  }, [loadData]);

  const handleToggleStatus = async (targetUser) => {
    const action = targetUser.active ? 'deactivate' : 'activate';
    if (!window.confirm(`Are you sure you want to ${action} account "${targetUser.username}"?`)) {
      return;
    }

    setActionLoading(targetUser.id);
    try {
      const updated = await adminService.toggleUserStatus(targetUser.id);
      toast.success(`User "${targetUser.username}" is now ${updated.active ? 'Active' : 'Deactivated'}`);
      setUsers((prev) =>
        prev.map((u) => (u.id === targetUser.id ? updated : u))
      );
      const statsData = await adminService.getStats();
      setStats(statsData);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update user status');
    } finally {
      setActionLoading(null);
    }
  };

  const openResetModal = (targetUser) => {
    setResetTarget(targetUser);
    setNewPassword('');
  };

  const handleResetPasswordSubmit = async (e) => {
    e.preventDefault();
    if (!resetTarget || newPassword.length < 6) {
      toast.error('Password must be at least 6 characters.');
      return;
    }

    setActionLoading(resetTarget.id);
    try {
      const updated = await adminService.resetUserPassword(resetTarget.id, newPassword);
      toast.success(`Password updated for "${resetTarget.username}".`);
      setUsers((prev) => prev.map((u) => (u.id === resetTarget.id ? updated : u)));
      setResetTarget(null);
      setNewPassword('');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to reset password');
    } finally {
      setActionLoading(null);
    }
  };

  const handleConfirmDeleteUser = async () => {
    if (!deleteTarget) return;

    setActionLoading(deleteTarget.id);
    try {
      const res = await adminService.deleteUser(deleteTarget.id);
      toast.success(res.message || `User "${deleteTarget.username}" and all their data deleted.`);
      setUsers((prev) => prev.filter((u) => u.id !== deleteTarget.id));
      setDeleteTarget(null);
      const statsData = await adminService.getStats();
      setStats(statsData);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to delete user');
    } finally {
      setActionLoading(null);
    }
  };

  const filteredUsers = users.filter((u) => {
    const term = search.toLowerCase().trim();
    return (
      u.username.toLowerCase().includes(term) ||
      (u.email && u.email.toLowerCase().includes(term)) ||
      u.role.toLowerCase().includes(term)
    );
  });

  const formatDate = (dateStr) => {
    if (!dateStr) return 'Never';
    try {
      const d = new Date(dateStr);
      return d.toLocaleDateString() + ' ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    } catch {
      return dateStr;
    }
  };

  return (
    <div className="admin-page">
      <div className="admin-header">
        <div className="header-info">
          <div className="admin-badge">
            <FiShield /> Axlero Administrator Control Center
          </div>
          <h1>System User Directory & Metrics</h1>
          <p>Inspect platform accounts, reset forgotten passwords, manage status, or permanently remove user data.</p>
        </div>
        <button className="btn-refresh" onClick={() => loadData(false)} title="Refresh Admin Data">
          <FiRefreshCw className={loading ? 'spinning' : ''} /> Refresh
        </button>
      </div>

      {/* Overview Stats Cards */}
      {stats && (
        <div className="admin-stats-grid">
          <div className="stat-card">
            <div className="stat-icon-wrap icon-users">
              <FiUsers />
            </div>
            <div className="stat-details">
              <span className="stat-label">Total Registered Users</span>
              <span className="stat-value">{stats.totalUsers}</span>
            </div>
          </div>

          <div className="stat-card">
            <div className="stat-icon-wrap icon-active">
              <FiUserCheck />
            </div>
            <div className="stat-details">
              <span className="stat-label">Active Users</span>
              <span className="stat-value">{stats.activeUsers}</span>
              <span className="stat-sub">
                {stats.totalUsers > 0 ? Math.round((stats.activeUsers / stats.totalUsers) * 100) : 0}% Active Rate
              </span>
            </div>
          </div>

          <div className="stat-card">
            <div className="stat-icon-wrap icon-workspaces">
              <FiGrid />
            </div>
            <div className="stat-details">
              <span className="stat-label">Total Workspaces</span>
              <span className="stat-value">{stats.totalWorkspaces}</span>
            </div>
          </div>

          <div className="stat-card">
            <div className="stat-icon-wrap icon-datasets">
              <FiDatabase />
            </div>
            <div className="stat-details">
              <span className="stat-label">Connected Datasets</span>
              <span className="stat-value">{stats.totalDatasets}</span>
            </div>
          </div>
        </div>
      )}

      {/* Users Directory Table */}
      <div className="admin-table-container">
        <div className="table-header-bar">
          <div className="table-title">
            <h3>Registered Users ({filteredUsers.length})</h3>
            <span>Real-time account status, password reset requests, and workspace access</span>
          </div>
          <div className="table-search">
            <FiSearch className="search-icon" />
            <input
              type="text"
              placeholder="Filter by username, email, or role..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {loading ? (
          <div className="admin-loading">
            <div className="spinner"></div>
            <p>Loading user directory...</p>
          </div>
        ) : filteredUsers.length === 0 ? (
          <div className="admin-empty">
            <p>No users matching &quot;{search}&quot;</p>
          </div>
        ) : (
          <div className="table-responsive">
            <table className="admin-users-table">
              <thead>
                <tr>
                  <th>User</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Status</th>
                  <th>Workspaces</th>
                  <th>Created</th>
                  <th>Last Login</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredUsers.map((u) => (
                  <tr key={u.id} className={!u.active ? 'row-inactive' : ''}>
                    <td className="user-cell">
                      <div className="user-avatar">{u.username.charAt(0).toUpperCase()}</div>
                      <div className="user-info-text">
                        <span className="user-name">{u.username}</span>
                        <span className="user-id">ID: #{u.id}</span>
                        {u.passwordResetRequested && (
                          <span className="reset-request-pill" title="User requested password reset">
                            <FiKey /> Reset Requested
                          </span>
                        )}
                      </div>
                    </td>
                    <td className="email-cell">{u.email || '—'}</td>
                    <td>
                      <span className={`role-pill ${u.role === 'ROLE_ADMIN' ? 'role-admin' : 'role-user'}`}>
                        {u.role === 'ROLE_ADMIN' ? '👑 Admin' : 'User'}
                      </span>
                    </td>
                    <td>
                      <span className={`status-badge ${u.active ? 'status-active' : 'status-inactive'}`}>
                        {u.active ? <FiCheckCircle /> : <FiXCircle />}
                        {u.active ? 'Active' : 'Deactivated'}
                      </span>
                    </td>
                    <td className="center-cell">
                      <span className="count-tag">{u.workspaceCount} workspaces</span>
                    </td>
                    <td className="date-cell">{formatDate(u.createdAt)}</td>
                    <td className="date-cell">{formatDate(u.lastLoginAt)}</td>
                    <td>
                      {u.role === 'ROLE_ADMIN' ? (
                        <span className="admin-protected-label">Protected</span>
                      ) : (
                        <div className="admin-action-group">
                          <button
                            className={`btn-toggle-status ${u.active ? 'btn-deactivate' : 'btn-activate'}`}
                            onClick={() => handleToggleStatus(u)}
                            disabled={actionLoading === u.id}
                            title={u.active ? 'Deactivate user' : 'Activate user'}
                          >
                            {u.active ? <FiToggleRight /> : <FiToggleLeft />}
                            {u.active ? 'Deactivate' : 'Activate'}
                          </button>

                          <button
                            className={`btn-action-reset ${u.passwordResetRequested ? 'btn-reset-urgent' : ''}`}
                            onClick={() => openResetModal(u)}
                            disabled={actionLoading === u.id}
                            title="Assign new password"
                          >
                            <FiKey /> Reset PW
                          </button>

                          <button
                            className="btn-action-delete"
                            onClick={() => setDeleteTarget(u)}
                            disabled={actionLoading === u.id}
                            title="Permanently delete user and all their workspaces, dashboards, and widgets"
                          >
                            <FiTrash2 /> Delete
                          </button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Password Reset Modal */}
      {resetTarget && (
        <div className="admin-modal-overlay" onClick={() => setResetTarget(null)}>
          <div className="admin-modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="admin-modal-header">
              <h3><FiKey /> Reset Password for {resetTarget.username}</h3>
              <button className="modal-close-btn" onClick={() => setResetTarget(null)}>
                <FiX />
              </button>
            </div>
            <form onSubmit={handleResetPasswordSubmit} className="admin-modal-body">
              <p>
                Assign a new password for <strong>{resetTarget.username}</strong> ({resetTarget.email}).
                They can sign in immediately with this password.
              </p>
              <label className="modal-label" htmlFor="admin-new-pw">New Password (min 6 characters)</label>
              <input
                id="admin-new-pw"
                type="text"
                className="modal-input"
                placeholder="Enter new temporary password..."
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                minLength={6}
                required
                autoFocus
              />
              <div className="admin-modal-actions">
                <button type="button" className="btn-modal-cancel" onClick={() => setResetTarget(null)}>
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn-modal-confirm"
                  disabled={actionLoading === resetTarget.id || newPassword.length < 6}
                >
                  {actionLoading === resetTarget.id ? 'Updating...' : 'Update Password'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Entire User Confirmation Modal */}
      {deleteTarget && (
        <div className="admin-modal-overlay" onClick={() => setDeleteTarget(null)}>
          <div className="admin-modal-card admin-modal-danger" onClick={(e) => e.stopPropagation()}>
            <div className="admin-modal-header">
              <h3 className="danger-title"><FiAlertTriangle /> Permanently Delete User & All Data</h3>
              <button className="modal-close-btn" onClick={() => setDeleteTarget(null)}>
                <FiX />
              </button>
            </div>
            <div className="admin-modal-body">
              <p>
                Are you sure you want to permanently delete <strong>{deleteTarget.username}</strong> ({deleteTarget.email})?
              </p>
              <div className="danger-warning-box">
                This will permanently remove:
                <ul>
                  <li>The user account and credentials</li>
                  <li>All workspaces owned by {deleteTarget.username} ({deleteTarget.workspaceCount} workspace(s))</li>
                  <li>All dashboards and chart widgets created by {deleteTarget.username}</li>
                </ul>
                <strong>This action cannot be undone.</strong>
              </div>
              <div className="admin-modal-actions">
                <button type="button" className="btn-modal-cancel" onClick={() => setDeleteTarget(null)}>
                  Cancel
                </button>
                <button
                  type="button"
                  className="btn-modal-danger"
                  onClick={handleConfirmDeleteUser}
                  disabled={actionLoading === deleteTarget.id}
                >
                  {actionLoading === deleteTarget.id ? 'Deleting...' : 'Delete Entirely'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AdminPage;
