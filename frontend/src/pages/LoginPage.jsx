import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { toast } from 'react-toastify';
import { FiUser, FiLock, FiZap, FiCheckCircle } from 'react-icons/fi';
import './LoginPage.css';

const LoginPage = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleFillDemo = (user, pass) => {
    setUsername(user);
    setPassword(pass);
    toast.info(`Filled credentials: ${user}`);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!username.trim() || !password.trim()) {
      toast.error('Please fill in all fields');
      return;
    }

    setLoading(true);
    try {
      await login(username, password);
      toast.success('Login successful! Welcome to Axlero.');
      navigate('/workspaces');
    } catch (error) {
      const message = error.response?.data?.message || error.response?.data || 'Login failed. Please check your credentials.';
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
        <div className="login-header">
          <div className="login-logo-banner">
            <img src="/axlero-logo.jpg" alt="Axlero Enterprise Platform" className="login-brand-img" />
          </div>
          <div className="login-badge">
            <span className="badge-pulse"></span>
            Enterprise Data Platform
          </div>
          <h2>Sign in to Axlero</h2>
          <p>Access your workspace dashboards and connected datasets</p>
        </div>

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
            {loading ? 'Authenticating...' : 'Sign In to Axlero'}
          </button>
        </form>

        <div className="demo-credentials-box">
          <div className="demo-title">
            <FiZap className="demo-icon" />
            <span>Quick Demo Access</span>
          </div>
          <div className="demo-buttons">
            <button
              type="button"
              className="btn-demo-pill"
              onClick={() => handleFillDemo('sandeep', 'password123')}
            >
              <FiCheckCircle /> sandeep
            </button>
            <button
              type="button"
              className="btn-demo-pill"
              onClick={() => handleFillDemo('admin', 'password123')}
            >
              <FiCheckCircle /> admin
            </button>
          </div>
        </div>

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
