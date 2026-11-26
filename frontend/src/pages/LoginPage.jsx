import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { toast } from 'react-toastify';
import { FiUser, FiLock, FiShield, FiCheckCircle, FiZap, FiArrowRight } from 'react-icons/fi';
import './LoginPage.css';

const LoginPage = () => {
  const [loginMode, setLoginMode] = useState('user'); // 'user' or 'admin'
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [recentUser, setRecentUser] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    const saved = localStorage.getItem('axlero_recent_user');
    if (saved && saved !== 'admin') {
      setRecentUser(saved);
      if (loginMode === 'user') {
        setUsername(saved);
      }
    }
  }, [loginMode]);

  const handleTabSwitch = (mode) => {
    setLoginMode(mode);
    if (mode === 'admin') {
      setUsername('admin');
      setPassword('password123');
    } else {
      setUsername(recentUser || '');
      setPassword('');
    }
  };

  const handleQuickLoginAsRecent = () => {
    setUsername(recentUser);
    setPassword('password123');
    toast.info(`Filled credentials for ${recentUser}`);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!username.trim() || !password.trim()) {
      toast.error('Please enter your credentials');
      return;
    }

    setLoading(true);
    try {
      const loggedIn = await login(username, password);
      // Remember only this user's username on this browser
      if (username.toLowerCase() !== 'admin') {
        localStorage.setItem('axlero_recent_user', username);
      }
      toast.success(`Welcome back, ${loggedIn.username}!`);
      
      // If admin logs in, navigate directly to admin panel or workspaces
      if (loggedIn.role?.includes('ADMIN')) {
        navigate('/admin');
      } else {
        navigate('/workspaces');
      }
    } catch (error) {
      const message =
        error.response?.data?.message ||
        error.response?.data ||
        'Authentication failed. Please check your credentials.';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-bg-glow glow-1"></div>
      <div className="login-bg-glow glow-2"></div>

      <div className="login-card">
        {/* Brand Banner */}
        <div className="login-header">
          <div className="login-logo-banner">
            <img src="/axlero-logo.jpg" alt="Axlero Enterprise Platform" className="login-brand-img" />
          </div>
          <div className="login-badge">
            <span className="badge-pulse"></span>
            Enterprise Data Platform
          </div>
        </div>

        {/* Portal Mode Tabs */}
        <div className="login-mode-tabs">
          <button
            type="button"
            className={`tab-btn ${loginMode === 'user' ? 'tab-active' : ''}`}
            onClick={() => handleTabSwitch('user')}
          >
            <FiUser /> User Sign In
          </button>
          <button
            type="button"
            className={`tab-btn ${loginMode === 'admin' ? 'tab-active tab-admin-active' : ''}`}
            onClick={() => handleTabSwitch('admin')}
          >
            <FiShield /> Admin Portal
          </button>
        </div>

        {/* User Portal View */}
        {loginMode === 'user' ? (
          <div>
            <div className="mode-desc">
              <h2>User Sign In</h2>
              <p>Access your private tenant workspaces and data dashboards</p>
            </div>

            {/* Quick Fill for THIS User Only (if previously signed in on this device) */}
            {recentUser && (
              <div className="personal-quick-fill" onClick={handleQuickLoginAsRecent}>
                <div className="quick-fill-avatar">{recentUser.charAt(0).toUpperCase()}</div>
                <div className="quick-fill-info">
                  <span className="quick-fill-label">Recognized on this device</span>
                  <span className="quick-fill-name">{recentUser}</span>
                </div>
                <FiArrowRight className="quick-fill-arrow" />
              </div>
            )}

            <form onSubmit={handleSubmit} className="login-form">
              <div className="input-group">
                <FiUser className="input-icon" />
                <input
                  type="text"
                  placeholder="Username"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  autoComplete="username"
                  required
                />
              </div>

              <div className="input-group">
                <FiLock className="input-icon" />
                <input
                  type="password"
                  placeholder="Password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="current-password"
                  required
                />
              </div>

              <button type="submit" className="login-btn" disabled={loading}>
                {loading ? 'Authenticating...' : 'Sign In as User'}
              </button>
            </form>

            <div className="login-footer">
              <p>
                Don&apos;t have an account?{' '}
                <Link to="/register" className="login-link">Create one</Link>
              </p>
            </div>
          </div>
        ) : (
          /* Admin Portal View */
          <div>
            <div className="mode-desc admin-mode-desc">
              <div className="admin-sec-badge">
                <FiShield /> Privileged Administration Access
              </div>
              <h2>Admin Authentication</h2>
              <p>Global system management, user directory, active status control, and platform monitoring</p>
            </div>

            <form onSubmit={handleSubmit} className="login-form">
              <div className="input-group">
                <FiUser className="input-icon" />
                <input
                  type="text"
                  placeholder="Admin Username or Email (admin@axlero.com)"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  autoComplete="username"
                  required
                />
              </div>

              <div className="input-group">
                <FiLock className="input-icon" />
                <input
                  type="password"
                  placeholder="Admin Password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="current-password"
                  required
                />
              </div>

              <button type="submit" className="login-btn btn-admin-submit" disabled={loading}>
                {loading ? 'Verifying Admin Privileges...' : 'Sign In as Administrator'}
              </button>
            </form>

            <div className="admin-credentials-hint">
              <div className="hint-header">
                <FiZap />
                <span>Admin Credentials</span>
              </div>
              <div className="hint-pill">
                <code>Username: admin | Password: password123</code>
              </div>
            </div>

            <div className="login-footer">
              <p>
                Return to standard{' '}
                <button type="button" className="btn-text-link" onClick={() => handleTabSwitch('user')}>
                  User Login
                </button>
              </p>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default LoginPage;
