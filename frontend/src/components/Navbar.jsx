import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { FiGrid, FiLogOut, FiUser } from 'react-icons/fi';
import './Navbar.css';

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-left">
        <Link to="/workspaces" className="navbar-brand">
          <div className="navbar-logo-wrap">
            <img src={`${import.meta.env.BASE_URL}axlero-logo.jpg`} alt="Axlero" className="navbar-brand-logo" />
          </div>
          <span className="navbar-brand-text">Axlero Dashboard</span>
        </Link>
      </div>

      <div className="navbar-center">
        <Link to="/workspaces" className="navbar-link">
          Workspaces
        </Link>
        <Link to="/datasets" className="navbar-link">
          Datasets
        </Link>
        {user?.role?.includes('ADMIN') && (
          <Link to="/admin" className="navbar-link navbar-admin-link">
            🛡️ Admin Panel
          </Link>
        )}
      </div>

      <div className="navbar-right">
        {user && (
          <div className="navbar-user">
            <FiUser className="navbar-user-icon" />
            <span className="navbar-username">{user.username}</span>
            <span className={`navbar-role-pill ${user.role?.includes('ADMIN') ? 'role-admin' : 'role-user'}`}>
              {user.role?.includes('ADMIN') ? '👑 Admin' : 'User'}
            </span>
          </div>
        )}
        <button className="navbar-logout-btn" onClick={handleLogout}>
          <FiLogOut />
          <span>Logout</span>
        </button>
      </div>
    </nav>
  );
};

export default Navbar;
