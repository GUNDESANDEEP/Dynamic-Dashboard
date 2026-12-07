import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import authService from '../services/authService';
import api from '../api/axiosConfig';
import { toast } from 'react-toastify';
import { FiUser, FiLock, FiMail, FiArrowRight, FiKey, FiArrowLeft, FiCheckCircle } from 'react-icons/fi';
import './LoginPage.css';

const LoginPage = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [recentUser, setRecentUser] = useState('');

  // Self-service password reset state
  const [forgotMode, setForgotMode] = useState(false);
  const [resetUsername, setResetUsername] = useState('');
  const [resetEmail, setResetEmail] = useState('');
  const [resetNewPassword, setResetNewPassword] = useState('');
  const [resetConfirmPassword, setResetConfirmPassword] = useState('');
  const [resetDone, setResetDone] = useState(false);
  const [resetLoading, setResetLoading] = useState(false);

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

      // Remember only non-admin username on this browser
      if (loggedIn.username.toLowerCase() !== 'admin') {
        localStorage.setItem('axlero_recent_user', loggedIn.username);
      }

      toast.success(`Welcome back, ${loggedIn.username}!`);

      if (loggedIn.role?.includes('ADMIN')) {
        navigate('/admin');
      } else {
        navigate('/workspaces');
      }
    } catch (error) {
      let message;
      if (!error.response) {
        message = `Cannot reach backend server (${api.defaults.baseURL}). Please ensure the backend service is running.`;
      } else {
        message =
          error.response?.data?.message ||
          (typeof error.response?.data === 'string' ? error.response.data : null) ||
          'Authentication failed. Please check your credentials.';
      }
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  const handleResetSubmit = async (e) => {
    e.preventDefault();
    if (!resetUsername.trim() || !resetEmail.trim()) {
      toast.error('Please enter both your username and registered email.');
      return;
    }
    if (resetNewPassword.length < 6) {
      toast.error('New password must be at least 6 characters.');
      return;
    }
    if (resetNewPassword !== resetConfirmPassword) {
      toast.error('Passwords do not match.');
      return;
    }

    setResetLoading(true);
    try {
      const res = await authService.resetPassword(
        resetUsername.trim(),
        resetEmail.trim(),
        resetNewPassword
      );
      setResetDone(true);
      setUsername(resetUsername.trim());
      setPassword('');
      toast.success(res.message || 'Password updated successfully!');
    } catch (error) {
      toast.error(error.response?.data?.message || 'Unable to reset password.');
    } finally {
      setResetLoading(false);
    }
  };

  const openForgotMode = () => {
    setForgotMode(true);
    setResetDone(false);
    setResetUsername(username && username.toLowerCase() !== 'admin' ? username : '');
    setResetEmail('');
    setResetNewPassword('');
    setResetConfirmPassword('');
  };

  return (
    <div className="login-page">
      <div className="login-bg-glow glow-1"></div>
      <div className="login-bg-glow glow-2"></div>

      <div className="login-card">
        {/* Brand Banner */}
        <div className="login-header">
          <div className="login-logo-banner">
            <img src={`${import.meta.env.BASE_URL}axlero-logo.jpg`} alt="Axlero Enterprise Platform" className="login-brand-img" />
          </div>
          <div className="login-badge">
            <span className="badge-pulse"></span>
            Enterprise Data Platform
          </div>
          <h2>{forgotMode ? 'Reset Your Password' : 'Sign In'}</h2>
          <p>
            {forgotMode
              ? 'Verify your username and registered email to set a new password immediately'
              : 'Access your enterprise workspaces and analytical dashboards'}
          </p>
        </div>

        {!forgotMode ? (
          <>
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

              <div className="forgot-row">
                <button type="button" className="btn-forgot-link" onClick={openForgotMode}>
                  <FiKey /> Forgot password?
                </button>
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
          </>
        ) : (
          <div className="forgot-panel">
            {resetDone ? (
              <div className="reset-sent-box">
                <FiCheckCircle className="reset-sent-icon" />
                <h3>Password Updated!</h3>
                <p>
                  Your password for <strong>{resetUsername}</strong> has been updated. You can now
                  sign in immediately using your new password.
                </p>
                <button
                  type="button"
                  className="login-btn"
                  onClick={() => setForgotMode(false)}
                >
                  Sign In Now
                </button>
              </div>
            ) : (
              <form onSubmit={handleResetSubmit} className="login-form">
                <div className="input-group">
                  <FiUser className="input-icon" />
                  <input
                    type="text"
                    placeholder="Your Username"
                    value={resetUsername}
                    onChange={(e) => setResetUsername(e.target.value)}
                    required
                  />
                </div>

                <div className="input-group">
                  <FiMail className="input-icon" />
                  <input
                    type="email"
                    placeholder="Registered Email Address"
                    value={resetEmail}
                    onChange={(e) => setResetEmail(e.target.value)}
                    required
                  />
                </div>

                <div className="input-group">
                  <FiLock className="input-icon" />
                  <input
                    type="password"
                    placeholder="New Password (min 6 characters)"
                    value={resetNewPassword}
                    onChange={(e) => setResetNewPassword(e.target.value)}
                    minLength={6}
                    required
                  />
                </div>

                <div className="input-group">
                  <FiLock className="input-icon" />
                  <input
                    type="password"
                    placeholder="Confirm New Password"
                    value={resetConfirmPassword}
                    onChange={(e) => setResetConfirmPassword(e.target.value)}
                    minLength={6}
                    required
                  />
                </div>

                <button type="submit" className="login-btn" disabled={resetLoading}>
                  {resetLoading ? 'Updating Password...' : 'Reset Password & Continue'}
                </button>

                <button
                  type="button"
                  className="btn-back-login"
                  onClick={() => setForgotMode(false)}
                >
                  <FiArrowLeft /> Back to Sign In
                </button>
              </form>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default LoginPage;
