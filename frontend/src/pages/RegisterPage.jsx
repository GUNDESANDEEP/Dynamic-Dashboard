import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../api/axiosConfig';
import { toast } from 'react-toastify';
import { FiUser, FiLock, FiMail } from 'react-icons/fi';
import './RegisterPage.css';

const RegisterPage = () => {
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    const cleanUser = username.trim();
    const cleanEmail = email.trim();
    if (!cleanUser || !cleanEmail || !password.trim()) {
      toast.error('Please fill in all fields');
      return;
    }
    if (cleanUser.length < 3) {
      toast.error('Username must be at least 3 characters');
      return;
    }
    if (password.length < 6) {
      toast.error('Password must be at least 6 characters');
      return;
    }

    setLoading(true);
    try {
      const registeredUser = await register(cleanUser, cleanEmail, password);
      if (registeredUser?.username && registeredUser.username.toLowerCase() !== 'admin') {
        localStorage.setItem('axlero_recent_user', registeredUser.username);
      }
      toast.success('Registration successful! Welcome to Axlero.');
      navigate('/workspaces');
    } catch (error) {
      let message;
      if (!error.response) {
        message = `Cannot reach backend server (${api.defaults.baseURL}). Please ensure the backend service is running.`;
      } else {
        message =
          error.response?.data?.message ||
          (typeof error.response?.data === 'string' ? error.response.data : null) ||
          'Registration failed. Please try again.';
      }
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-page">
      <div className="register-bg-glow glow-1"></div>
      <div className="register-bg-glow glow-2"></div>

      <div className="register-card">
        <div className="register-header">
          <div className="register-logo-banner">
            <img src={`${import.meta.env.BASE_URL}axlero-logo.jpg`} alt="Axlero Enterprise Platform" className="register-brand-img" />
          </div>
          <div className="register-badge">Enterprise Data Platform</div>
          <h2>Create Your Account</h2>
          <p>Join Axlero to connect datasets and build dynamic dashboards</p>
        </div>

        <form onSubmit={handleSubmit} className="register-form">
          <div className="input-group">
            <FiUser className="input-icon" />
            <input
              type="text"
              placeholder="Username (min 3 characters)"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
              minLength={3}
              maxLength={50}
              required
            />
          </div>

          <div className="input-group">
            <FiMail className="input-icon" />
            <input
              type="email"
              placeholder="Email Address"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
              required
            />
          </div>

          <div className="input-group">
            <FiLock className="input-icon" />
            <input
              type="password"
              placeholder="Password (min 6 characters)"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="new-password"
              minLength={6}
              required
            />
          </div>

          <button type="submit" className="register-btn" disabled={loading}>
            {loading ? 'Creating Account...' : 'Get Started with Axlero'}
          </button>
        </form>

        <div className="register-footer">
          <p>
            Already have an account?{' '}
            <Link to="/login" className="register-link">Sign In</Link>
          </p>
        </div>
      </div>
    </div>
  );
};

export default RegisterPage;
