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

  useEffect(() => {
    if (user && !user.role?.includes('ADMIN')) {
      toast.error('Access restricted: Administrator privileges required.');
      navigate('/workspaces');
    }
  }, [user, navigate]);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [statsData, usersData] = await Promise.all([
        adminService.getStats(),
        adminService.getAllUsers(),
      ]);
      setStats(statsData);
      setUsers(usersData);
    } catch (err) {
      toast.error('Failed to load admin data: ' + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleToggleStatus = async (user) => {
    const action = user.active ? 'deactivate' : 'activate';
    if (!window.confirm(`Are you sure you want to ${action} account "${user.username}"?`)) {
      return;
    }

    setActionLoading(user.id);
    try {
      const updated = await adminService.toggleUserStatus(user.id);
      toast.success(`User "${user.username}" is now ${updated.active ? 'Active' : 'Deactivated'}`);
      setUsers((prev) =>
        prev.map((u) => (u.id === user.id ? { ...u, active: updated.active } : u))
      );
      // Refresh stats
      const statsData = await adminService.getStats();
      setStats(statsData);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update user status');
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
          <p>Inspect platform accounts, check active/inactive status, and manage workspace access.</p>
        </div>
        <button className="btn-refresh" onClick={loadData} title="Refresh Admin Data">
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
            <span>Real-time account status and login history</span>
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
                  <th>Action</th>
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
                        <button
                          className={`btn-toggle-status ${u.active ? 'btn-deactivate' : 'btn-activate'}`}
                          onClick={() => handleToggleStatus(u)}
                          disabled={actionLoading === u.id}
                        >
                          {u.active ? <FiToggleRight /> : <FiToggleLeft />}
                          {u.active ? 'Deactivate' : 'Activate'}
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminPage;
