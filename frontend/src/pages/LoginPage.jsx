import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { toast } from 'react-toastify';
import { FiUser, FiLock, FiArrowRight } from 'react-icons/fi';
import './LoginPage.css';

const LoginPage = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [recentUser, setRecentUser] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    // Only restore previous user if they are NOT admin
    const saved = localStorage.getItem('axlero_recent_user');
    if (saved && saved.toLowerCase() !== 'admin') {
      setRecentUser(saved);
      setUsername(saved);
    }
  }, []);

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
      const loggedIn = await login(username.trim(), password);
      
      // If a regular user logs in, remember only their username on this device
      // Admin is strictly never saved to device storage so admin remains completely hidden
      if (loggedIn.username.toLowerCase() !== 'admin') {
        localStorage.setItem('axlero_recent_user', loggedIn.username);
      }

      toast.success(`Welcome back, ${loggedIn.username}!`);

      // If the authenticated account has ADMIN role, route them to Admin Panel
      // Standard users are routed to their tenant workspaces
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
          <h2>Sign In</h2>
          <p>Access your enterprise workspaces and analytical dashboards</p>
        </div>

        {/* Device Recognized User Quick Fill (standard users only, admin is never shown) */}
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
              placeholder="Username or Email"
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
            {loading ? 'Authenticating...' : 'Sign In'}
          </button>
        </form>

        <div className="login-footer">
          <p>
            Don&apos;t have an account?{' '}
            <Link to="/register" className="login-link">Create one</Link>
          </p>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
